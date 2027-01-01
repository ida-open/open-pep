# Review-Report: slice-006-modulverzeichnis — 2027-01-01

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen, Hard Rules und Konventionen.

**Gegenstand:** uncommitteter Arbeitsstand über `fc158f8`: 46 Umbenennungen im Index, fünf geänderte Dateien im
Arbeitsbaum. Stand nach `tools/harness/working-tree-hash.sh`: `5b5a2a103db1…07984fdbaf`, berechnet vor dem Anlegen
dieses Reports.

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

**Eingangs-Kontext:** Plan von `slice-006`, [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md),
[LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur), `spec/architecture.md` §2, `AGENTS.md` §3, die
Reviews zu `slice-004` und `slice-005`, die Beobachtung `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`.

**Einschränkungen des Laufs:** Alle Proben liefen in Kopien mit verlinkten Werkzeugen, ohne Gradle und ohne
`make gates`; beides und die DoD prüft der Verifier. Die Lücken von a-check 0.29.1 bei Kommentaren im Import sind
bekannt und kein Gegenstand.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Ein fehlender Ort unter `build_edges` fällt nicht auf: Sechs der sieben Einträge lassen sich einzeln entfernen, ohne dass das Gate oder einer der 205 Fälle rot wird; nur `open-pep-core` ist belegt. Ohne Eintrag ordnet a-check nach dem Verzeichnisnamen zu. Gibt es den Namen zweimal, etwa durch einen Adapter `adapters/driven/open-pep-api`, bleibt eine verbotene Kante auf `open-pep-api` grün und steht nur als Hinweis auf stderr. Vor dem Umzug war derselbe Fall ohne Eintrag rot, weil Projektname und Verzeichnis übereinstimmten. Im vorliegenden Stand sind alle Einträge vorhanden und richtig; betroffen ist ein später vergessener Eintrag. | `AGENTS.md` §3.7 (Klasse Zusage), [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur) | `.a-check.yml` · „seinen Ort unter build_edges“ und „jede Regel hat ihr Negativbeispiel“; `tools/repo/architecture-fixtures.sh` · „Kante trotz zweitem Verzeichnis gleichen Namens“ | ja — `make architecture-fixtures` ohne den Eintrag `":open-pep-api"` | Negativbeispiel fehlt für einen Teil der Regel |

## Belegte Gegenproben

| Probe in der Kopie | Ergebnis |
|---|---|
| Alle Fälle mit dem Stand `fc158f8` und dem neuen Stand, Ausgaben je Fall ohne das Präfix `modules/` verglichen | 196 und 205 Fälle, je 0 Fehler; die 196 gemeinsamen melden dieselben Befunde mit denselben Meldungen und Hinweisen, keiner entfiel |
| Code oder Build-Datei am alten Ort `open-pep-core/`, `open-pep-neu/` | rot: `layer-unassigned`, `module-place`; auch `src/test` und `build/`, die dort vorher ausgenommen waren |
| `modules/neu` | rot: `layer-unassigned`, `module-place`, `root-missing`; auch `src/test` und `build/` |
| `modules/` selbst mit Build-Datei, Quelltext, Test und `build/` | jede Datei rot |
| `modules/open-pep-neu` nur mit Build-Datei und Test | rot über `layer-unassigned` und `bom-missing`; der Test bleibt ausgenommen, wie vorher |
| Untermodul `modules/open-pep-core/netz` | rot mit `module-place`; Quelltext, Test und Build-Ausgabe werden nach der Schicht des Kerns beurteilt, Befunde wie vorher |
| `modules/adapters/driving/blf`, `modules/modules/open-pep-core` | rot mit `layer-unassigned` |
| Paket `adapters` im Kern mit `HttpClient` (Teilstring unter `tech`) | rot, wie vorher |
| Ausnahmen für `build` und `src/test` auf `modules/**/` erweitert, oder alter Ort zusätzlich ausgenommen | Beispielfälle rot |
| Ausnahme für `build` entfernt; prune, `module-place` oder `root-missing` auf den alten Ort gestellt; `module-place` auf `modules/*` erweitert | Beispielfälle rot |
| `tech`: Testkit entfernt oder auf `modules/` erweitert | Beispielfälle rot |
| `build_edges` auf die alten Orte gestellt | 23 Beispielfälle rot; der Bestand allein bleibt grün |
| Ausnahme für `build` auf `modules/*/` erweitert | Beispielfälle grün; Kotlin dort bleibt über `unjudged` rot |
| Ort unter `shapes` falsch; `bom-missing` auf den alten Ort gestellt; eine Wurzel unter `resolution` entfernt | Exit 2; Exit 1; Beispielfälle rot |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Index, `modules/` | geprüft, ohne Befund; 46 Einträge, alle R100, der Move ist rein (`AGENTS.md` §3.3) |
| `.a-check.yml` | geprüft, außer F-1 ohne Befund; Kanten, `allowed_imports`, `forbidden_constructs` und die erlaubten Formen sind unverändert, keine Lockerung |
| `tools/repo/architecture.sh` | geprüft, ohne Befund; der Skriptkopf trifft zu |
| `tools/repo/architecture-fixtures.sh` | geprüft, außer F-1 ohne Befund; kein Fall entfiel, neun kamen hinzu |
| `settings.gradle.kts` | gelesen, ohne Befund; Projektnamen und damit Koordinaten bleiben, der Wächter vergleicht weiter Verzeichnisse und erfasst auch den alten Ort und `modules/` selbst; ein Gradle-Lauf steht aus |
| `harness/sensors/architecture-check.md`, `harness/sensors/test.md` | geprüft, ohne Befund; dass `build_edges` und `settings.gradle.kts` nicht abgeglichen werden, steht als Grenze 8 |
| `README.md`, `README.de.md`, `AGENTS.md`, `harness/README.md`, `harness/conventions.md` | geprüft, ohne Befund; keine Datei nennt einen alten Ort |
| `spec/` | geprüft, ohne Befund; unverändert, nennt Module nur beim Namen |
| `.gitignore`, `.d-check.yml`, `repo.mk`, `tools/harness/` | geprüft, ohne Befund; kein Bezug auf einen alten Ort |
| Kommentare nach `AGENTS.md` §3.7, Suppression, Geheimnisse, interne Adressen | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Negativbeispiel fehlt für einen Teil der Regel

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** F-1 geht an den Implementer zur Annahme oder Begründung, die Klasse in die Closure von `slice-006`. Der
Report ersetzt keine Verifikation; offen sind dort der Gradle-Lauf und `make gates`.
