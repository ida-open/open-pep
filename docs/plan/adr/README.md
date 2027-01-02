# ADR-Index — Open PEP

| ID | Titel | Status | Bezug |
|---|---|---|---|
| [0001](0001-framework-in-hexagonaler-architektur.md) | Framework in hexagonaler Architektur statt fertigem Werkzeug | Accepted 2027-01-01 | `LH-RB-06`, `LH-FA-16`, `LH-FA-20` |
| [0002](0002-tokenpruefung-im-hexagon.md) | Tokenprüfung im Hexagon mit der Kryptografie des JDK | Accepted 2027-01-02 | `LH-FA-02`, `LH-RB-01`, `LH-RB-06` |

## Konventionen

- ADRs sind nach `Accepted` **immutable** (siehe Baseline-Regelwerk `modul-04-adrs.md`).
- Schärfungen entstehen als neue ADR mit `Supersedes ADR-NNNN`.
- Bei `Accepted`: diesen Index aktualisieren (Status, Datum).
- Jede ADR deklariert im `**Schärft:**`-Feld *aufwärts*, welche Spec-Stelle
  sie verbindlich macht (Baseline-Regelwerk `grundlagen-referenz-richtung.md` §Referenz-Richtung (SDP)) —
  als Kennung (`SPEC-*`, `ARC-*`, `<PREFIX>-FA-*.<Buchstabe>`), ersatzweise als
  Abschnitt, wo die Sektion keine Kennungen vergibt.
  Prozess-ADRs ohne Spec-Stratum tragen `—`; die ADR eines Gates, dessen
  Werkzeug festlegt, was es prüft, schärft dessen Spec-Stelle.
