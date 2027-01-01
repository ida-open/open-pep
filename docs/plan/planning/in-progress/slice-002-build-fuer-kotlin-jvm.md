# Slice slice-002: Build für Kotlin/JVM als Gate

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
[`LH-QA-09`](../../../../spec/lastenheft.md#lh-qa-09--umgebungs-zusage),
[ADR-0001](../../adr/0001-framework-in-hexagonaler-architektur.md).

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

**Ziel:** Ein frischer Klon baut und testet ein erstes Kotlin-Modul mit festgelegten Versionen, und `make gates` führt
das aus.

**Ausdrücklich NICHT in diesem Slice:**

- Weitere JDK- und Kotlin-Versionen — übernimmt `slice-003`.
- Übrige Module und Architekturregeln — übernimmt `slice-004`.
- Abdeckungsschwelle und Lint — ohne nennenswerten Code gäbe es nichts zu messen; ein eigener Vorgang in wave-002.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — alles unter *Abnahme und Closure* zählt
nicht mit.

### Liefer-Punkte

- [ ] Build und Tests laufen als Teil von `make gates`; ein absichtlich fehlschlagender Test macht das Gate rot, der
      Beleg steht in §7.
- [ ] LH-QA-09: JDK und Build-Werkzeug stehen mit Soll im Umgebungs-Inventar; eine abweichende Version macht
      `make environment-check` rot.
- [ ] Versionen und Prüfsummen von Build-Werkzeug und Abhängigkeiten sind im Repo festgelegt und werden beim Bauen
      geprüft.

### Abnahme und Closure

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist; neue Gates stehen in `harness/README.md` §Sensors.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung angefallen“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Build-Dateien im Wurzelverzeichnis | neu | Gradle mit Wrapper, Versionskatalog und Prüfsummen, angelehnt an Open IAM (LH-RB-05) |
| Pin-Datei der Werkzeuge und Abruf-Skript | neu | JDK mit Version, Adresse und Prüfsumme; Ablage außerhalb des Systempfads, Muster aus Open IAM (LH-QA-09) |
| Modul `open-pep-domain` | neu | erstes Modul mit einem Test, damit das Gate etwas prüft |
| `repo.mk` | update | Target für Build und Test an der Gate-Kette |
| `tools/harness/environment-inventory.txt` | update | JDK und Build-Werkzeug (LH-QA-09) |
| `harness/README.md`, `harness/sensors/` | update | Zeile und Grenze des neuen Gates |
| `harness/conventions.md`, `harness/conventions/` | update | Auflösungs-Trigger von MR-001 tritt mit JDK und Gradle im Inventar ein; MR-002 löst sie ab |
| `README.md`, `README.de.md`, `AGENTS.md` §3.1 | update | Abruf-Schritt, Stand und Plattform |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0001](../../adr/0001-framework-in-hexagonaler-architektur.md) ist angenommen
und der Slice liegt in `next/`.

**Rückführungen:**

- `in-progress` → `next`: Prüfsummen oder Inventar brauchen eigene Arbeit über diesen Slice hinaus.
- `in-progress` → `open`: Das gepinnte JDK lässt sich nicht beziehen.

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

- `ai-harness-init` schreibt den Basissatz des Inventars neu und könnte eigene Zeilen verlieren — **Ausgang:** offen
  bis zur Closure.
- Der erste Build braucht Netz, die übrigen Gates laufen netzlos; die Grenze gehört in die Sensor-Datei — **Ausgang:**
  offen bis zur Closure.
- `make gates` wird spürbar langsamer — **Ausgang:** offen bis zur Closure.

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

Wird bei der Closure geschrieben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Es gilt der Default `*` für das gesamte Repo; noch trägt kein Modul eine
eigene Konvention und Inventur-Linie.

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer, das Register ist leer.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
