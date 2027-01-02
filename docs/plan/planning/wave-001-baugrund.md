# Welle wave-001-baugrund: Baugrund

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** M1.

**Verantwortlich:** pt9912. **Datum:** 2027-01-01.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Ein frischer Klon baut, testet und prüft das Framework-Gerüst mit einem Befehl; der Aufbau hält die Abhängigkeitsregeln
aus [`LH-RB-06`](../../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur) nachweislich ein.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- [ADR-0001](../adr/0001-framework-in-hexagonaler-architektur.md) ist `Accepted`.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices dieser Welle liegen in `done/`.
- `make gates` ist auf einem frischen Klon des Hauptzweigs grün, mit Build, Tests und Architekturtest.
- Auf diesem Stand läuft die Laufzeitmatrix für alle Module grün, nicht nur für das erste.
- Ein Negativlauf mit einer eingebauten unzulässigen Abhängigkeit macht `make gates` rot; der Beleg steht in der
  Ergebnis-Notiz `wave-001-baugrund-results.md`.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

| Slice | Titel | Bezug |
|---|---|---|
| [slice-002-build-fuer-kotlin-jvm](done/slice-002-build-fuer-kotlin-jvm.md) | Build für Kotlin/JVM als Gate | LH-RB-05, LH-QA-09 |
| [slice-003-laufzeitmatrix](done/slice-003-laufzeitmatrix.md) | Laufzeitmatrix für JDK und Kotlin | LH-RB-05 |
| [slice-004-modulschnitt-und-architekturtest](done/slice-004-modulschnitt-und-architekturtest.md) | Modulschnitt und Architekturtest als Gate | LH-RB-06, LH-QA-05 |
| [slice-005-kernmodell-und-ports](done/slice-005-kernmodell-und-ports.md) | Kernmodell und erste Ports | LH-RB-06, LH-FA-01, LH-FA-05, LH-FA-07 |
| [slice-006-modulverzeichnis](done/slice-006-modulverzeichnis.md) | Module des Frameworks unter `modules/` | LH-RB-06 |

`slice-002` kommt zuerst. Danach können `slice-003` und `slice-004` nebeneinander laufen; `slice-005` folgt auf
`slice-004`, `slice-006` auf `slice-005`.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: wave-002-kern-tokenprofil (wegen Modulschnitt, Ports und Gates).
- Wird blockiert von: keiner Welle.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Tokenprüfung, lokale Entscheidung und Testkit mit Vertragsfällen — wave-002.
- HTTP, TLS und jede lauffähige Komposition — wave-003 und wave-005.
- CI und Veröffentlichung von Artefakten — spätestens mit den Release-Gates in wave-007.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: [wave-001-baugrund-results.md](wave-001-baugrund-results.md)
Zähler: [Beobachtungs-Register](../observations/)
