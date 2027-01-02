# Slice slice-007: Prüfung signierter Access Tokens

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-002-kern-tokenprofil](../wave-002-kern-tokenprofil.md).

**Bezug:** [`LH-FA-02`](../../../../spec/lastenheft.md#lh-fa-02--providerneutrale-authentisierung),
[`LH-FA-12`](../../../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung),
[`LH-QA-03`](../../../../spec/lastenheft.md#lh-qa-03--resilienz-und-entzug),
[`LH-RB-01`](../../../../spec/lastenheft.md#lh-rb-01--externer-identity-provider),
[ADR-0001](../../adr/0001-framework-in-hexagonaler-architektur.md),
[ADR-0002](../../adr/0002-tokenpruefung-im-hexagon.md).

**Berührte Spec-Stellen:** `LH-FA-02.a` · `SPEC-024` · `ARC-002` · `ARC-013`

**Verantwortlich:** pt9912, umgesetzt von Claude (Implementer) auf `main`.

**Autor:** Claude (Planner). **Datum:** 2027-01-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der ausgelieferte Zugriffsport prüft signierte JWT-Access-Tokens freigegebener Aussteller und gibt den
Principal
an die Entscheidung weiter; jedes andere Token verweigert er.

**Ausdrücklich NICHT in diesem Slice:**

- Mandant und weitere Claims im Sicherheitskontext (LH-FA-03, LH-FA-17) — eigener Slice dieser Welle; bis dahin bleibt
  der Mandant leer.
- Abruf und Erneuerung der Schlüssel, auch bei unbekannter Schlüsselkennung (LH-QA-03: Rückzug binnen 5 min) — Aufgabe
  des Adapters in wave-003. Der Kern begrenzt allein, wie lange bestätigte Schlüssel gelten.
- Integrationstest mit Keycloak (LH-RB-01) — er braucht den Adapter aus wave-003.
- Undurchsichtige Tokens und Introspection — nach LH-FA-02 nur mit eigenen Pflichtfällen zulässig.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — alles unter *Abnahme und Closure* zählt nicht
mit.

### Liefer-Punkte

- [ ] LH-FA-02: Happy Path, Boundary und jeder Negativfall haben einen Test, der genau eine Angabe eines gültigen Tokens
      ändert (`TokenAuthenticationTest`).
- [ ] LH-FA-02.a: Die Reihenfolge ist belegt: Ein unzulässiger Algorithmus oder Aussteller löst keinen Abruf aus.
- [ ] Der ausgelieferte Zugriffsport erreicht das Testziel mit gültigem Token und verweigert sonst (`AccessTest`).

### Abnahme und Closure

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `open-pep-domain` | update | freigegebene Aussteller mit Token-Art und Grenzen (LH-FA-02, LH-QA-03) |
| `open-pep-core` | update | JSON lesen, Signatur und Claims prüfen, Anschluss im Zugriffsport (LH-FA-02.a) |
| `TokenAuthenticationTest`, `JsonTest` | neu | Happy, Boundary und Negative nach LH-FA-02 |
| `AccessTest` | update | Durchlauf über den ausgelieferten Port (LH-FA-02, LH-FA-12) |
| `.a-check.yml`, `tools/repo/architecture-fixtures.sh` | update | JDK-Signaturprüfung allein in der Anwendungsschicht ([ADR-0002](../../adr/0002-tokenpruefung-im-hexagon.md)) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): wave-002-kern-tokenprofil ist eröffnet.

**Rückführungen:**

- `in-progress` → `next`: Prüfung der Signatur und der Claims erweisen sich als zwei Lieferungen.
- `in-progress` → `open`: Der Auftraggeber lehnt die Kryptografie des JDK in der Anwendungsschicht ab.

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

- Der eigene JSON-Leser versteht ein Token anders als der Aussteller oder das Ziel — **Ausgang:** offen bis zur Closure.
- Tokens verbreiteter Provider passen nicht zu den Pflichtangaben, etwa weil die Token-Art nur als Claim vorliegt —
  **Ausgang:** offen bis zur Closure.
- Der Port für Vertrauensanker sagt nicht, welcher Schlüssel fehlt; ein Adapter erfährt von einem neuen Schlüssel erst
  mit dem nächsten regelmäßigen Abruf — **Ausgang:** offen bis zur Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/ports-ohne-echten-adapter` (1×) betrifft den Port für
Vertrauensanker und steht als Risiko in §6. `BEO-ALL/inventar-zeilen-gehen-beim-bootstrap-verloren` (1×) berührt diesen
Slice nicht.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
