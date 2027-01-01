#!/usr/bin/env bash
# architecture.sh — prueft einen Baum gegen seine .a-check.yml (LH-RB-06, ADR-0001).
# Aufruf: architecture.sh check [wurzel] | version
# Zusage: Ein Befund steht als `pfad:zeile: regel: meldung` auf stdout. Neben den Regeln von a-check gelten eigene:
#   blf-module   Vom BLF nennt keine Build-Datei, kein Versionskatalog und keine Pruefsummenliste ein anderes Modul als
#                blf-api. Gradle loest nur Abhaengigkeiten mit Pruefsumme auf; damit sind auch mittelbare erfasst.
#   trusted-group Die Pruefsummenliste nimmt nichts pauschal aus; sonst fehlten dort mittelbare Abhaengigkeiten.
#   root-missing Jede Quellwurzel steht unter resolution; sonst loeste a-check einen Import in das Modul nicht auf.
#   place-missing Jedes Modul unter modules/ steht mit seinem Ort unter build_edges; sonst raet a-check das
#                Verzeichnis und laesst eine Kante bei zwei gleichnamigen unbeurteilt.
#   testkit-leak Ein Adapter oder eine Komposition nutzt das Testkit allein als testImplementation, je Zeile ein Aufruf.
#   java-source  Keine Java-Quelldatei: a-check erkennt in Java keinen ausgeschriebenen Namen ohne Import.
#   groovy-build Keine Groovy-Build-Datei: Gradle zieht build.gradle der geprueften build.gradle.kts vor.
#   module-place Ein Modul liegt an einem der festen Orte; ein Untermodul haette keine eigene Regel.
#   bom-missing  open-pep-bom nennt jedes andere Modul open-pep-*.
#   unjudged     Kein Quelltext, den a-check nur als unbeurteilt meldet, kein Kommentar direkt hinter import, keine
#                Bytereihenfolge-Marke am Dateianfang, kein Kotlin ausserhalb von src/<Quellsatz>/kotlin und in
#                Build-Dateien kein add(, apply( oder dependencies.
# Kopplung: tools/repo/tool-pins.txt nennt die Version, tools/harness/environment-inventory.txt dasselbe Soll.
# Exit 0 ohne Befund, 1 mit Befund, 2 ohne Urteil (a-check fehlt, Pins widerspruechlich, Konfiguration ungueltig).
set -euo pipefail

repo="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"

die() {
	echo "architecture: $*" >&2
	exit 2
}

pin="$(sed -n 's/^a-check|\([^|]*\)|.*/\1/p' "$repo/tools/repo/tool-pins.txt")"
[ -n "$pin" ] || die "kein Pin a-check in tools/repo/tool-pins.txt"
a_check="$repo/.harness/state/tools/a-check-$pin/a-check"
[ -x "$a_check" ] || die "a-check $pin fehlt — make build-fetch"

case "${1:-}" in
version) exec "$a_check" --version ;;
check) ;;
*) die "Aufruf: architecture.sh check [wurzel] | version" ;;
esac
grep -q "^a-check|exakt|pflicht|abgeleitet:$pin|" "$repo/tools/harness/environment-inventory.txt" ||
	die "Umgebungs-Inventar nennt a-check nicht mit dem gepinnten Soll $pin"

root="$(cd "${2:-$repo}" && pwd)"
cd "$root"
status=0

{ hinweise="$("$a_check" . 2>&1 >&3)" || status=$?; } 3>&1
[ -z "$hinweise" ] || printf '%s\n' "$hinweise" >&2
[ "$status" -le 1 ] || die "a-check endet mit Exit $status"

befund() {
	echo "$1"
	status=1
}

# a-check nennt eine Stelle, die es nicht beurteilt, auf stderr als `  pfad:zeile: grund`.
while IFS= read -r stelle; do
	befund "${stelle/: /: unjudged: }"
done < <(sed -nE 's/^  (.+\.kt:[0-9]+: .*)/\1/p' <<<"$hinweise")

# Ausgenommen sind versteckte Verzeichnisse der Wurzel und die Build-Ausgaben an den festen Modulorten.
mapfile -t dateien < <(find . -regextype posix-extended -type d \
	-regex '\./(\.[^/]+|build|(modules/open-pep-[^/]+|adapters/[^/]+/[^/]+|compositions/[^/]+)/build)' -prune -o -type f \
	\( -name '*.kt' -o -name '*.java' -o -name '*.gradle' -o -name '*.gradle.kts' -o -name '*.toml' \
	-o -name verification-metadata.xml \) -printf '%P\n' | LC_ALL=C sort)
# Die leere Datei haelt grep auch ohne Treffer in der Liste beim Lesen von Dateien.
kotlin=(/dev/null)
builds=(/dev/null)
modulbuilds=(/dev/null)
for datei in "${dateien[@]}"; do
	case "$datei" in
	*.kt)
		kotlin+=("$datei")
		[[ "$datei" =~ (^|/)src/[A-Za-z]+/kotlin/ ]] ||
			befund "$datei:1: unjudged: Kotlin-Quelltext liegt allein unter src/<Quellsatz>/kotlin"
		;;
	*.java) befund "$datei:1: java-source: Java-Quelldatei, die Regeln gelten nur fuer Kotlin vollstaendig" ;;
	*) builds+=("$datei") ;;
	esac
	case "$datei" in
	*.gradle)
		befund "$datei:1: groovy-build: Gradle liest diese Datei vor der Kotlin-Fassung, zulaessig ist allein *.gradle.kts"
		;;
	build.gradle.kts) ;;
	*/build.gradle.kts)
		modulbuilds+=("$datei")
		[[ "$datei" =~ ^(modules/open-pep-[a-z-]+|adapters/(driving|driven)/[^/]+|compositions/[^/]+)/build\.gradle\.kts$ ]] ||
			befund "$datei:1: module-place: kein Ort fuer ein Modul"
		;;
	esac
done

# melde <regel> <meldung> <grep-argumente ...> — je Treffer ein Befund; gleiche Stellen nur einmal
melde() {
	local regel="$1" meldung="$2" stelle
	shift 2
	while IFS= read -r stelle; do
		befund "$stelle: $regel: $meldung"
	done < <({ LC_ALL=C grep -anH "$@" || true; } | sed -E 's/^([^:]+:[0-9]+):.*/\1/' | uniq)
}

# Der Name endet vor der Version eines Archivs, etwa in blf-api-1.0.0.jar.
while IFS= read -r treffer; do
	befund "$(sed -E 's/^([^:]+:[0-9]+):[^a-z]?(.*)/\1: blf-module: \2 ist ausgeschlossen, zulaessig ist allein blf-api/' \
		<<<"$treffer")"
done < <({ grep -anoHE '(^|[^A-Za-z0-9_-])blf-[a-z][a-z0-9]*(-[a-z][a-z0-9]*)*' "${builds[@]}" || true; } |
	grep -vE '[^a-z0-9-]blf-api$')

melde trusted-group "pauschale Ausnahme von der Pruefsumme" \
	-E '<trust|<verify-signatures>[[:space:]]*true' gradle/verification-metadata.xml
melde unjudged "Kommentar direkt hinter import" -E '(^|[[:space:];])import[[:space:]]*/[*/]' "${kotlin[@]}"
melde unjudged "Bytereihenfolge-Marke" $'^\xef\xbb\xbf' "${kotlin[@]}"
melde unjudged "Abhaengigkeiten stehen allein als Aufruf im Block dependencies" \
	-E '(^|[^A-Za-z0-9_])((add|apply)[[:space:]]*\(|dependencies[[:space:]]*\.)' "${modulbuilds[@]}"

for datei in "${modulbuilds[@]}"; do
	case "$datei" in adapters/* | compositions/*) ;; *) continue ;; esac
	while IFS=: read -r zeile _; do
		befund "$datei:$zeile: testkit-leak: zulaessig ist allein testImplementation(project(\":open-pep-testkit\"))"
	done < <(grep -an 'open-pep-testkit' "$datei" |
		grep -avE '^[0-9]+:[[:space:]]*testImplementation\(project\(":open-pep-testkit"\)\)[[:space:]]*$')
done

for wurzel in modules/*/src/main/kotlin adapters/*/*/src/main/kotlin compositions/*/src/main/kotlin; do
	[ ! -d "$wurzel" ] || grep -qE "^ +- $wurzel(/|\$)" .a-check.yml ||
		befund "$wurzel:1: root-missing: fehlt unter resolution in .a-check.yml"
done

bom="$(sed -e 's#/\*.*\*/##' -e '/\/\*/,/\*\//d' modules/open-pep-bom/build.gradle.kts)"
for datei in modules/open-pep-*/build.gradle.kts; do
	modul="$(basename "${datei%/*}")"
	grep -qxF "    \":$modul\": \"modules/$modul\"" .a-check.yml ||
		befund "$datei:1: place-missing: der Ort von :$modul fehlt unter build_edges in .a-check.yml"
	[ "$modul" = open-pep-bom ] || grep -qE "^[[:space:]]*api\(project\(\":$modul\"\)\)" <<<"$bom" ||
		befund "modules/open-pep-bom/build.gradle.kts:1: bom-missing: $modul fehlt"
done

exit "$status"
