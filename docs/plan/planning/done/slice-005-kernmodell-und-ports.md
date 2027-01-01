# Slice slice-005: Kernmodell und erste Ports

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
[`LH-FA-01`](../../../../spec/lastenheft.md#lh-fa-01--schutzumfang-und-ressourcenbindung),
[`LH-FA-05`](../../../../spec/lastenheft.md#lh-fa-05--austauschbare-entscheidungsinstanzen),
[`LH-FA-07`](../../../../spec/lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen),
[ADR-0001](../../adr/0001-framework-in-hexagonaler-architektur.md).

**Berührte Spec-Stellen:** `ARC-001` · `ARC-003` · `ARC-004` · `ARC-009` · `ARC-013` · `ARC-014` · `ARC-016` ·
`ARC-018` · `ARC-020`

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

**Ziel:** Kernmodell und die Ports eines einfachen Zugriffs stehen als öffentlicher Vertrag, und ein Durchlauf mit
Testadaptern verweigert ohne gültige Entscheidung.

**Ausdrücklich NICHT in diesem Slice:**

- Tokenprüfung, lokale Entscheidungsregeln und vollständige Pflichtfälle — Inhalt von wave-002. Bis dahin verweigert der
  öffentlich gelieferte Zugriffsport jeden Zugriff; einen Ersatz setzen allein die Tests in `open-pep-core` ein.
- Öffentliche Routen, Zeitgrenze der Entscheidung und die Fähigkeiten eines Driving Adapters (LH-FA-01, LH-QA-03,
  LH-RB-06) — sie ergänzen Modell und Port in wave-002; bis zum ersten Release gelten die Ports als nicht stabil.
- Ports für BLF, Auflagen, Verwaltung und Nachweiszugang — sie entstehen mit der Welle, die sie nutzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — alles unter *Abnahme und Closure* zählt
nicht mit.

### Liefer-Punkte

- [x] Das Kernmodell bildet Schutzbereich, Zugriff, Entscheidung und Gültigkeit ab; ungültige Zustände lassen sich
      nicht erzeugen, Tests belegen das.
- [x] LH-RB-06: Die Ports für Zugriff, Vertrauensanker, Entscheidung, Ziel, Nachweis und Zeit sind protokollneutral
      und bieten keine Möglichkeit, eine Pflichtprüfung auszulassen.
- [x] Ein Durchlauf ohne Server und Netz erreicht das Testziel nur mit gültiger Entscheidung; fehlende, abgelaufene
      und fremde Entscheidung sowie ein Fehler des Ports führen zur Verweigerung.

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
| `open-pep-domain` | update | Kernmodell (LH-FA-01, LH-FA-05) |
| `open-pep-api`, `open-pep-adapter-api` | update | Ports (LH-RB-06) |
| `open-pep-core` | update | Ablauf bis zur Weiterleitung oder Verweigerung (LH-FA-07) |
| Tests in `open-pep-core` | neu | Happy, Boundary und Negative des Durchlaufs (LH-FA-07) |
| Tests in `open-pep-domain` | neu | ungültige Zustände und Bindung der Entscheidung (LH-FA-01, LH-FA-05) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-004` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Modell und Durchlauf erweisen sich als zwei Lieferungen.
- `in-progress` → `open`: Eine Port-Frage braucht zuerst eine Architekturentscheidung.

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

- Ein früh veröffentlichter Port ist schwer zu ändern; bis zum ersten Release gelten die Ports als nicht stabil —
  **Ausgang:** weiter offen, `BEO-ALL/ports-ohne-echten-adapter`.
- Der protokollneutrale Zugriff bildet Ströme wie WebSocket und gRPC zu spät ab — **Ausgang:** weiter
  offen, `BEO-ALL/ports-ohne-echten-adapter`; im Durchlauf endet ein Strom mit seiner Freigabe.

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

- **Was hat funktioniert:** Jede Schutzregel einzeln abzuschwächen zeigte vor jeder Nachprüfung, welche Zusage kein Test
  hält. Review und Verifikation fanden unabhängig voneinander dieselben schweren Fehler.
- **Was ging anders als geplant:** Der erste Ablauf hing vom Zieladapter ab und verlängerte die Freigabe, wenn die Uhr
  zurücksprang. Jetzt beendet ein Wächter den Zugriff, und `TimePort` liefert zusätzlich eine Laufzeit. Die Prüfung der
  Gültigkeit steht unmittelbar vor dem Ziel.
- **Architektur-Beobachtung:** Unter JDK 21 halten Adapter, die in `synchronized` blockieren, die Träger virtueller
  Threads fest. Wächter und Helfer sind deshalb Plattform-Threads, bis zu drei je Zugriff; ob das LH-QA-02 einhält,
  zeigt der Lasttest in wave-007. Zwischen letzter Prüfung und Ziel bleibt die Zeit, die das System den Thread anhält.
- **Steering-Loop-Eintrag:** Instruktion geschärft durch Beispiel: Eine Liste verbotener Werte entsteht aus der Regel
  oder wird vollständig gegen sie geprüft, wie in `ModelTest` gegen die Unicode-Normalisierung des JDK.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-005.md` in
  `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft` ergänzt; die Beobachtung erreicht damit die Schwelle für den
  Lese-Schritt der Welle. Neu: `BEO-ALL/ports-ohne-echten-adapter`.
- **Folge-Slices:** `slice-006` verschiebt die Module; Zeitgrenze der Entscheidung und Fähigkeitsnachweis der Driving
  Adapter stehen in der Roadmap bei wave-002.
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
betrifft diesen Slice: Was ein Port oder Typ zusagt, belegt ein Test; was er nicht leistet, steht als Grenze im KDoc.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
