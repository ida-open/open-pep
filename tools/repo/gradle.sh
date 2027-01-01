#!/usr/bin/env bash
# gradle.sh — ruft den Gradle-Wrapper mit dem gepinnten JDK auf.
# Aufruf: gradle.sh test|fetch|checksums|version|jdk-version
# Zusage: JDK, Gradle-Ablage und JVM-Optionen kommen allein aus diesem Repo, nicht aus JAVA_HOME, ~/.gradle oder der
# Umgebung. `test`, `version` und `jdk-version` holen nichts aus dem Netz: Gradle laeuft mit --offline, und der Proxy
# des Wrappers zeigt auf einen geschlossenen Port. `test` prueft die Pruefsummen der Abhaengigkeiten streng.
# Kopplung: tools/repo/tool-pins.txt und gradle/wrapper/gradle-wrapper.properties nennen die Versionen,
# tools/harness/environment-inventory.txt dasselbe Soll; fehlt dort eine Zeile oder weicht sie ab, ist es Exit 2.
# Grenze: `checksums` uebernimmt die Pruefsummen dessen, was es laedt; den Vergleich traegt das Review des Diffs.
# Die Tests selbst sind nicht vom Netz getrennt.
# Exit 2: Umgebung unvollstaendig oder Pins widerspruechlich; sonst der Exit-Code von Gradle.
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
test | fetch | checksums | version | jdk-version) [ $# -eq 1 ] || die "unerwartete Argumente nach $command" ;;
*) die "Aufruf: gradle.sh test|fetch|checksums|version|jdk-version" ;;
esac

# Ueber diese Variablen naehmen JVM und Gradle fremde Optionen an.
unset GRADLE_OPTS JAVA_OPTS JAVA_TOOL_OPTIONS JDK_JAVA_OPTIONS _JAVA_OPTIONS
while IFS= read -r name; do
	case "$name" in ORG_GRADLE_PROJECT_*) unset "$name" ;; esac
done < <(compgen -e)

jdk="$(sed -n 's/^jdk21|\([^|]*\)|.*/\1/p' "$root/tools/repo/tool-pins.txt")"
[ -n "$jdk" ] || die "kein Pin jdk21 in tools/repo/tool-pins.txt"
JAVA_HOME="$root/.harness/state/tools/jdk21-$jdk"
export JAVA_HOME
[ -x "$JAVA_HOME/bin/java" ] || die "JDK $jdk fehlt — make build-fetch"
if [ "$command" = jdk-version ]; then
	exec "$JAVA_HOME/bin/java" --version
fi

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

grep -q "^jdk21|exakt|pflicht|abgeleitet:$jdk|" "$inventar" ||
	die "Umgebungs-Inventar nennt jdk21 nicht mit dem gepinnten Soll $jdk"
grep -q "^gradle|exakt|pflicht|abgeleitet:$gradle|" "$inventar" ||
	die "Umgebungs-Inventar nennt gradle nicht mit dem gepinnten Soll $gradle"

# Kein Daemon bleibt nach dem Lauf stehen.
args=(-p "$root" --no-daemon --console=plain -Pkotlin.compiler.execution.strategy=in-process)
case "$command" in
test) args+=(--offline --dependency-verification strict test) ;;
fetch) args+=(--dependency-verification strict test --test-dry-run) ;;
checksums) args+=(--write-verification-metadata sha256 test --test-dry-run) ;;
esac
exec "$root/gradlew" "${args[@]}"
