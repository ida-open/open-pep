# Verifikationsbericht: slice-003-laufzeitmatrix — 2027-01-01

**Art:** Verifikation gegen DoD, Plan, [LH-RB-05](../../spec/lastenheft.md#lh-rb-05--plattform) und
[LH-QA-09](../../spec/lastenheft.md#lh-qa-09--umgebungs-zusage); kein Review.

**Rolle:** Verifier, Claude (claude-opus-5-6), eigener Kontext. **Datum:** 2027-01-01.

**Regelwerk:** `v7.2.0` · `regelwerk/modul-11-verification.md`.

**Gegenstand:** uncommitteter Arbeitsstand über `6351c47`, Stand nach `tools/harness/working-tree-hash.sh`:
`2187b4c0633c…18278569de`, vor und nach den Proben gleich, berechnet ohne diesen Bericht. Er enthält die Korrekturen zu
F-2 bis F-6 des Reviews, die vorher nur der Autor gelesen hatte.

## Gesamturteil

**Bestätigt.** Beide Liefer-Punkte sind im Arbeitsstand erfüllt, belegt durch einen eigenen Lauf der ganzen Matrix.
Zwei Befunde LOW und einer INFO bleiben; keiner macht ein Gate zu Unrecht grün, keiner blockiert den Commit. Die
Closure-Punkte sind offen und hier nicht bestätigt.

## DoD-Punkte

| DoD-Punkt | Ergebnis | Eigener Beleg |
|---|---|---|
| LH-RB-05: Tests gegen jede Kombination, jede einzeln ausgewiesen | **erfüllt** | `tools/repo/gradle.sh test` in einer Kopie: Exit 0, vier Zeilen `Matrix:`; siehe „Lauf der Matrix“ |
| Versionen an genau einer Stelle | **erfüllt**, siehe V-3 | JDKs in `tools/repo/tool-pins.txt`, Kotlin in `gradle/libs.versions.toml`; Build und Skript lesen dort. Suche über das Repo: sonst nennt nur das Umgebungs-Inventar die JDK-Nummern, als geprüftes Soll |
| Ein fehlendes JDK ist rot | **erfüllt** | siehe „Fehlende und falsche Versionen“ |
| `make gates` grün | **im Arbeitsstand belegt**, nicht selbst ausgeführt | der Gate-Nachweis des Repos trägt den Hash oben und `6351c47`. Auf `main` nach dem Commit zu wiederholen |
| Review liegt vor, kein Self-Review | **erfüllt** für die geprüfte Fassung | Report zu `slice-003`. Die Korrekturen danach prüft allein dieser Bericht |
| Doku-Update, Gates in §Sensors | **erfüllt**, Einschränkung V-1 und V-2 | `harness/README.md` und die Sensor-Datei nennen Matrix, Bindung und Grenze; ein neues Target gibt es nicht |
| Closure-Notiz, Beobachtungs-Register, Ausgang der Risiken | **offen** | entsteht erst bei der Closure |

## Lauf der Matrix

| Kombination | Tests | Module |
|---|---|---|
| JDK 21.0.13.1, Kotlin 2.5.0 | 85 | 2 |
| JDK 25.0.5.1, Kotlin 2.5.0 | 85 | 2 |
| JDK 21.0.13.1, Kotlin 2.4.21 | 85 | 2 |
| JDK 25.0.5.1, Kotlin 2.4.21 | 85 | 2 |

- Die Testberichte aller vier Kombinationen nennen dieselben 85 Tests, verglichen nach Klasse und Name.
- Beide Kotlin-Versionen haben alle vier Module mit Quelltext übersetzt, auch die zwei ohne Tests.
- Gesetztes `JAVA_HOME` und `JAVA_TOOL_OPTIONS` blieben ohne Wirkung.

## Fehlende und falsche Versionen

„Künstlich“ heißt: ein Ersatz für `gradlew` liefert die Meldungen, geprüft ist die Logik des Skripts.

| Probe in der Kopie | Ergebnis |
|---|---|
| JDK 25 fehlt; JDK 21 fehlt | `gradle.sh`: Exit 2, „JDK … fehlt“, kein Aufruf von Gradle; `make environment-check` nennt das JDK als unlesbar |
| Pin gestrichen; Pin geändert; Soll im Inventar geändert | jeweils Exit 2, kein Aufruf von Gradle |
| zweimal dieselbe Kotlin-Minor-Version; `kotlinVorherige` gestrichen | jeweils Exit 2, kein Aufruf von Gradle |
| JDK 21 an der Stelle von JDK 25 | `make environment-check` nennt Soll 25.0.5.1 und Ist 21.0.13.1 |
| gestartetes JDK 25.0.5.1 bei Soll 25.0.6, echtes Gradle | Exit 1: „lief mit JDK 25.0.5.1 … statt JDK 25.0.6“ |
| Kotlin-Angabe übergangen, echtes Gradle (F-1 des Reviews) | Exit 1; der zweite Lauf meldet 2.5.0 und zählt nicht |

## Korrekturen nach dem Review

| Finding | Ergebnis | Beleg |
|---|---|---|
| F-2, Module ohne Kotlin-Plugin | **behoben**, Rest siehe V-1 | echtes Gradle, Modul mit `java-library` und scheiterndem Java-Test: rot auf beiden JDKs, in der Auswertung einzeln genannt |
| F-3, Lauf nach einem Befund | **behoben** | echtes Gradle, Test scheitert nur auf JDK 25: Die übrigen Module und der Lauf mit Kotlin 2.4.21 liefen weiter, Exit 1 |
| F-4, Skriptkopf und `gradle.properties` | **behoben** für Exit-Code und JDKs; eine Aussage im Skriptkopf siehe V-2 | gelesen, Exit-Codes durch die Proben bestätigt |
| F-5, Kommentar zum Ausgabeverzeichnis | **behoben** | gelesen; er beschreibt den Zustand |
| F-6, Nachweis ohne Träger | **behoben** | Zeile wave-007 der Roadmap nennt den Nachweis der Laufzeiten und LH-RB-05, passend zu §1 des Plans |

Exit-Logik, künstlich: Nur der vollständige Fall endet mit 0. Mit 1 enden ein Befund im ersten, im zweiten oder in
beiden Läufen, auch wenn alle Ergebnisse da sind; ein fehlendes Modul trotz grünem Gradle; null Tests; zweimal dasselbe
JDK; übergangene Kotlin-Angabe; abgebrochenes Gradle. In jedem dieser Fälle liefen beide Aufrufe.

## Plan gegen Umsetzung

- Aus §3 ist alles umgesetzt. Statt eines eigenen Targets führt `make test` die Matrix aus; `repo.mk` und
  `harness/README.md` sagen das.
- Nicht in §3, aber Folge davon: Wrapper `jdk25`, Prüfsummen, READMEs, Sensor-Dateien, Roadmap.
- `gradle/verification-metadata.xml` ist rein ergänzt, keine Zeile entfiel.
- §1 verlangt Build und Tests gegen beide JDKs; übersetzt wird allein mit dem kleineren. Der Liefer-Punkt verlangt nur
  die Tests, die Sensor-Datei nennt die Grenze. Die Abweichung gehört in die Closure-Notiz.
- Die Ausschlüsse aus §1 sind eingehalten: keine CI, kein Kompatibilitätsnachweis eines Releases.

## Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | LOW | Ein Modul ohne Kotlin-Standardbibliothek im Klassenpfad der Tests ist immer rot, auch wenn alle Tests bestehen: „lief mit JDK 21.0.13.1 und Kotlin  statt … Kotlin 2.5.0“. Der Kommentar sagt, ein Modul ohne Kotlin-Plugin gehöre zur Matrix; die Sensor-Datei nennt diesen Grund für Rot nicht. Heute gibt es kein solches Modul, und `make architecture-check` weist Java-Quellen ab. Naheliegend: die Bedingung in der Sensor-Datei nennen. | `build.gradle.kts` · „Auch ein Modul ohne Kotlin-Plugin gehoert zur Matrix“ |
| V-2 | LOW | Nach einem Befund sagen die Summenzeilen mehr, als lief. Sie nennen das Soll statt der gemeldeten Version („JDK 25.0.6 …: 0 Tests“, gestartet war 25.0.5.1) und zählen alle Module („41 Tests in 4 Modulen“, gemeldet hatte eines). Skriptkopf und Sensor-Datei sagen ohne Einschränkung, die Zeile nenne die gelaufene Version. Im grünen Lauf stimmt das; im roten stehen die Lücken einzeln daneben. Naheliegend: nur Module mit Ergebnis zählen und die Aussage auf den grünen Lauf beschränken. | `tools/repo/gradle.sh` · „die Zeilen `Matrix:` nennen die Versionen, die liefen“; `harness/sensors/test.md` · „die Version, die das gestartete JDK von sich meldet“ |
| V-3 | INFO | Die JDK-Nummern stehen ein zweites Mal im Umgebungs-Inventar. LH-QA-09 verlangt dort ein Soll, und eine Abweichung endet mit Exit 2; die Matrix liest allein die Pin-Datei. Der Liefer-Punkt gilt deshalb als erfüllt. Ein Wechsel der Hauptversion braucht außerdem einen neuen Wrapper unter `tools/repo/bin/`. | `tools/harness/environment-inventory.txt` |

## Anforderungen

- **LH-RB-05:** Die Matrix ist als Nachweis vorhanden und grün. Dass ein Release sie erfüllt, zeigt erst wave-007. Dass
  die Versionen die jüngsten sind, hat der Review belegt; hier ist es nicht wiederholt.
- **LH-QA-09:** Das zweite JDK ist mit Soll deklariert und wird vor den Tests geprüft. Standardwerkzeuge fehlen im
  Inventar weiterhin; mit der Auswertung ruft `tools/repo/gradle.sh` neu auch `find`, `sort`, `tee` und `mktemp` auf.
  Die Sensor-Datei zu `make environment-check` nennt das als Grenze 2. Es bestand schon vorher.

## Hinweise zum Ausgang der Risiken

| Risiko aus §6 | Was die Belege sagen |
|---|---|
| Lauf mit dem JDK des Systems fällt nicht auf | entfallen: Der Lauf meldet die Version des gestarteten JDK, und eine Abweichung ist rot. Ein fremdes `JAVA_HOME` wirkt nicht |
| Volle Matrix in `make gates` dauert zu lange | nicht eingetreten: 4 Minuten 7 Sekunden ohne Bauergebnisse, bei einer Last um 55. Die Matrix läuft in `make gates`; die Dauer wächst mit Modulen und Tests |

## Offen vor der Closure

- V-1 und V-2 beheben oder begründet zuweisen. V-2 passt zu `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`.
- Commit mit LH-RB-05 und LH-QA-09, danach `make gates` auf `main`.
- DoD-Häkchen, Closure-Notiz mit Lerneintrag, Beobachtungs-Register, Ausgang beider Risiken.

## Grenzen

- Die Proben liefen in Kopien mit verlinkten Werkzeugen und der Gradle-Ablage des Repos. Gradle lief dreimal: einmal
  unverändert, zweimal mit mehreren eingebauten Fehlern zugleich.
- `make gates`, `make build-fetch` und `make build-checksums` liefen nicht. Der Abruf in einem frischen Klon ist damit
  hier nicht belegt.
- Die Prüfsummen sind nicht gegen die Hersteller verglichen; das hat der Review getan.
