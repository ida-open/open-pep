# Slice slice-001: Fernzugriff auf den BLF klären

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--blf-integration),
[`LH-FA-16`](../../../../spec/lastenheft.md#lh-fa-16--deployment-und-komposition),
[`LH-RB-02`](../../../../spec/lastenheft.md#lh-rb-02--blf-verträge).

**Berührte Spec-Stellen:** `SPEC-013` · `ARC-010` · `ARC-014` · `ARC-015`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Es ist entschieden und im Vertrag mit dem BLF festgehalten, wie ein Open PEP, das nicht im Prozess des BLF
läuft, dessen Schnittstellen erreicht und dessen Mitteilungen empfängt.

**Ausgangslage:** Open IAM beschreibt `AccessDecisionPort`, `EnforcementPort` und `EnforcementPointNotifier` als
Schnittstellen im Prozess (`SPEC-646` dort). Ein Netzprotokoll dafür wurde am 2027-01-01 in dessen Spezifikation nicht
gefunden. Sidecar und eigenständiger HTTP-Proxy laufen getrennt vom BLF. Die Umsetzung von `blf-decision` und den
zugehörigen Verträgen in `blf-api` steht in Open IAM noch aus.

**Vorschlag:** Den Fernzugriff liefert Open IAM, weil er zu dessen veröffentlichtem Vertrag gehört.

**Ausdrücklich NICHT in diesem Slice:**

- Bau des BLF-Adapters — er setzt das Ergebnis dieses Slice und einen verfügbaren Vertrag in `blf-api` voraus.
- Tokenprofil und Profil mit externer Entscheidung — sie brauchen nichts vom BLF.

## 2. Definition of Done

### Liefer-Punkte

- [ ] Zuständigkeit für den Fernzugriff ist mit Open IAM entschieden und dokumentiert.
- [ ] `SPEC-013` nennt Protokoll, Version und Vertrag für beide Richtungen, oder das BLF-Profil ist ausdrücklich auf
      Kompositionen im Prozess des BLF begrenzt.

### Abnahme und Closure

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung angefallen“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` §6 | update | Vertrag und Version des Fernzugriffs (LH-RB-02) |
| `spec/architecture.md` §3, §6 | update, falls nötig | Berührungspunkte zum BLF (LH-FA-06) |

## 4. Trigger

**Start** (`next` → `in-progress`): Open IAM beginnt mit der Umsetzung der Entscheidungsverträge in `blf-api`, oder das
BLF-Profil wird für Open PEP priorisiert.

**Rückführungen:**

- `in-progress` → `next`: Entscheidung und Protokollfestlegung erweisen sich als zwei getrennte Vorgänge.
- `in-progress` → `open`: Open IAM hat über die Zuständigkeit noch nicht entschieden.

## 5. Closure-Trigger

Beide Liefer-Punkte erfüllt, Änderung auf dem Hauptzweig, Closure-Notiz mit Lerneintrag geschrieben.

## 6. Risiken und offene Punkte

- Open IAM liefert keinen Fernzugriff; dann ist das BLF-Profil im Sidecar und im Proxy nicht abnehmbar. Die Abnahme in
  der eingebetteten Integration genügt nach dem Lastenheft. — **Ausgang:** offen bis zur Closure.
- Der Fernzugriff verlängert die Entscheidung; die Fristen aus
  [`LH-QA-03`](../../../../spec/lastenheft.md#lh-qa-03--resilienz-und-entzug) gelten unverändert. — **Ausgang:** offen
  bis zur Closure.

## 7. Closure-Notiz

Wird bei der Closure geschrieben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Berührt ist allein die Spezifikation; eine eigene Sub-Area ist nicht
deklariert, es gilt der Default für das gesamte Repo.

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer, das Register ist leer.

**Modus-Begründungsblock:** Greenfield, es gibt keinen Bestandscode.
