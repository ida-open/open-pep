# Slice slice-006: Module des Frameworks unter `modules/`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-001-baugrund](../wave-001-baugrund.md).

**Bezug:** [`LH-RB-06`](../../../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur),
[ADR-0001](../../adr/0001-framework-in-hexagonaler-architektur.md).

**Berührte Spec-Stellen:** `ARC-001` · `ARC-002` · `ARC-003` · `ARC-004` · `ARC-008` · `ARC-021`

**Verantwortlich:** pt9912, umgesetzt von Claude (Implementer) auf `main`.

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die sieben Module `open-pep-*` liegen unter `modules/`; Code und Doku sind im Wurzelverzeichnis getrennt, und
das Architektur-Gate prüft dort dasselbe wie vorher.

**Ausdrücklich NICHT in diesem Slice:**

- Modulnamen, Koordinaten und Abhängigkeiten — sie bleiben; der Modulschnitt aus `architecture.md` §2 ändert sich nicht.
- Orte für Adapter und Kompositionen — `adapters/` und `compositions/` bleiben, sie trennen Code und Doku schon.
- Inhaltliche Änderungen am Code — ein anderer Vorgang; das Verschieben bleibt ein reiner Move.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — alles unter *Abnahme und Closure* zählt
nicht mit.

### Liefer-Punkte

- [x] Alle sieben Module liegen unter `modules/`, verschoben in einem reinen Move-Commit; Projektnamen und Koordinaten
      im Build sind unverändert.
- [x] LH-RB-06: `make architecture-fixtures` weist jede Regel an den neuen Orten nach, mit mindestens so vielen Fällen
      wie vor dem Umzug; ein Modul am alten Ort ist rot.

### Abnahme und Closure

- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist; neue Gates stehen in `harness/README.md` §Sensors.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung angefallen“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-pep-*` | move | reiner `git mv` nach `modules/` |
| `settings.gradle.kts` | update | Ort je Modul; der Projektname bleibt |
| `.a-check.yml` | update | Schichten, Ausnahmen, Formen und Wurzeln an den neuen Orten (LH-RB-06) |
| `tools/repo/architecture.sh`, `tools/repo/architecture-fixtures.sh` | update | eigene Regeln und Beispielfälle (LH-RB-06) |
| `harness/sensors/architecture-check.md` | update | Grenzen nennen die neuen Orte |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-005` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Das Gate kann Projektnamen und Verzeichnis nicht getrennt zuordnen.
- `in-progress` → `open`: Der Auftraggeber möchte auch Adapter und Kompositionen verschieben.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Liefer-Punkte erfüllt, Änderung auf dem Hauptzweig, `make gates` dort grün, Closure-Notiz mit Lerneintrag
geschrieben.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein vergessener Pfad in den Gate-Regeln nimmt ein Modul still von der Prüfung aus — **Ausgang:** entfallen;
  jede Pfadregel einzeln abgeschwächt macht `make architecture-fixtures` rot.
- `a-check` leitet das Verzeichnis eines Moduls aus dem Projektnamen ab und beurteilt Kanten im Build danach nicht
  mehr — **Ausgang:** entfallen; jedes Modul steht mit seinem Ort unter `build_edges`, und `place-missing` meldet einen
  fehlenden Eintrag.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Der reine Move hielt alle Dateien unverändert. Projektpfade, Koordinaten und Abhängigkeiten
  sind laut Gradle dieselben, und es laufen dieselben Tests.
- **Was ging anders als geplant:** Das Abschwächen der Pfadregeln zeigte drei Regeln ohne Beispiel, das Review eine
  vierte Lücke: Ein fehlender Ort unter `build_edges` blieb grün. Dafür kam die Regel `place-missing` hinzu; sie
  entstand nach dem Review, und das Review der nächsten Änderung am Architektur-Gate liest sie mit.
- **Architektur-Beobachtung:** keine; der Modulschnitt ist unverändert. Der Stand des Move-Commits baut allein nicht,
  `git bisect` überspringt ihn.
- **Steering-Loop-Eintrag:** Sensor ergänzt: `place-missing` in `tools/repo/architecture.sh` mit einem Beispiel je
  Modul; eine Zuordnung, die das Werkzeug sonst rät, ist damit Pflicht.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-006.md` in
  `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft` ergänzt.
- **Folge-Slices:** keine.
- **Risiken aus §6:** jedes mit Ausgang, siehe dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt der Default `*` für das gesamte Repo; noch trägt kein Modul eine
eigene Konvention und Inventur-Linie.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`
betrifft diesen Slice: Die Beispielfälle müssen an den neuen Orten rot werden, nicht nur grün bleiben.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
