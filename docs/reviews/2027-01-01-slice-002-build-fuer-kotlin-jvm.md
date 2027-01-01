# Review-Report: slice-002-build-fuer-kotlin-jvm — 2027-01-01

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen, Hard Rules und Konventionen.

**Gegenstand:** uncommitteter Arbeitsstand über `ada1326`, einschließlich unversionierter Dateien. Stand nach
`tools/harness/working-tree-hash.sh`: `1190921c5cfc…c363206`, berechnet vor dem Anlegen dieses Reports.

**Skill:** `.harness/skills/reviewer.md`, Version 2, SHA-256 `78dde672…65c7b` ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:** Plan von `slice-002`, `wave-001-baugrund`, `slice-003` und `slice-004`, Roadmap,
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md), LH-RB-05, LH-RB-06, LH-QA-09, `SPEC-014`,
`spec/architecture.md` §2, `AGENTS.md` §3, `harness/conventions.md` mit MR-001 und MR-002. Von den Vorgänger-Reports
ist r5 in Auszügen gelesen; er betrifft das Lastenheft, nicht dieses Modul.

**Einschränkungen des Laufs:** Die Läufe liefen in einem Klon mit überlagertem Arbeitsstand; JDK, Gradle-Ablage und
`d-check` waren aus dem Repo verlinkt. `make build-fetch` ist deshalb nicht von leerer Ablage aus geprüft. Die
DoD prüft der Verifier. Vorschläge verlangt der Auftrag, nicht der Skill; sie stehen getrennt und binden nicht.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Sensor-Datei sagt Rot zu, wenn ein Modul mit Testquellen keinen Test ausführt. Szenario: `AccessIdTest` bekommt `@Disabled`, eine Erwartung darin ist falsch; kein Test läuft, `make test` endet mit 0. Rot wird nur der Fall, dass Gradle gar keinen Test findet. Übersprungene Tests nennt weder die Ausgabe noch die Grenze. | LH-QA-09, Maintainability | `harness/sensors/test.md` · „ein Modul mit Testquellen führt keinen Test aus“ (Z. 5) | ja — `make test` mit `@Disabled` an der Klasse | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-2 | MEDIUM | Zugesagt ist, dass alle Module übersetzt und getestet werden; gebaut wird nur, was `settings.gradle.kts` einbindet. Szenario: Ein Modulverzeichnis mit Build-Datei und nicht übersetzbarem Code entsteht, die `include`-Zeile fehlt; `make gates` bleibt grün und stempelt den Nachweis. Auch ein eingebundenes Modul ganz ohne Testquellen ist grün. Beides fehlt in der Grenze; `slice-004` legt sechs weitere Module an. | LH-RB-05, Maintainability | `harness/sensors/test.md` · „übersetzt und testet alle Module“ (Z. 1); `settings.gradle.kts` · `include("open-pep-domain")` (Z. 17); `harness/README.md` · „alle Module übersetzen und testen“ (Z. 64) | ja — `make gates` mit nicht eingebundenem Modulverzeichnis | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-3 | LOW | „Jeder Lauf führt die Tests aus“ gilt für alle Module, hängt aber an einem Block in der Build-Datei des einen Moduls. Ein zweites Modul ohne diesen Block blieb beim Folgelauf `UP-TO-DATE` und grün, obwohl sein Test inzwischen gescheitert wäre. Für den heutigen Stand stimmt die Zusage. | Maintainability | `open-pep-domain/build.gradle.kts` · `outputs.upToDateWhen { false }` (Z. 22); `harness/sensors/test.md` · „ein früheres Ergebnis zählt nicht“ (Z. 6) | ja — zweites Modul, zwei Läufe | Zusage für alle Module nur je Modul umgesetzt |
| F-4 | LOW | Fehlen nur die Bibliotheken, endet `gradle.sh test` mit 1. Die Tabelle führt 1 als Befund (Übersetzung, Test oder Prüfsumme), und `make environment-check` ist in diesem Zustand grün. Ein unvollständiger Abruf liest sich so als Befund am Code; die Meldung nennt `make build-fetch` nicht. | LH-QA-09 | `harness/sensors/test.md` · „Befund von Gradle: Übersetzung, Test oder Prüfsumme“ (Z. 27); `tools/repo/gradle.sh` · „Exit 2: Umgebung unvollstaendig“ (Z. 11) | ja — `make test` ohne Abhängigkeits-Cache | Ausgang falsch beschrieben |
| F-5 | LOW | Der Kopf des Inventars sagt, ein abgeleitetes Soll stehe gegen `harness/mk/<lang>.mk` und werde vom Emissions-Wächter des erzeugenden Werkzeugs gehalten. Für die beiden neuen Zeilen stimmt beides nicht: Die Pins stehen in `tools/repo/tool-pins.txt` und im Wrapper, den Abgleich führt `tools/repo/gradle.sh`. | `AGENTS.md` §3.7, MR-002 | `tools/harness/environment-inventory.txt` · „"abgeleitet" steht gegen die Pin-Stelle im Sprach-Fragment“ (Z. 12–13) und die Zeilen `jdk21`, `gradle` | nein | Kommentar nennt falsche Kopplung |
| F-6 | INFO | `gradlew` ruft in `make test` weitere Werkzeuge auf, etwa `uname`, `xargs` und `tr`, die das Inventar nicht führt. Grenze 2 von `make environment-check` weist solche Lücken bereits allgemein aus. | LH-QA-09, `AGENTS.md` §3.1 | `gradlew` · `xargs -n1`; `harness/sensors/environment-check.md` · „weitere Standardwerkzeuge“ | nein | Werkzeug nicht im Inventar |
| F-7 | INFO | Die ADR verlangt Architekturprüfungen „mit dem ersten Code“; hier entsteht der erste Code ohne sie. Der Plan grenzt das ausdrücklich ab, `slice-004` in `open/` trägt die Pflicht, und `harness/README.md` behauptet die Prüfung nicht. | [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md) | `docs/plan/adr/0001-framework-in-hexagonaler-architektur.md` · „Mit dem ersten Code entstehen die Prüfungen“ | nein | Folgepflicht zeitversetzt |

### Vorschläge

| ID | Vorschlag |
|---|---|
| F-1 | Den Lauf rot werden lassen, wenn ein Modul mit Testquellen keinen Test tatsächlich ausgeführt hat; sonst den Satz auf „findet keinen Test“ begrenzen und übersprungene Tests als Grenze nennen. |
| F-2 | In `settings.gradle.kts` oder `gradle.sh` abbrechen, wenn ein Verzeichnis mit `build.gradle.kts` nicht eingebunden ist; ein Modul ohne Testquellen als Grenze nennen. |
| F-3 | Die Test-Einstellung mit dem zweiten Modul an eine gemeinsame Stelle legen und im Plan von `slice-004` vermerken. |
| F-4 | Fehlende Bibliotheken in der Zeile zu Exit 1 nennen, mit Verweis auf `make build-fetch`. |
| F-5 | Der Kopf gehört dem Werkzeug; eine Kommentarzeile direkt vor den zwei neuen Zeilen mit Pin-Stelle und Abgleich genügt. |
| F-6 | Keine Aktion nötig; bei der nächsten Pflege des Inventars mitnehmen. |
| F-7 | Keine Aktion in diesem Slice. |

## Belegte Gegenproben

| Eingriff in der Kopie | Ergebnis |
|---|---|
| keiner, Pfad des Klons mit Leerzeichen | `make gates` grün, Arbeitsbaum danach sauber |
| falsche Erwartung in `AccessIdTest` | `make gates` rot, kein Gate-Nachweis geschrieben |
| Testquelle ohne einen einzigen Test | rot |
| Prüfsumme in `verification-metadata.xml` geändert; JAR im Cache verfälscht | jeweils rot |
| Zeile `jdk21` aus dem Inventar entfernt | `make test` rot; `make environment-check` allein grün, wie in MR-002 beschrieben |
| Soll von Gradle im Inventar geändert; gepinntes JDK entfernt | `make environment-check` rot |
| `JAVA_HOME`, `JAVA_TOOL_OPTIONS` und `ORG_GRADLE_PROJECT_*` gesetzt | ohne Wirkung, grün |
| Quellpaket namens `build` | für git sichtbar |

Die Prüfsummen von Gradle-Distribution, Wrapper-JAR und JDK stimmen mit den veröffentlichten Werten der Hersteller
überein. Von 112 Artefakten in `verification-metadata.xml` stehen 111 mit gleicher Summe auch in Open IAM; das übrige
ist das Plugin-POM von Kotlin 2.4.21.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `gradlew`, `gradle/`, `gradle.properties`, `.gitignore` | geprüft, ohne Befund außer F-6; `gradlew` und Wrapper-JAR gleich dem Stand in Open IAM |
| `tools/repo/` | geprüft, ohne eigenen Befund; Ausgang siehe F-4 |
| `open-pep-domain/src/` | geprüft, ohne Befund; keine Abhängigkeit des Kerns auf Produkt, Protokoll oder Framework |
| `repo.mk` | geprüft, ohne Befund; `test` hängt an der Gate-Kette und an `environment-check` |
| `harness/conventions.md`, `harness/conventions/` | geprüft, ohne Befund; im Index steht für MR-001 ein reiner Umzug |
| `README.md`, `README.de.md`, `AGENTS.md` | geprüft, ohne Befund |
| Suppression, Gate-Lockerung, Geheimnisse, interne Adressen | geprüft, ohne Befund; `.d-check.yml` ist unverändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Gate-Vertrag sagt mehr zu als das Gate prüft (2×) · Zusage für alle Module nur je
Modul umgesetzt · Ausgang falsch beschrieben · Kommentar nennt falsche Kopplung · Werkzeug nicht im Inventar ·
Folgepflicht zeitversetzt

## Verdikt

**Merge-blockierend:** ja, wegen F-1 und F-2.

**Übergabe:** Findings an den Implementer, die Finding-Klassen in die Closure-Notiz von `slice-002` §7. Der Report
ersetzt keine Verifikation der DoD.
