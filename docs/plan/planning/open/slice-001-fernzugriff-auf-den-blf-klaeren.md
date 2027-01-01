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

Open IAM hat am 2027-01-01 mitgeteilt, dass die Verbindung auch dort nicht festgelegt ist und dass beide Repos sie
gemeinsam klären sollen, bevor Open PEP seinen BLF-Adapter baut. Dort ist `slice-828` geplant: die drei Ports und ihre
Typen in `blf-api` sowie `PEP-CT-01` bis `PEP-CT-07` in `blf-testing`. Den Transport zu einem Enforcement Point in einem
anderen Prozess schließt dieser Plan ausdrücklich aus. Er nutzt daher nur einem Open PEP in derselben Anwendung oder
einem, das die Verbindung selbst mitbringt.

**Stand der Klärung:** Open IAM hat am 2027-01-01 in Aussicht gestellt, Protokoll, Gegenstelle und Client als eigene,
optionale Module zu liefern (dort `slice-830`). Das steht unter dem Vorbehalt, dass dessen Lastenheft ergänzt und
freigegeben wird. Der Client setzt dieselben Ports aus `blf-api` um; der BLF-Adapter von Open PEP bleibt dadurch gleich,
ob der BLF im selben Prozess läuft oder entfernt ist. Die 2 s je Entscheidung und Eröffnung sind Bedarf von Open PEP,
keine Zusage. Open PEP liest den Entwurf vor der Annahme gegen.

**Was Open PEP von der Verbindung braucht:**

| Thema | Bedarf |
|---|---|
| Aufrufe zum BLF | `decide`, `fulfil`, `open`, `status`, `report`; Entscheidung und Eröffnung je höchstens 2 s |
| Aufrufe vom BLF | `notify` und `requestInventory`, auch wenn der BLF Open PEP nicht direkt erreichen kann |
| Replikate | eine Mitteilung erreicht das Replikat, das den Zugriff führt; die Beendigung beginnt höchstens 1 s nach Eingang |
| Identität | beide Seiten weisen sich über durchgehendes TLS gegenseitig aus; Registrierung und Mandant sind daran gebunden; weitergereichte Zertifikats-Header gelten nicht (LH-FA-06) |
| Mandanten | je Mandant ein eigener Client mit eigener Identität, Registrierung und Verbindung; mehrere laufen in einem Replikat nebeneinander, ohne Zustand zu teilen (LH-FA-06) |
| Unklarer Ausgang | nach Abbruch von `open` oder `report` ist der Stand über `status` klärbar, ohne doppelte Wirkung |
| Registrierung | alle Replikate teilen sich eine; `accessId` ist über Replikate und Neustarts eindeutig |
| Ausfall eines Replikats | ein anderes Replikat derselben Registrierung darf Mitteilungen zu dessen Zugriffen annehmen und darüber berichten; ohne Nachweis der Wirkung meldet es `EFFECT_UNKNOWN`, nie eine verifizierte Beendigung; seine Annahme beendet die Nachlieferung |
| Nachweis nach Ausfall | verifiziert ist die Beendigung der Nutzung, wenn das führende Replikat dauerhaft festgehalten ist, eine vertrauenswürdige Quelle das Ende genau dieser Instanz bestätigt und keine Zwischenstation die Verbindung zum Ziel weiterführt; Nichterreichbarkeit genügt nicht |
| Ausgelöste Zieloperationen | sie werden getrennt als verbleibende Exposition gemeldet, im Normalbetrieb wie nach einem Ausfall |
| Neustart eines Replikats | es gilt als neues Replikat und führt keine früheren Zugriffe fort |
| Zustellung | eine Mitteilung gilt erst als zugestellt, wenn das zuständige Replikat sie angenommen hat, nicht schon bei Annahme durch die Verbindung |
| Bestandsabfrage | sie erreicht alle Replikate; fehlt eine Antwort, ist der Bestand unvollständig und nicht leer |
| Reihenfolge | Wiederholung und Ordnung bleiben über `noticeId` und `sequence` erkennbar |
| Version | inkompatible Fassungen werden beim Verbinden erkannt und sperren das BLF-Profil |
| Nachweis | `PEP-CT-01` bis `PEP-CT-07` laufen auch über die entfernte Verbindung |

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

**Start** (`next` → `in-progress`): Der Entwurf aus `slice-830` von Open IAM liegt zum Gegenlesen vor. Abgeschlossen ist
die Klärung vor Beginn von wave-009-blf-fernzugriff.

**Rückführungen:**

- `in-progress` → `next`: Entscheidung und Protokollfestlegung erweisen sich als zwei getrennte Vorgänge.
- `in-progress` → `open`: Das Lastenheft von Open IAM wird nicht um den Fernzugriff ergänzt.

## 5. Closure-Trigger

Beide Liefer-Punkte erfüllt, Änderung auf dem Hauptzweig, Closure-Notiz mit Lerneintrag geschrieben.

## 6. Risiken und offene Punkte

- Open IAM liefert keinen Fernzugriff; dann ist das BLF-Profil im Sidecar und im Proxy nicht abnehmbar. Die Abnahme in
  der eingebetteten Integration genügt nach dem Lastenheft. — **Ausgang:** offen bis zur Closure.
- Der Fernzugriff verlängert die Entscheidung; die Fristen aus
  [`LH-QA-03`](../../../../spec/lastenheft.md#lh-qa-03--resilienz-und-entzug) gelten unverändert. — **Ausgang:** offen
  bis zur Closure.

- Solange eine Maßnahme nicht verifiziert ist, verweigert der BLF jede neue Erlaubnis für dasselbe Paar aus Subjekt und
  Ressource (`DECISION_MEASURE_PENDING`). Ohne maschinellen Nachweis bliebe die Sperre dauerhaft. Den Vorschlag
  von Open PEP, einen belegten Nachweis durch zwei berechtigte Personen zuzulassen, prüft Open IAM gegen sein
  Lastenheft; zugesagt ist er nicht. — **Ausgang:** offen bis zur Closure.
- Open IAM meldet ausgelöste Zieloperationen getrennt: `TERMINATION_VERIFIED` verlangt dort künftig `evidenceRef` und
  `residualExposure` mit `NONE` oder `POSSIBLE`; beide Werte beenden `DECISION_MEASURE_PENDING`, außer bei einer
  angeordneten dauerhaften Zieländerung (`DURABLE`). Ein früher Nachweis soll dort auch aus `INVALIDATED` und `EXPIRED`
  direkt nach `TERMINATED_VERIFIED` führen; nach dem heutigen Stand zählt er erst nach der Anforderung. Der
  in `SPEC-013` genannte Stand enthält das noch nicht, und die
  Namen können sich bis zum Abschluss von `slice-828` ändern. Danach sind `SPEC-013`, LH-FA-12.a und LH-FA-15.a gegen
  den veröffentlichten Text zu prüfen. — **Ausgang:** offen bis zur Closure.

## 7. Closure-Notiz

Wird bei der Closure geschrieben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Berührt ist allein die Spezifikation; eine eigene Sub-Area ist nicht
deklariert, es gilt der Default für das gesamte Repo.

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer, das Register ist leer.

**Modus-Begründungsblock:** Greenfield, es gibt keinen Bestandscode.
