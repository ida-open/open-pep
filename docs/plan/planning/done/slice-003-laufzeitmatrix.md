# Slice slice-003: Laufzeitmatrix für JDK und Kotlin

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-001-baugrund](../wave-001-baugrund.md).

**Bezug:** [`LH-RB-05`](../../../../spec/lastenheft.md#lh-rb-05--plattform),
[`LH-QA-09`](../../../../spec/lastenheft.md#lh-qa-09--umgebungs-zusage).

**Berührte Spec-Stellen:** `SPEC-014`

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

**Ziel:** Build und Tests laufen gegen die zwei jüngsten JDK-LTS-Versionen sowie die aktuelle und die vorherige
Kotlin-Minor-Version.

**Ausdrücklich NICHT in diesem Slice:**

- Kompatibilitätsnachweis eines Releases — gehört zur Abnahme in wave-007; hier entsteht nur die Matrix.
- CI-Einrichtung — ein anderer Vorgang; die Matrix muss lokal laufen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — alles unter *Abnahme und Closure* zählt
nicht mit.

### Liefer-Punkte

- [x] LH-RB-05: Die Tests laufen gegen jede JDK- und Kotlin-Version der Matrix; das Ergebnis weist jede Kombination
      einzeln aus.
- [x] Die Versionen der Matrix stehen an genau einer Stelle, und ein fehlendes JDK macht die Prüfung rot statt sie
      auszulassen.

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
| Versionskatalog und Build-Logik | update | Matrix an einer Stelle (LH-RB-05) |
| `tools/harness/environment-inventory.txt` | update | zweites JDK (LH-QA-09) |
| Pin-Datei der Werkzeuge | update | zweites JDK mit Version, Adresse und Prüfsumme (LH-QA-09) |
| `repo.mk`, `harness/README.md` | update | Target der Matrix und seine Bindung |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-002` liegt in `done/`, und dessen Abruf legt gepinnte JDKs ab.

**Rückführungen:**

- `in-progress` → `next`: Die Kotlin-Matrix erweist sich als eigener Vorgang.
- `in-progress` → `open`: Ein JDK der Matrix lässt sich nicht beziehen.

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

- Die JDKs liegen außerhalb des Systempfads; ein Lauf mit dem JDK des Systems statt dem gepinnten fiele nicht auf,
  wenn das Ergebnis die tatsächliche Version nicht nennt — **Ausgang:** entfallen; jeder Test-Task vergleicht die
  Version, die das gestartete JDK meldet, mit dem Pin und ist bei Abweichung rot.
- Die volle Matrix in `make gates` dauert zu lange; dann läuft sie als eigenes Target vor dem Release, und
  `make gates` prüft nur die kleinste JDK-Version — **Ausgang:** entfallen; `make gates` dauert mit der vollen Matrix
  rund zwei Minuten, sie bleibt darin.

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

- **Was hat funktioniert:** Ein eingebauter Fehler je Annahme (fehlendes oder falsches JDK, übergangene Kotlin-Angabe,
  Test nur auf einem JDK rot) prüfte die Matrix selbst. Abruf und Lauf gelingen auch ohne vorhandene Ablage.
- **Was ging anders als geplant:** Die erste Auswertung suchte Fehler und blieb grün, als eine Kotlin-Version zweimal
  und die andere gar nicht lief. Und §1 spricht von „Build und Tests“ gegen beide JDKs: Übersetzt wird allein mit dem
  kleineren, getestet auf beiden, weil ein ausgeliefertes Artefakt ebenfalls nur einmal gebaut wird. Den Wortlaut der
  Ausgabe und der Sensor-Datei nach der Verifikation (V-1, V-2) hat kein Prüfer gelesen.
- **Architektur-Beobachtung:** keine; der Modulschnitt ist unverändert.
- **Steering-Loop-Eintrag:** Sensor geschärft: `make test` zählt erwartete Ergebnisse statt Fehler; grün ist allein die
  vollständige Zahl.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-003.md` in
  `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft` ergänzt.
- **Folge-Slices:** keine; den Nachweis der unterstützten Laufzeiten nennt die Roadmap bei wave-007.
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
betrifft diesen Slice: Das Ergebnis nennt die Versionen, mit denen die Tests wirklich liefen, nicht die verlangten.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
