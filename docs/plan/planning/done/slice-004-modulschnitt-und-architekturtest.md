# Slice slice-004: Modulschnitt und Architekturtest als Gate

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
[`LH-QA-05`](../../../../spec/lastenheft.md#lh-qa-05--austauschbarkeit),
[ADR-0001](../../adr/0001-framework-in-hexagonaler-architektur.md).

**Berührte Spec-Stellen:** `ARC-001` bis `ARC-008` · `ARC-021` · `architecture.md §2`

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

**Ziel:** Die Module aus der Architektur bestehen, und ein Gate weist jede unzulässige Abhängigkeit zwischen ihnen ab.

**Ausdrücklich NICHT in diesem Slice:**

- Inhalt der Ports und des Kernmodells — übernimmt `slice-005`.
- Adapter und Kompositionen — entstehen ab wave-003; die Regeln für sie gelten schon jetzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — alles unter *Abnahme und Closure* zählt
nicht mit.

### Liefer-Punkte

- [x] Die Module `open-pep-domain`, `open-pep-api`, `open-pep-adapter-api`, `open-pep-core`, `open-pep-testkit`,
      `open-pep-context-verifier` und `open-pep-bom` bauen.
- [x] LH-RB-06: Ein Architekturtest in `make gates` prüft die Schichttabelle und Zyklenfreiheit; je Regel macht ein
      Negativbeispiel ihn rot.
- [x] Der Test weist Transportprotokolle, Produkte und jede Abhängigkeit vom BLF in Kern, Ports und Anwendungsschicht
      ab, `blf-policy` und `blf-decision` in jedem Modul.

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
| Module nach `architecture.md` §2 | neu | Modulschnitt nach Nutzern (LH-RB-06) |
| Architekturtest mit Negativbeispielen | neu | Folgepflicht aus der angenommenen Architekturentscheidung |
| `repo.mk`, `harness/README.md`, `harness/sensors/` | update | Gate, Vertrag und Grenze |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-002` liegt in `done/`.

**Rückführungen:**

- `in-progress` → `next`: Die Negativbeispiele brauchen eine eigene Testumgebung.
- `in-progress` → `open`: Kein Werkzeug deckt die Regeln ab.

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

- Die Wahl des Werkzeugs für den Architekturtest ist offen; Kandidaten sind `a-check`, das Open IAM einsetzt, und
  Konsist. Das gewählte Werkzeug braucht einen Pin im Inventar oder Versionskatalog — **Ausgang:**
  entfallen; gewählt ist `a-check` 0.29.1, ohne Docker, mit Pin und Zeile im Inventar.
- Leere Module täuschen einen Schutz vor, den erst Negativbeispiele belegen — **Ausgang:** entfallen;
  `make architecture-fixtures` belegt jede Regel in jedem Gate-Lauf, auch für noch leere Module und künftige Adapter.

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

- **Was hat funktioniert:** `a-check` prüft Kanten im Build und Importe mit einer Regeldatei. Das Abschwächen jeder
  Regel zeigte zehn fehlende Negativbeispiele, bevor das Review begann.
- **Was ging anders als geplant:** Die Regeln von `a-check` allein reichten nicht; `tools/repo/architecture.sh` ergänzt
  eigene, etwa zu Groovy-Build-Dateien und zur Vollständigkeit der BOM. Die Schichttabelle verbot das Testkit auch in
  Tests von Adaptern; `architecture.md` §2 erlaubt es dort jetzt.
- **Architektur-Beobachtung:** Ein Import mit Kommentar direkt hinter `import` entgeht `a-check` still, gemeldet als
  [Issue 29](https://github.com/pt9912/a-check/issues/29); bis zu einer Korrektur hält ihn die Regel `unjudged`.
- **Steering-Loop-Eintrag:** Sensor ergänzt: `make architecture-check` und `make architecture-fixtures`, Grenzen in
  `harness/sensors/architecture-check.md`. Neben jedem verbotenen Fall braucht auch der erlaubte ein Beispiel in der
  Form, in der er wirklich vorkommt.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-004.md` in
  `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft` ergänzt.
- **Folge-Slices:** keine neuen; `slice-005` füllt die Module und liegt in `open/`.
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft` ist einschlägig: Jede
Regel hat mindestens ein Negativbeispiel, und vor der Abnahme wurden die Regeln einzeln abgeschwächt, um Lücken der
Beispiele zu finden. Diese Gegenprobe ist einmalig und kein Gate.
`BEO-ALL/inventar-zeilen-gehen-beim-bootstrap-verloren` gilt auch für die Zeile von a-check.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
