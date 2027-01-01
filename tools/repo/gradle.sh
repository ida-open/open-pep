#!/usr/bin/env bash
# gradle.sh — ruft den Gradle-Wrapper mit den gepinnten JDKs auf.
# Aufruf: gradle.sh test|fetch|checksums|version | jdk-version <jdk21|jdk25>
# `test` fuehrt die Laufzeitmatrix aus: zwei Kotlin-Versionen mal zwei JDKs. Exit 0 heisst, jedes Modul mit Testquellen
# hat jede Kombination mit mindestens einem Test gemeldet; die Zeilen `Matrix:` nennen dann
# die Versionen, die liefen. Nach einem Befund nennen sie die verlangten und die Zahl der Module mit Ergebnis.
# Zusage: JDK, Gradle-Ablage und JVM-Optionen kommen allein aus diesem Repo, nicht aus JAVA_HOME, ~/.gradle oder der
# Umgebung. `test`, `version` und `jdk-version` holen nichts aus dem Netz: Gradle laeuft mit --offline, und der Proxy
# des Wrappers zeigt auf einen geschlossenen Port. `test` prueft die Pruefsummen der Abhaengigkeiten streng.
# Kopplung: tools/repo/tool-pins.txt (JDK), gradle/libs.versions.toml (Kotlin) und
# gradle/wrapper/gradle-wrapper.properties nennen die Versionen; fuer JDK und Gradle nennt
# tools/harness/environment-inventory.txt dasselbe Soll; fehlt dort eine Zeile oder weicht sie ab, ist es Exit 2.
# Grenze: `checksums` uebernimmt die Pruefsummen dessen, was es laedt; den Vergleich traegt das Review des Diffs.
# Die Tests selbst sind nicht vom Netz getrennt.
# Exit 2: Umgebung unvollstaendig oder Pins widerspruechlich. `test` endet sonst mit 0 oder mit 1 bei einem Befund,
# jeder andere Aufruf mit dem Exit-Code des Werkzeugs.
set -euo pipefail

root="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"
wrapper="$root/gradle/wrapper"
inventar="$root/tools/harness/environment-inventory.txt"

die() {
	echo "gradle.sh: $*" >&2
	exit 2
}

command="${1:-}"
case "$command" in
test | fetch | checksums | version) [ $# -eq 1 ] || die "unerwartete Argumente nach $command" ;;
jdk-version) [ $# -eq 2 ] || die "Aufruf: gradle.sh jdk-version <name>" ;;
*) die "Aufruf: gradle.sh test|fetch|checksums|version | jdk-version <name>" ;;
esac

# Ueber diese Variablen naehmen JVM und Gradle fremde Optionen an.
unset GRADLE_OPTS JAVA_OPTS JAVA_TOOL_OPTIONS JDK_JAVA_OPTIONS _JAVA_OPTIONS
while IFS= read -r name; do
	case "$name" in ORG_GRADLE_PROJECT_*) unset "$name" ;; esac
done < <(compgen -e)

# Form je Eintrag: jdk<nn>|<version>, aufsteigend; Gradle selbst laeuft auf dem ersten.
mapfile -t jdks < <(sed -n 's/^\(jdk[0-9]*|[^|]*\)|.*/\1/p' "$root/tools/repo/tool-pins.txt" | sort -V)
[ "${#jdks[@]}" -eq 2 ] || die "tools/repo/tool-pins.txt nennt ${#jdks[@]} JDKs, die Laufzeitmatrix verlangt zwei"
ablage() { echo "$root/.harness/state/tools/${1/|/-}"; }
if [ "$command" = jdk-version ]; then
	for jdk in "${jdks[@]}"; do
		[ "${jdk%|*}" != "$2" ] || exec "$(ablage "$jdk")/bin/java" --version
	done
	die "kein Pin $2 in tools/repo/tool-pins.txt"
fi
for jdk in "${jdks[@]}"; do
	[ -x "$(ablage "$jdk")/bin/java" ] || die "JDK ${jdk#*|} fehlt — make build-fetch"
done
JAVA_HOME="$(ablage "${jdks[0]}")"
export JAVA_HOME

(cd "$wrapper" && sha256sum -c --status gradle-wrapper.jar.sha256) ||
	die "gradle/wrapper/gradle-wrapper.jar passt nicht zu seiner Pruefsumme"
dist="$(sed -n 's|^distributionUrl=.*/\([^/]*\)\.zip$|\1|p' "$wrapper/gradle-wrapper.properties")"
gradle="${dist#gradle-}"
gradle="${gradle%-bin}"
[ -n "$gradle" ] || die "keine Gradle-Version in gradle/wrapper/gradle-wrapper.properties"

GRADLE_USER_HOME="$root/.harness/state/gradle"
export GRADLE_USER_HOME
case "$command" in
test | version)
	compgen -G "$GRADLE_USER_HOME/wrapper/dists/$dist/*/$dist.zip.ok" >/dev/null ||
		die "Gradle $gradle fehlt — make build-fetch"
	export GRADLE_OPTS="-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=1 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=1"
	;;
esac
if [ "$command" = version ]; then
	exec "$root/gradlew" -p "$root" --version
fi

for jdk in "${jdks[@]}"; do
	grep -q "^${jdk%|*}|exakt|pflicht|abgeleitet:${jdk#*|}|" "$inventar" ||
		die "Umgebungs-Inventar nennt ${jdk%|*} nicht mit dem gepinnten Soll ${jdk#*|}"
done
grep -q "^gradle|exakt|pflicht|abgeleitet:$gradle|" "$inventar" ||
	die "Umgebungs-Inventar nennt gradle nicht mit dem gepinnten Soll $gradle"

kotlin() { sed -n "s/^$1 = \"\([0-9.]*\)\"\$/\1/p" "$root/gradle/libs.versions.toml"; }
aktuell="$(kotlin kotlin)"
vorherige="$(kotlin kotlinVorherige)"
[ -n "$aktuell" ] && [ -n "$vorherige" ] && [ "${aktuell%.*}" != "${vorherige%.*}" ] ||
	die "gradle/libs.versions.toml nennt nicht zwei Kotlin-Minor-Versionen: '$aktuell', '$vorherige'"

# Kein Daemon bleibt nach dem Lauf stehen.
args=(-p "$root" --no-daemon --console=plain -Pkotlin.compiler.execution.strategy=in-process
	"-Porg.gradle.java.installations.paths=$(ablage "${jdks[0]}"),$(ablage "${jdks[1]}")")
# Der Probelauf haengt am einzelnen Test-Task; die Namen vergibt build.gradle.kts.
zweites="${jdks[1]%|*}"
probe=(test --test-dry-run "testJdk${zweites#jdk}" --test-dry-run)
case "$command" in
test) args+=(--offline --dependency-verification strict --continue matrix) ;;
fetch) args+=(--dependency-verification strict "${probe[@]}") ;;
checksums) args+=(--write-verification-metadata sha256 "${probe[@]}") ;;
esac
if [ "$command" != test ]; then
	"$root/gradlew" "${args[@]}"
	exec "$root/gradlew" "${args[@]}" "-Popenpep.kotlin=$vorherige"
fi

protokoll="$(mktemp)"
trap 'rm -f "$protokoll"' EXIT
mapfile -t module < <(cd "$root" && find modules adapters compositions -path '*/build' -prune -o -path '*/src/test/*' \
	-regex '.*\.\(kt\|java\)' -printf '%p\n' 2>/dev/null | sed 's#/src/test/.*##; s#^modules/##; s#/#:#g' | sort -u)
erfuellt=0
gescheitert=0
ergebnis=()

# lauf <kotlin> <argumente ...> — ein Lauf von Gradle; er zaehlt allein, was er selbst mit dieser Kotlin-Version meldet
lauf() {
	local kotlin="$1" jdk modul summe anzahl zeilen
	shift
	if ! "$root/gradlew" "${args[@]}" "$@" | tee "$protokoll"; then
		gescheitert=1
		ergebnis+=("Matrix: Kotlin $kotlin: Gradle meldet einen Befund, siehe oben")
	fi
	for jdk in "${jdks[@]}"; do
		summe=0
		anzahl=0
		for modul in "${module[@]}"; do
			mapfile -t zeilen < <(sed -n "s/^laufzeit|:$modul|${jdk#*|}|$kotlin|\([1-9][0-9]*\)\$/\1/p" "$protokoll")
			if [ "${#zeilen[@]}" -eq 1 ]; then
				erfuellt=$((erfuellt + 1))
				summe=$((summe + zeilen[0]))
				anzahl=$((anzahl + 1))
			else
				ergebnis+=("Matrix: JDK ${jdk#*|}, Kotlin $kotlin: $modul hat ${#zeilen[@]} Ergebnisse statt eines")
			fi
		done
		ergebnis+=("Matrix: JDK ${jdk#*|}, Kotlin $kotlin: $summe Tests in $anzahl von ${#module[@]} Modulen")
	done
}
lauf "$aktuell"
lauf "$vorherige" "-Popenpep.kotlin=$vorherige"
printf '%s\n' "${ergebnis[@]}"
soll=$((${#module[@]} * ${#jdks[@]} * 2))
if [ "$gescheitert" -eq 0 ] && [ "$soll" -gt 0 ] && [ "$erfuellt" -eq "$soll" ]; then
	exit 0
fi
echo "Matrix: $erfuellt von $soll erwarteten Ergebnissen"
exit 1
