# Welle wave-001-baugrund — Baugrund — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-001-baugrund
**Abschluss:** 2027-01-02
**Verantwortlich:** pt9912

## Was wurde geliefert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — *was gelernt wurde*: geliefert · was
funktionierte · was anders lief. Mit ID-Bezug, wo es einen gibt.

- Ein Build, der mit gepinnten JDKs, Gradle und Bibliotheken ohne Netz übersetzt und testet (`slice-002`,
  [`LH-QA-09`](../../../../spec/lastenheft.md#lh-qa-09--umgebungs-zusage)).
- Die Laufzeitmatrix mit zwei JDK-LTS- und zwei Kotlin-Versionen (`slice-003`,
  [`LH-RB-05`](../../../../spec/lastenheft.md#lh-rb-05--plattform)).
- Modulschnitt und Architekturregeln als Gate mit Negativbeispielen (`slice-004`, `slice-006`,
  [`LH-RB-06`](../../../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur)).
- Kernmodell, sechs Ports und ein Durchlauf, der ohne gültige Entscheidung verweigert (`slice-005`,
  [`LH-FA-07`](../../../../spec/lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen)).

## Was hat funktioniert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3.

- Review und Verifikation in getrenntem Kontext fanden in jedem Slice Fehler, die der Autor nicht sah.
- Jede Schutzregel einzeln abzuschwächen zeigte, welche Zusage kein Test hält.

## Was ging anders als geplant?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — jede Zeile moeglichst mit der Konsequenz,
die daraus schon gezogen wurde (Folge-Slice, Spec-Version).

- `slice-006` kam während der Welle dazu: Die Module liegen seitdem unter `modules/`.
- Ein großer Teil des Aufwands galt Schreibweisen, die das Werkzeug der Architekturprüfung übersah und die im Repo nicht
  vorkommen. Die Regel unten begrenzt das.
- Das Kernmodell entstand vor dem ersten echten Adapter; ob die Ports passen, zeigt wave-003.

## Steering-Loop-Einträge

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 (hier stehen **nur** Beobachtungen, die im
Register 3× erreicht haben; jeder Eintrag nennt seine `BEO-<KUERZEL>/<slug>`) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (Feld
und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der Backticks; die
**Spec-Lücke** trägt statt `liegt in` ihre `LH-*`-ID — das ist kein Versehen).

- **Guide** ergänzt: Die Beschreibung eines Wächters sagt nur zu, was eine Gegenprobe zeigt; der Rest steht als Grenze
  — liegt in `AGENTS.md §3.8`.
  Auslöser: `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft` (`slice-002` bis `slice-006` — 5×).

## Beobachtungs-Register (Zeiger)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register — der Zähler wird **nicht** hier gepflegt; diese
Sektion ist ein Zeiger und trägt keine Daten.

Der Zähler steht in [`../observations/`](../observations/).
Was in dieser Welle **3×** erreicht hat, steht oben unter
*Steering-Loop-Einträge*.

## Folge-Slices

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — **derivativ**: Diese Liste zeigt nur,
das Original ist die Slice-Datei. Jeder genannte Folge-Slice muss als Datei im
Planning-Lifecycle existieren; genannt ohne angelegt ist dieselbe Klasse wie
ein halluziniertes Gate.

Keine aus dieser Closure. `slice-001` (Fernzugriff auf den BLF) bleibt in `open/`: Er wartet auf den Entwurf von
Open IAM und wird vor wave-009 gebraucht.

## Verifikation

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 1 — keine Behauptung ohne nachprüfbaren
Anker (Hash, Lauf, Zahl).

- Frischer Klon von `main` auf `9fc68ce`, nach `make build-fetch`: `make gates`
  Exit 0, 270 Architekturfälle ohne Fehler, Doku-Gate ohne Befund.
- Laufzeitmatrix auf diesem Stand: JDK 21.0.13.1 und 25.0.5.1, je mit Kotlin 2.5.0 und 2.4.21,
  jeweils 85 Tests in 2 von 2 Modulen mit Tests.
- Negativlauf im selben Klon, `open-pep-domain` mit Abhängigkeit auf `open-pep-adapter-api`: `make gates` rot
  (Exit 2) mit `core-impurity`, `cycle` und `shape-unlisted`.
- Trigger-Audit: Carveouts 0 offen; Gates mit Reifestufe 0 vorhanden;
  [ADR-0001](../../adr/0001-framework-in-hexagonaler-architektur.md) bestätigt, keine ihrer Bedingungen ist
  eingetreten; Hard Rules in `AGENTS.md` §3 ohne befristeten Eintrag.
- Replay-Lauf und Coverage: Dafür gibt es in diesem Repo kein Gate.
