# Welle wave-002-kern-tokenprofil: Kern und Tokenprofil

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** M1.

**Verantwortlich:** pt9912. **Datum:** 2027-01-02.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Der Kern setzt das Tokenprofil ohne Server und Netz vollständig durch: Ein signiertes Access Token führt über eine
lokale Entscheidung zu genau einem Zugriff oder zur Verweigerung, und ein fremder Adapter kann das mit dem Testkit
nachweisen.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- wave-001-baugrund ist geschlossen: Ihre Ergebnisnotiz liegt in `done/`.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices dieser Welle liegen in `done/`.
- Alle Themen aus §4 sind durch einen Slice geliefert.
- Ein Durchlauf über den ausgelieferten Zugriffsport, allein mit Mitteln des Testkits, besteht Happy Path, Boundary und
  Negative aus [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--providerneutrale-authentisierung),
  [`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--vertrauenswürdiger-sicherheitskontext) und
  [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--tokenbasierte-autorisierung).
- `make gates` ist auf dem Hauptzweig grün.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

| Slice | Titel | Bezug |
|---|---|---|
| [slice-007-tokenpruefung](in-progress/slice-007-tokenpruefung.md) | Prüfung signierter Access Tokens | [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--providerneutrale-authentisierung), [`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--externer-identity-provider) |

Diese Themen gehören zur Welle und bekommen ihren Slice, sobald der vorige Slice ihre Schnittstelle festlegt:

- Sicherheitskontext und Mandant
  ([`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--vertrauenswürdiger-sicherheitskontext),
  [`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--mandantentrennung))
- lokale Entscheidung aus Claims ([`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--tokenbasierte-autorisierung),
  [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--austauschbare-entscheidungsinstanzen))
- öffentliche Routen ([`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--schutzumfang-und-ressourcenbindung))
- Zeitgrenze der Entscheidung und Fehlerverhalten
  ([`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--resilienz-und-entzug),
  [`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--fehlerverhalten-und-verfügbarkeit))
- Fähigkeitsnachweis der Driving Adapter ([`LH-RB-06`](../../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur))
- Testkit mit simuliertem Ziel ([`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--protokoll--und-adapterkonformität),
  [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--testkit))

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: wave-003-http-proxy und wave-004-nachweis-und-betrieb (wegen Ports, Sicherheitskontext und Testkit).
- Wird blockiert von: keiner offenen Welle.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Abruf der Schlüssel über HTTP und Integrationstest mit Keycloak — wave-003; der Kern bleibt ohne Netz.
- HTTP, TLS und lauffähige Kompositionen — wave-003 und wave-005.
- Dauerhafte Nachweisablage und Konfigurationsstände — wave-004.
- Externe Entscheidungsinstanz und BLF — wave-006 und wave-008.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Wird bei der Closure geschrieben.
