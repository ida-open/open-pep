#!/usr/bin/env bash
# architecture-fixtures.sh — belegt je Architekturregel, dass ein Verstoss rot ist (LH-RB-06).
# Jeder Fall legt in einer Kopie der echten Regeln und Build-Dateien Dateien an und vergleicht die gemeldeten Paare
# `pfad regel` genau; ein zusaetzlicher Befund ist ebenso ein Fehler wie ein fehlender. Ausgenommen ist ein zusaetzlicher
# Befund cycle: Eine verbotene Gegenkante schliesst auch einen Zyklus. Faelle ohne Erwartung sind erlaubte Formen und
# muessen gruen sein.
# Grenze: Belegt ist je Regel mindestens ein Vertreter, nicht jede Schreibweise.
# Exit 0: alle Faelle wie erwartet, sonst 1.
set -euo pipefail

repo="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
basis="$tmp/basis"
baum=""
quelle=src/main/kotlin/io/github/pt9912/openpep
paket=io.github.pt9912.openpep
nummer=0

# Je Modul ein Typ, damit Importe ein auffindbares Ziel haben. Die Quellen des Repos bleiben draussen.
mkdir -p "$basis/gradle"
cp "$repo/.a-check.yml" "$basis/"
cp "$repo/gradle/libs.versions.toml" "$repo/gradle/verification-metadata.xml" "$basis/gradle/"
typ() {
	mkdir -p "$basis/$1/$quelle/$2"
	printf 'package %s.%s\n\npublic interface %s\n' "$paket" "$2" "$3" >"$basis/$1/$quelle/$2/$3.kt"
}
typ modules/open-pep-domain domain Modell
# Die Quellwurzeln der erdachten Adapter und Kompositionen; resolution ist der letzte Block der Regeln.
for ort in adapters/driving/{eins,vier,blf} adapters/driven/{zwei,vier,blf} compositions/{drei,vier}; do
	echo "      - $ort/$quelle" >>"$basis/.a-check.yml"
done
typ modules/open-pep-api api Eingang
typ modules/open-pep-adapter-api adapterapi Ausgang
typ modules/open-pep-core core Ablauf
typ modules/open-pep-testkit testkit Vertragsfall
typ modules/open-pep-context-verifier contextverifier Pruefung
for modul in "$repo"/modules/open-pep-*/; do
	modul="modules/$(basename "$modul")"
	mkdir -p "$basis/$modul"
	cp "$repo/$modul/build.gradle.kts" "$basis/$modul/"
done

neu() {
	nummer=$((nummer + 1))
	baum="$tmp/fall-$nummer"
	cp -r "$basis" "$baum"
}
datei() {
	mkdir -p "$baum/$(dirname "$1")"
	printf '%b\n' "$2" >>"$baum/$1"
}
# vergleiche <name> <baum> [<pfad regel> ...] — schreibt bei Abweichung <baum>.fehler
vergleiche() {
	local name="$1" ort="$2" ist soll status=0
	shift 2
	soll="$(printf '%s\n' "$@" | sed '/^$/d' | LC_ALL=C sort -u)"
	bash "$repo/tools/repo/architecture.sh" check "$ort" >"$ort.aus" 2>"$ort.err" || status=$?
	ist="$(sed -nE 's/^([^:]+):[0-9]+: ([a-z-]+): .*/\1 \2/p' "$ort.aus" | LC_ALL=C sort -u)"
	[[ "$soll" == *" cycle"* ]] || ist="$(sed '/ cycle$/d' <<<"$ist")"
	if [ "$ist" != "$soll" ] || [ "$status" -ne $((${#soll} > 0 ? 1 : 0)) ]; then
		printf 'architecture-fixtures: %s\n  erwartet: %s\n  gemeldet: %s (Exit %s)\n' \
			"$name" "${soll//$'\n'/, }" "${ist//$'\n'/, }" "$status" >"$ort.fehler"
		cat "$ort.err" >>"$ort.fehler"
	fi
	touch "$ort.fertig"
}
# pruefe <name> [<pfad regel> ...] — prueft den zuletzt angelegten Baum im Hintergrund, hoechstens acht zugleich
pruefe() {
	local name="$1"
	shift
	while [ "$(jobs -rp | wc -l)" -ge 8 ]; do wait -n || true; done
	vergleiche "$name" "$baum" "$@" &
}
# import <modul> <paketteil> <regeln, durch Komma getrennt> <name> [<name> ...] — je Name eine Datei mit Import und
# ein eigener Lauf
import() {
	local modul="$1" teil="$2" regeln="$3" name
	shift 3
	local erwartet=() regel
	for regel in ${regeln//,/ }; do erwartet+=("$modul/$quelle/$teil/Fall.kt $regel"); done
	for name; do
		neu
		datei "$modul/$quelle/$teil/Fall.kt" "package $paket.$teil\n\nimport $name"
		pruefe "$modul importiert $name" "${erwartet[@]}"
	done
}
# kante <build-datei> <regel> <projekt> [<projekt> ...] — je Projekt eine Build-Datei und ein eigener Lauf
kante() {
	local build="$1" regel="$2" projekt
	shift 2
	for projekt; do
		neu
		datei adapters/driving/eins/build.gradle.kts ''
		datei adapters/driven/zwei/build.gradle.kts ''
		datei compositions/drei/build.gradle.kts ''
		datei "$build" "dependencies {\n    implementation(project(\":$projekt\"))\n}"
		case "$build" in
		modules/open-pep-*) pruefe "$build haengt von $projekt ab" "$build shape-unlisted" ${regel:+"$build $regel"} ;;
		*) pruefe "$build haengt von $projekt ab" ${regel:+"$build $regel"} ;;
		esac
	done
}

neu
pruefe "Bestand"

# Schichttabelle: jede verbotene Richtung als Import.
import modules/open-pep-domain domain core-impurity $paket.{api.Eingang,adapterapi.Ausgang,core.Ablauf}
import modules/open-pep-domain domain core-impurity $paket.testkit.Vertragsfall
import modules/open-pep-domain domain wrong-direction $paket.contextverifier.Pruefung
import modules/open-pep-api api wrong-direction $paket.{adapterapi.Ausgang,core.Ablauf,contextverifier.Pruefung}
import modules/open-pep-api api port-impurity $paket.testkit.Vertragsfall
import modules/open-pep-adapter-api adapterapi wrong-direction $paket.{api.Eingang,core.Ablauf,contextverifier.Pruefung}
import modules/open-pep-adapter-api adapterapi port-impurity $paket.testkit.Vertragsfall
import modules/open-pep-core core app-impurity $paket.testkit.Vertragsfall
import modules/open-pep-core core wrong-direction $paket.contextverifier.Pruefung
import modules/open-pep-testkit testkit wrong-direction $paket.{core.Ablauf,contextverifier.Pruefung}
import modules/open-pep-context-verifier contextverifier wrong-direction $paket.{api.Eingang,adapterapi.Ausgang,core.Ablauf}
import modules/open-pep-context-verifier contextverifier tech-leak $paket.testkit.Vertragsfall
import modules/open-pep-core core '' $paket.{domain.Modell,api.Eingang,adapterapi.Ausgang} java.util.UUID java.time.Instant \
	java.security.Signature java.security.spec.X509EncodedKeySpec

# Dieselbe Tabelle als Abhaengigkeit im Build, auch fuer Adapter und Kompositionen.
kante modules/open-pep-domain/build.gradle.kts core-impurity open-pep-api open-pep-adapter-api open-pep-core adapters:driving:eins
kante modules/open-pep-domain/build.gradle.kts wrong-direction open-pep-testkit open-pep-context-verifier compositions:drei
kante modules/open-pep-api/build.gradle.kts wrong-direction open-pep-adapter-api open-pep-core open-pep-testkit compositions:drei
kante modules/open-pep-adapter-api/build.gradle.kts wrong-direction open-pep-api open-pep-core open-pep-testkit compositions:drei
kante modules/open-pep-api/build.gradle.kts port-impurity adapters:driving:eins adapters:driven:zwei
kante modules/open-pep-adapter-api/build.gradle.kts port-impurity adapters:driving:eins adapters:driven:zwei
kante modules/open-pep-core/build.gradle.kts app-impurity adapters:driving:eins adapters:driven:zwei
kante modules/open-pep-core/build.gradle.kts wrong-direction open-pep-testkit compositions:drei
kante modules/open-pep-testkit/build.gradle.kts wrong-direction open-pep-core adapters:driving:eins adapters:driven:zwei \
	compositions:drei
kante modules/open-pep-context-verifier/build.gradle.kts wrong-direction open-pep-api open-pep-core adapters:driving:eins \
	adapters:driven:zwei compositions:drei
kante adapters/driving/vier/build.gradle.kts port-direction-mismatch open-pep-adapter-api
kante adapters/driven/vier/build.gradle.kts port-direction-mismatch open-pep-api
kante adapters/driving/vier/build.gradle.kts wrong-direction open-pep-core open-pep-context-verifier \
	compositions:drei
kante adapters/driven/vier/build.gradle.kts wrong-direction open-pep-core open-pep-context-verifier \
	compositions:drei
kante adapters/driving/vier/build.gradle.kts lateral-adapter adapters:driving:eins adapters:driven:zwei
kante adapters/driven/vier/build.gradle.kts lateral-adapter adapters:driving:eins adapters:driven:zwei
for ort in adapters/driving/vier adapters/driven/vier compositions/vier; do
	kante $ort/build.gradle.kts testkit-leak open-pep-testkit
	neu
	datei $ort/build.gradle.kts 'dependencies {\n    testImplementation(project(":open-pep-testkit"))\n}'
	datei $ort/src/test/kotlin/FallTest.kt "import $paket.testkit.Vertragsfall"
	pruefe "$ort nutzt das Testkit in Tests"
	neu
	datei $ort/$quelle/vier/Fall.kt "package $paket.vier\n\nimport $paket.testkit.Vertragsfall"
	pruefe "$ort importiert das Testkit" "$ort/$quelle/vier/Fall.kt forbidden-construct" \
		"$ort/$quelle/vier/Fall.kt tech-leak"
	for name in "$paket.\`testkit\`" "$paket. testkit" "$paket\n.testkit"; do
		for import in "import " "import/* */"; do
			neu
			datei $ort/$quelle/vier/Fall.kt "package $paket.vier\n\n$import$name.Vertragsfall"
			pruefe "$ort mit $import$name" "$ort/$quelle/vier/Fall.kt tech-leak"
		done
	done
	neu
	datei $ort/$quelle/vier/Fall.kt "package $paket.vier\n\ninternal val fall: $paket.\`testkit\`.Vertragsfall? = null"
	pruefe "$ort nennt das Testkit mit Backticks" "$ort/$quelle/vier/Fall.kt tech-leak"
	# Ein Paket src.test im ausgelieferten Code ist kein Testverzeichnis.
	neu
	datei $ort/$quelle/vier/src/test/Fall.kt "package $paket.vier.src.test\n\nimport $paket.\`testkit\`.Vertragsfall"
	pruefe "$ort importiert das Testkit im Paket src.test" "$ort/$quelle/vier/src/test/Fall.kt tech-leak"
done
for ort in adapters/driving/vier adapters/driven/vier; do
	neu
	datei $ort/$quelle/vier/Fall.kt "package $paket.vier\n\ninternal val fall: $paket.core.Ablauf? = null"
	pruefe "$ort nennt den Kern ohne Import" "$ort/$quelle/vier/Fall.kt wrong-direction"
done
kante adapters/driving/vier/build.gradle.kts '' open-pep-domain open-pep-api
kante adapters/driven/vier/build.gradle.kts '' open-pep-domain open-pep-adapter-api
kante compositions/vier/build.gradle.kts '' open-pep-core open-pep-context-verifier adapters:driving:eins \
	adapters:driven:zwei open-pep-domain open-pep-api open-pep-adapter-api open-pep-bom

neu
datei modules/open-pep-api/$quelle/api/Fall.kt "package $paket.api\n\nimport $paket.adapterapi.Ausgang"
datei modules/open-pep-adapter-api/$quelle/adapterapi/Fall.kt "package $paket.adapterapi\n\nimport $paket.api.Eingang"
pruefe "Zyklus zwischen den Ports" "modules/open-pep-api/$quelle/api/Fall.kt wrong-direction" \
	"modules/open-pep-adapter-api/$quelle/adapterapi/Fall.kt wrong-direction" \
	"modules/open-pep-adapter-api/$quelle/adapterapi/Fall.kt cycle"

# Kryptografie des JDK: frei allein in der Anwendungsschicht.
for teil in "open-pep-domain domain" "open-pep-api api" "open-pep-adapter-api adapterapi" \
	"open-pep-context-verifier contextverifier"; do
	import "modules/${teil% *}" "${teil#* }" import-unlisted java.security.Signature
done

# Protokolle, Produkte und BLF: als Import, als ausgeschriebener Name und als Abhaengigkeit.
for ziel in "modules/open-pep-domain domain core-impurity" "modules/open-pep-api api port-impurity" \
	"modules/open-pep-adapter-api adapterapi port-impurity" "modules/open-pep-core core app-impurity" \
	"modules/open-pep-context-verifier contextverifier tech-leak"; do
	read -r modul teil regel <<<"$ziel"
	import "$modul" "$teil" "$regel,import-unlisted" java.net.http.HttpClient io.netty.channel.Channel org.springframework.web.Filter \
		io.github.pt9912.openiam.blf.api.AccessPort
	import "$modul" "$teil" import-unlisted unbekannt.produkt.Client java.util.logging.Logger \
		java.util.concurrent.Executor java.security.KeyStore
	neu
	datei "$modul/$quelle/$teil/Fall.kt" "package $paket.$teil\n\ninternal val fall: java.net.http.HttpClient? = null"
	pruefe "$modul nennt HttpClient ohne Import" "$modul/$quelle/$teil/Fall.kt $regel" \
		"$modul/$quelle/$teil/Fall.kt import-unlisted"
	neu
	datei "$modul/build.gradle.kts" 'dependencies {\n    implementation(libs.irgendein.produkt)\n}'
	pruefe "$modul haengt ueber den Katalog von einem Produkt ab" "$modul/build.gradle.kts shape-unlisted"
done
neu
datei modules/open-pep-bom/build.gradle.kts 'dependencies {\n    api("fremde.gruppe:produkt:1.0")\n}'
pruefe "open-pep-bom nennt ein Produkt" "modules/open-pep-bom/build.gradle.kts shape-unlisted"
for ort in adapters/driving/eins adapters/driven/zwei; do
	neu
	datei $ort/src/main/kotlin/Fall.kt 'import io.github.pt9912.openiam.blf.api.AccessPort\nimport java.net.http.HttpClient'
	pruefe "$ort importiert den BLF" "$ort/src/main/kotlin/Fall.kt tech-leak"
	neu
	datei "$(dirname $ort)/blf/src/main/kotlin/Fall.kt" 'import io.github.pt9912.openiam.blf.api.AccessPort'
	datei "$(dirname $ort)/blf/build.gradle.kts" \
		'dependencies {\n    implementation("io.github.pt9912.openiam:blf-api:1.0.0")\n}'
	pruefe "$(dirname $ort)/blf nutzt blf-api"
done

import modules/open-pep-testkit testkit tech-leak,forbidden-construct io.github.pt9912.openiam.blf.api.AccessPort
neu
datei compositions/drei/src/main/kotlin/Fall.kt 'import io.github.pt9912.openiam.blf.api.AccessPort'
pruefe "Komposition importiert den BLF" "compositions/drei/src/main/kotlin/Fall.kt forbidden-construct" \
	"compositions/drei/src/main/kotlin/Fall.kt tech-leak"

neu
datei adapters/driven/zwei/$quelle/zwei/Technik.kt "package $paket.zwei\n\npublic class Technik"
datei adapters/driving/eins/$quelle/eins/Fall.kt "package $paket.eins\n\nimport $paket.zwei.Technik"
pruefe "Adapter importiert einen anderen" "adapters/driving/eins/$quelle/eins/Fall.kt lateral-adapter"
neu
datei adapters/driving/neu/src/main/kotlin/Fall.kt 'package neu'
pruefe "Quellwurzel nicht eingetragen" "adapters/driving/neu/src/main/kotlin root-missing"
neu
datei gradle/verification-metadata.xml '<component group="io.github.pt9912.openiam" name="blf-api" version="1.0.0">'
datei gradle/verification-metadata.xml '<artifact name="blf-api-1.0.0.jar"/><artifact name="blf-api-1.0.0-RC1.pom"/>'
pruefe "blf-api mit Pruefsumme"
neu
datei gradle/verification-metadata.xml '<trust group="io.github.pt9912.openiam"/>'
pruefe "Gruppe ohne Pruefsumme" "gradle/verification-metadata.xml trusted-group"
neu
datei gradle/verification-metadata.xml '<trusted-key id="0" group="io.github.pt9912.openiam"/>'
pruefe "Gruppe mit vertrautem Schluessel" "gradle/verification-metadata.xml trusted-group"
neu
datei adapters/driven/eins/build.gradle 'dependencies { implementation "io.github.pt9912.openiam:blf-policy:1" }'
pruefe "blf-policy in Groovy" "adapters/driven/eins/build.gradle blf-module" "adapters/driven/eins/build.gradle groovy-build"

# Umsetzungen des BLF: in jedem Modul, in Tests, im Katalog und mittelbar ueber die Pruefsummenliste.
for name in blf-policy blf-decision blf-engine blf-api-http; do
	neu
	datei adapters/driven/blf/build.gradle.kts "dependencies {\n    testImplementation(libs.x)\n    // $name\n}"
	pruefe "$name in einer Build-Datei" "adapters/driven/blf/build.gradle.kts blf-module"
	neu
	datei gradle/libs.versions.toml "x = { module = \"io.github.pt9912.openiam:$name\" }"
	pruefe "$name im Versionskatalog" "gradle/libs.versions.toml blf-module"
	neu
	datei gradle/verification-metadata.xml "<component group=\"io.github.pt9912.openiam\" name=\"$name\"/>"
	pruefe "$name mittelbar" "gradle/verification-metadata.xml blf-module"
done

# Abdeckung: Quelltext ausserhalb der Schichten und in Java.
neu
datei sonstiges/src/main/kotlin/Fall.kt 'package sonstiges'
pruefe "Quelldatei ohne Schicht" "sonstiges/src/main/kotlin/Fall.kt layer-unassigned"
neu
datei sonstiges/build.gradle.kts ''
pruefe "Modul ohne Schicht" "sonstiges/build.gradle.kts layer-unassigned" "sonstiges/build.gradle.kts module-place"
# Ein Modul des Frameworks liegt allein unter modules/open-pep-<name>.
for ort in open-pep-core open-pep-neu modules/neu; do
	neu
	datei $ort/build.gradle.kts ''
	pruefe "Modul in $ort" "$ort/build.gradle.kts layer-unassigned" "$ort/build.gradle.kts module-place"
	neu
	datei $ort/src/main/kotlin/Fall.kt "package $paket.fall"
	# Unter modules/ verlangt das Gate zusaetzlich die Quellwurzel.
	case "$ort" in modules/*) wurzel="$ort/src/main/kotlin root-missing" ;; *) wurzel="" ;; esac
	pruefe "Quelldatei in $ort" "$ort/src/main/kotlin/Fall.kt layer-unassigned" ${wurzel:+"$wurzel"}
done
for modul in "$repo"/modules/open-pep-*/; do
	modul="$(basename "$modul")"
	neu
	sed -i "/^    \":$modul\": /d" "$baum/.a-check.yml"
	pruefe "$modul ohne Ort unter build_edges" "modules/$modul/build.gradle.kts place-missing"
done
neu
sed -i 's#^    ":open-pep-api": .*#    ":open-pep-api": "modules/open-pep-core"#' "$baum/.a-check.yml"
pruefe "Modul mit falschem Ort unter build_edges" "modules/open-pep-api/build.gradle.kts place-missing" \
	"modules/open-pep-testkit/build.gradle.kts wrong-direction"
neu
datei adapters/driven/open-pep-core/build.gradle.kts ''
datei modules/open-pep-domain/build.gradle.kts 'dependencies {\n    implementation(project(":open-pep-core"))\n}'
pruefe "Kante trotz zweitem Verzeichnis gleichen Namens" "modules/open-pep-domain/build.gradle.kts core-impurity" \
	"modules/open-pep-domain/build.gradle.kts shape-unlisted"
neu
datei modules/open-pep-core/$quelle/core/build/Fall.kt "package $paket.core.build\n\nimport java.net.http.HttpClient"
pruefe "Paket namens build" "modules/open-pep-core/$quelle/core/build/Fall.kt app-impurity" \
	"modules/open-pep-core/$quelle/core/build/Fall.kt import-unlisted"
neu
datei modules/open-pep-core/$quelle/core/src/test/Fall.kt "package $paket.core.src.test\n\nimport java.net.http.HttpClient"
pruefe "Paket namens src.test" "modules/open-pep-core/$quelle/core/src/test/Fall.kt app-impurity" \
	"modules/open-pep-core/$quelle/core/src/test/Fall.kt import-unlisted"
neu
datei modules/open-pep-core/src/test/kotlin/Fall.kt 'import java.net.http.HttpClient'
pruefe "Testquelle"
neu
datei adapters/driving/build/build.gradle.kts 'dependencies {\n    implementation(project(":open-pep-core"))\n}'
pruefe "Adapter namens build" "adapters/driving/build/build.gradle.kts wrong-direction"
for ort in modules/open-pep-core adapters/driving/eins; do
	neu
	datei $ort/build.gradle "dependencies { implementation project(':open-pep-testkit') }"
	pruefe "$ort mit Groovy-Build-Datei" "$ort/build.gradle groovy-build"
	neu
	datei $ort/netz/build.gradle.kts 'dependencies {\n    implementation("fremde.gruppe:produkt:1.0")\n}'
	pruefe "$ort mit Untermodul" "$ort/netz/build.gradle.kts module-place"
done
neu
sed -i 's#^ *api(project(":open-pep-core#        // &#' "$baum/modules/open-pep-bom/build.gradle.kts"
pruefe "BOM mit auskommentiertem Modul" "modules/open-pep-bom/build.gradle.kts bom-missing"
neu
sed -i '/open-pep-core/d' "$baum/modules/open-pep-bom/build.gradle.kts"
pruefe "BOM ohne ein Modul" "modules/open-pep-bom/build.gradle.kts bom-missing"

# verboten <name> <inhalt> — der Kern nennt java.net.http.HttpClient, und das Gate meldet den Namen selbst
verboten() {
	neu
	datei "modules/open-pep-core/$quelle/core/Fall.kt" "$2"
	pruefe "$1" "modules/open-pep-core/$quelle/core/Fall.kt app-impurity" "modules/open-pep-core/$quelle/core/Fall.kt import-unlisted"
}

# Gueltige Schreibweisen eines verbotenen Imports: Kommentar, Zeichenkette davor, zwei Anweisungen, Zeilenende CR.
http=java.net.http.HttpClient
text='"""'
for zeile in "import/* */$http" "import /* */ $http" "/* */ import $http" "import java.net/* */.http.HttpClient" \
	"import/* /* */ */$http" "/* /* */ */ import $http" "/*\n/* */\n*/ import $http" "import/*\n*/$http" \
	"import java.util.UUID; import $http" "import java.util.UUID import $http" "// \x00\nimport/* */$http" \
	"val fall: $http? = null" "val fall: java.net/* */.http.HttpClient? = null" \
	"val fall: java.net./* */http.HttpClient? = null" "val fall: java.net.\`http\`.HttpClient? = null" \
	"val fall: \`java\`.\`net\`.\`http\`.\`HttpClient\`? = null"; do
	verboten "Schreibweise $zeile" "package $paket.core\n\n$zeile"
done
for zeile in "package $paket.core; import $http" "package $paket.core import $http" \
	"@file:Suppress(\"x\") import $http" "package $paket.core\r\rimport $http\r"; do
	verboten "Schreibweise $zeile" "$zeile"
done
for davor in "$text\n\`\n$text" "$text\n/*\n$text" '"${"/*"}"' "${text}a \"/*\" b$text"; do
	for zeile in "import $http" "import/* */$http"; do
		verboten "$zeile hinter $davor" \
			"@file:Suppress($davor)\n/* Lizenz */\npackage $paket.core\n\n$zeile\n\n// siehe **/x"
	done
done
for zeile in "/* /* */ import $http */" "/*\nimport java.util.UUID; import $http\n*/" \
	"val fall = $text\nimport $http\n$text" "import java.util.UUID; import java.time.Instant" \
	"import/* */java.util.UUID"; do
	neu
	datei "modules/open-pep-core/$quelle/core/Fall.kt" "package $paket.core\n\n$zeile"
	pruefe "kein verbotener Import: $zeile"
done

# Schreibweisen, die a-check nicht beurteilt.
neu
datei modules/open-pep-core/$quelle/core/Fall.kt "package $paket.core\n\nval fall = $text"
pruefe "offene Zeichenkette" "modules/open-pep-core/$quelle/core/Fall.kt unjudged"
neu
datei modules/open-pep-core/$quelle/core/Fall.kt "package $paket.core\n\nval fall: java.net.\n    http.HttpClient? = null"
pruefe "Name ueber zwei Zeilen" "modules/open-pep-core/$quelle/core/Fall.kt unjudged"

neu
datei "modules/open-pep-core/$quelle/core/Ein Fall.kt" "package $paket.core\n\nval fall: java.net.\n    http.HttpClient? = null"
pruefe "Leerzeichen im Dateinamen" "modules/open-pep-core/$quelle/core/Ein Fall.kt unjudged"
neu
datei modules/open-pep-core/$quelle/core/Fall.kt "\xef\xbb\xbfimport java.util.UUID"
pruefe "Bytereihenfolge-Marke" "modules/open-pep-core/$quelle/core/Fall.kt unjudged"
for zeile in '// \x00\ndependencies.create(":open-pep-core")' 'dependencies.create(":open-pep-core")' 'dependencies.add("implementation", project(":open-pep-core"))' 'apply(from = "../mehr.gradle.kts")' \
	'dependencies {\n    add("implementation", project(":open-pep-core"))\n}'; do
	neu
	datei adapters/driving/eins/build.gradle.kts "$zeile"
	pruefe "Build-Datei mit $zeile" "adapters/driving/eins/build.gradle.kts unjudged"
done

neu
datei modules/open-pep-core/$quelle/core/build/Fall.java 'class Fall {}'
pruefe "Java im Paket build" "modules/open-pep-core/$quelle/core/build/Fall.java java-source"
neu
datei adapters/driving/eins/src/main/java/Fall.kt 'package eins'
pruefe "Kotlin unter src/main/java" "adapters/driving/eins/src/main/java/Fall.kt unjudged"
neu
sed -i '1i /* Versionen */' "$baum/modules/open-pep-bom/build.gradle.kts"
pruefe "BOM mit Kommentar"
neu
datei adapters/driving/eins/build/generated/Fall.java 'class Fall {}'
datei adapters/driving/eins/build/generated/Fall.kt 'import io.github.pt9912.openiam.blf.api.AccessPort'
pruefe "Build-Ausgabe eines Adapters"
neu
datei modules/open-pep-core/build/generated/Fall.java 'class Fall {}'
datei modules/open-pep-core/build/generated/Fall.kt 'import java.net.http.HttpClient'
pruefe "Build-Ausgabe eines Moduls"
import modules/open-pep-testkit testkit '' org.junit.jupiter.api.Test
neu
datei modules/open-pep-core/src/main/java/Fall.java 'class Fall {}'
pruefe "Java-Quelldatei" "modules/open-pep-core/src/main/java/Fall.java java-source"

wait
fehler=0
for ((i = 1; i <= nummer; i++)); do
	[ -e "$tmp/fall-$i.fertig" ] || echo "architecture-fixtures: Fall $i endete ohne Ergebnis" >"$tmp/fall-$i.fehler"
	if [ -e "$tmp/fall-$i.fehler" ]; then
		cat "$tmp/fall-$i.fehler" >&2
		fehler=$((fehler + 1))
	fi
done
echo "architecture-fixtures: $nummer Faelle, $fehler Fehler"
[ "$fehler" -eq 0 ]
