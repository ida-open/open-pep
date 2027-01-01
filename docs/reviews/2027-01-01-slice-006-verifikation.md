# Verifikationsbericht: slice-006-modulverzeichnis — 2027-01-01

**Art:** Verifikation gegen DoD, Plan, [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur) und
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md); kein Review.

**Rolle:** Verifier, Claude (claude-opus-5-6), eigener Kontext. **Datum:** 2027-01-01.

**Regelwerk:** `v7.2.0` · `regelwerk/modul-11-verification.md`.

**Gegenstand:** uncommitteter Arbeitsstand über `fc158f8`, Stand nach `tools/harness/working-tree-hash.sh`:
`5b5a2a103db1…7984fdbaf`. Der Move ist gestaged, die Regeln in fünf Dateien sind es nicht. Index und diese fünf
Dateien blieben bis zum Ende der Proben gleich; neu kam nur der Review-Report hinzu, den der Verifier nicht las.

## Gesamturteil

**Bestätigt.** Beide Liefer-Punkte sind im Arbeitsstand erfüllt, `make gates` ist grün. Der Teil „in einem reinen
Move-Commit“ ist vorbereitet und gilt, sobald der Index ohne Zusatz committet ist. Zwei Befunde bleiben, ein LOW und ein
INFO; keiner blockiert den Commit. Die Closure-Punkte sind offen und hier nicht bestätigt.

## DoD-Punkte

| DoD-Punkt | Ergebnis | Eigener Beleg |
|---|---|---|
| Sieben Module unter `modules/`, reiner Move, Projektnamen und Koordinaten unverändert | **erfüllt**, Commit steht aus | siehe „Move und Koordinaten“ |
| LH-RB-06: jede Regel an den neuen Orten, mindestens so viele Fälle, alter Ort rot | **erfüllt**, Lücke siehe V-1 | 205 Fälle, 0 Fehler, gegen 196 in HEAD; siehe „Regeln an den neuen Orten“ |
| `make gates` grün | **erfüllt** im Arbeitsstand | eigener Lauf, Exit 0; der Gate-Nachweis nennt den Hash oben. Auf `main` nach dem Commit zu wiederholen |

## Move und Koordinaten

| Probe | Ergebnis |
|---|---|
| `git diff --cached -M100% --name-status` | 46 Einträge, alle `R100`, jeder auf denselben Pfad unter `modules/`; sonst nichts im Index, keine geänderten Dateirechte |
| Inhalt von HEAD gegen Index und Arbeitsbaum, je Modul mit `diff -r` | sieben von sieben gleich |
| `git log --follow` nach dem Commit | nicht ausgeführt; folgt aus `R100`, weil die Erkennung unveränderte Dateien zuordnet |
| Gradle, ausgewertetes Modell von HEAD und Arbeitsstand | Pfad, Gruppe, Name und Version aller acht Projekte, Abhängigkeiten, Einträge der BOM und Namen der Archive gleich; verschieden ist allein das Verzeichnis |
| Übersetzte Klassen der vier Module mit Quelltext, beide Stände neu übersetzt | Namen und Inhalt gleich |

Die Koordinaten lauten in beiden Ständen `io.github.pt9912.openpep:open-pep-<name>:0.1.0-SNAPSHOT`.

## Regeln an den neuen Orten

Verglichen sind Name und Erwartung jedes Falls: Alle 196 Fälle aus HEAD gibt es weiter, mit derselben Erwartung am neuen
Ort. Neu sind neun: sechs zu falschen Orten, je einer zum doppelten Verzeichnisnamen, zur Build-Ausgabe eines Moduls und
zum Import von JUnit im Testkit.

| Probe zum alten Ort | Architektur-Gate | Build |
|---|---|---|
| echtes Modul zurück ins Wurzelverzeichnis verschoben | rot bei allen sieben, Exit 2: eine Regel trifft keine Datei | rot, geprüft mit `open-pep-core`: „bindet Module nicht ein“ |
| Modul zusätzlich am alten Ort | rot bei allen sieben, `layer-unassigned` | rot, geprüft mit `open-pep-core`, dieselbe Meldung |
| am alten Ort nur ein Verzeichnis `build` mit Kotlin-Datei | rot, `layer-unassigned` und `unjudged` | nicht geprüft |

31 einzelne Rückstellungen von Pfaden in `.a-check.yml` und `tools/repo/architecture.sh`, je mit allen 205 Fällen:

| Rückstellung auf den alten Pfad oder Streichung | Ergebnis der Beispielfälle |
|---|---|
| Schicht, je Modul | 7 von 7 rot |
| Quellwurzel unter `resolution`, je Modul mit Quelltext oder Platz dafür | 6 von 6 rot |
| `shapes` des Kerns, Ausnahme für Tests, Ausnahme für Build-Ausgaben | 3 von 3 rot |
| `architecture.sh`: Ausnahme für Build-Ausgaben, `module-place` in zwei Formen, `root-missing`, `bom-missing` | 5 von 5 rot |
| Ort unter `build_edges`: alle gestrichen, `open-pep-core` gestrichen oder auf dem alten Pfad | 3 von 3 rot |
| Ort unter `build_edges`: eines der sechs übrigen Module gestrichen | **6 von 6 grün**, siehe V-1 |
| Ausnahme des Testkits unter `tech` | grün, ohne Wirkung: a-check vergleicht einen Teil des Pfads, der alte Wert trifft den neuen Ort auch |

## Abnahme

`make gates` lief einmal im Repo: Umgebung, Baseline, Doku-Gate, Architektur-Gate, 205 Beispielfälle und Tests grün. Es
liefen 85 Tests, keiner übersprungen. HEAD und Arbeitsstand, in Kopien neu übersetzt, führen dieselben 85 Tests aus,
verglichen nach Klasse und Name; dieselbe Liste ergab der Lauf im Repo.

## Plan gegen Umsetzung

- Aus §3 fehlt nichts. Geändert sind genau die fünf genannten Dateien und die verschobenen Module.
- Nicht in §3 einzeln genannt ist `build_edges` in `.a-check.yml`. Es gehört zum zweiten Risiko aus §6.
- Ausschlüsse aus §1 eingehalten: Namen, Koordinaten, Abhängigkeiten und Code sind gleich; `adapters/` und
  `compositions/` behalten ihre Regeln.
- Gelockert ist nichts: Erlaubte Kanten, Importe und Formen sind dieselben. `root-missing` sieht unter `modules/` jedes
  Verzeichnis, nicht nur `open-pep-*`.
- Doku: `harness/sensors/architecture-check.md` nennt die neuen Orte. Eine weitere geltende Stelle mit altem Pfad gibt
  es nicht; `spec/architecture.md` nennt die Module nur beim Namen.

## Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | LOW | Für sechs der sieben Orte unter `build_edges` gibt es keinen Beispielfall. Fehlt ein Ort und trägt ein zweites Verzeichnis denselben Namen, beurteilt a-check die Kante nur als Hinweis, und das Gate ist grün. Probe: Ort von `open-pep-api` gestrichen, dazu `adapters/driven/open-pep-api`; ein Driven Adapter hängt dann unbemerkt von `open-pep-api` ab. Mit dem Ort ist derselbe Baum rot. Heute stehen alle sieben Orte da und stimmen. Naheliegend: den Fall je Modul wiederholen. | `tools/repo/architecture-fixtures.sh` · „Kante trotz zweitem Verzeichnis gleichen Namens“ |
| V-2 | INFO | Der Stand nach dem Move-Commit allein ist rot: Das Architektur-Gate endet mit Exit 2, Gradle bricht in `settings.gradle.kts` ab. Das folgt aus der Trennung nach `AGENTS.md` §3.3 und schadet beim gemeinsamen Push nicht; eine Suche mit `git bisect` muss diesen Commit überspringen. | Index über `fc158f8` |

## Hinweise zum Ausgang der Risiken

| Risiko aus §6 | Was die Belege sagen |
|---|---|
| Vergessener Pfad nimmt ein Modul still aus | nicht eingetreten: Jeder zurückgestellte Pfad mit Wirkung macht die Beispielfälle rot, ausgenommen die Orte aus V-1 |
| a-check beurteilt Kanten im Build nicht mehr | nicht eingetreten: Die Orte stehen unter `build_edges`, alle Kantenfälle sind rot wie vorher. Ohne diese Angabe findet a-check das Verzeichnis nur, solange sein Name einmalig ist; der Rest steht in V-1 |

## Offen vor der Closure

- V-1 beheben oder begründet zuweisen.
- Zwei Commits in der geplanten Reihenfolge, der erste allein mit dem heutigen Index; danach `make gates` auf `main`.
- DoD-Häkchen, Closure-Notiz mit Lerneintrag, Ausgang beider Risiken. V-1 passt zu
  `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`.

## Grenzen

- Die Proben liefen in Kopien mit verlinkten Werkzeugen und der Gradle-Ablage des Repos, auf stark belasteter Maschine.
- Ein Modul am alten Ort ist im Build nur mit `open-pep-core` geprüft; die Prüfung in `settings.gradle.kts`
  unterscheidet nicht nach Namen.
- Ob `settings.gradle.kts` und `build_edges` dieselben Orte nennen, prüft kein Gate; hier sind beide verglichen und
  gleich. Der Sensor nennt das als Grenze 8.
