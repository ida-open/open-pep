# Review-Report: slice-004-modulschnitt-und-architekturtest — 2027-01-01

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen, Hard Rules und Konventionen.

**Gegenstand:** uncommitteter Arbeitsstand über `2e9fb93`, einschließlich unversionierter Dateien. Stand nach
`tools/harness/working-tree-hash.sh`: `1d8cb388c12e…e968e539c`, berechnet vor dem Anlegen dieses Reports.

**Skill:** `.harness/skills/reviewer.md`, Version 2, SHA-256 `78dde672…65c7b` ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:** Plan von `slice-004`, [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md),
[LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur),
[LH-QA-05](../../spec/lastenheft.md#lh-qa-05--austauschbarkeit), `spec/architecture.md` §1 und §2, `AGENTS.md` §3,
`harness/conventions.md` mit MR-002, der Review zu `slice-002`, die Beobachtung
`BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft` und das Benutzerhandbuch von a-check.

**Einschränkungen des Laufs:** Alle Proben liefen in Kopien des Arbeitsstands mit verlinkten Werkzeugen. Die DoD prüft
der Verifier.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Quelltext in einem Paket namens `build` sieht das Gate nicht: a-check nimmt `**/build/**` aus, die Java-Suche überspringt jedes Verzeichnis `build`. Szenario: `core/build/Fall.kt` in `open-pep-core` importiert `java.net.http.HttpClient`; Gradle übersetzt die Datei, `make gates` bleibt grün. Ebenso eine Java-Datei dort und ein Adaptermodul namens `build` mit Import der Anwendungsschicht. `.gitignore` hält solche Pakete eigens für git sichtbar; die Grenze der Sensor-Datei nennt den Fall nicht. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur), [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md) | `.a-check.yml` · `"**/build/**"`; `tools/repo/architecture.sh` · `find . \( -name build` | ja — `make gates` mit dieser Datei | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-2 | MEDIUM | Die Regeln für Abhängigkeiten lesen nur `build.gradle.kts`; Gradle zieht ein daneben liegendes `build.gradle` vor. Szenario: `open-pep-core/build.gradle` bindet `open-pep-testkit` ein und nennt ein fremdes Produkt; Gradle verwendet diese Datei, geprüft wird die unbenutzte, `make gates` bleibt grün. Auch ein Adapter, der nur `build.gradle` hat und `open-pep-core` einbindet, ist für `make architecture-check` grün. Die Grenze nennt das nicht. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur), [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md) | `harness/sensors/architecture-check.md` · „Build-Datei eines Framework-Moduls nennt nur das Erlaubte“; `.a-check.yml` · `files: ["**/build.gradle.kts"]` | ja — `make gates` mit dieser Datei | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-3 | LOW | Einige gültige Schreibweisen bleiben grün, ohne in der Grenze zu stehen. `package …; import java.net.http.HttpClient` in einer Zeile übersetzt und besteht `make gates`; dasselbe gilt im Architektur-Gate für einen zweiten Import nach Semikolon und einen über Zeilen verteilten Namen (jeweils nur Hinweis). Ein ausgeschriebenes Produkt, das nicht unter `tech` steht (`dev.cel.…`), bleibt ganz ohne Meldung; Grenze 2 nennt nur Typen des JDK. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur) | `harness/sensors/architecture-check.md` · „importieren nur eine kurze Liste der Standardbibliothek“, „auch ohne Import ausgeschrieben“ | ja — `make architecture-check` mit diesen Zeilen | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-4 | LOW | a-check vergleicht die Orte unter `tech` als Teilstring des Pfads. `adapters/driven/blf-audit` und ein Testkit-Paket unter `testkit/adapters/driven/blf/` dürfen deshalb den BLF importieren; zugesagt sind genau zwei Verzeichnisse. | `spec/architecture.md` §2, Maintainability | `harness/sensors/architecture-check.md` · „Schnittstellen des BLF nur in `adapters/driving/blf` und `adapters/driven/blf`“; `.a-check.yml` · `adapter: ["adapters/driving/blf", "adapters/driven/blf"]` | ja — `make architecture-check` | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-5 | LOW | Ein Untermodul in einem Framework-Modul erbt dessen Schicht, aber nicht die geschlossene Liste seiner Build-Datei. `open-pep-core/netz/build.gradle.kts` mit `io.netty:netty-all` ist grün und ohne Hinweis. Die Grenze nennt offene Build-Dateien nur für Adapter und Kompositionen; ein verbotener Import dort bliebe rot. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur) | `.a-check.yml` · `files: ["open-pep-core/build.gradle.kts"`; `harness/sensors/architecture-check.md` · „Ihre Build-Dateien haben keine geschlossene Liste“ | ja — `make architecture-check` | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-6 | LOW | Die Negativbeispiele belegen weniger, als die Sensor-Datei sagt. Diese Lockerungen lassen alle 140 Fälle grün: BLF im Testkit erlaubt, BLF in Kompositionen erlaubt, `java.util.concurrent` und `java.security` in der Standardliste. Außerdem gilt „genau den erwarteten Befund“ nicht für `cycle`; einen unerwarteten Zyklus filtert das Skript heraus und sagt das nur im eigenen Kopf. | [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md), Maintainability | `harness/sensors/architecture-check.md` · „belegt jede Zeile“; `tools/repo/architecture-fixtures.sh` · `sed '/ cycle$/d'` | ja — `make architecture-fixtures` mit gelockerter `.a-check.yml` | Negativbeispiel fehlt für einen Teil der Regel |
| F-7 | LOW | MR-002 zählt auf, welche Werkzeuge ihr Soll aus einer Pin-Stelle beziehen, und nennt als Abgleich allein `make test`. a-check kommt als drittes `abgeleitet:` hinzu, mit Abgleich in `make architecture-check`; die geltende Adaption kennt beides nicht. | `harness/conventions.md` MR-002 | `harness/conventions/MR-002-umgebungs-soll-aus-pin-stelle-oder-manifest.md` · „JDK und Gradle haben eine Pin-Stelle“ | nein | Konvention nicht nachgezogen |
| F-8 | LOW | Der Plan meldet das Beobachtungs-Register als leer. Seit der Closure von `slice-002`, vor dem Start dieses Slice, stehen dort zwei Einträge, darunter der hier einschlägige über Wächter, die mehr zusagen, als sie prüfen; F-1 bis F-6 gehören in diese Klasse. | `v7.2.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung | Plan von `slice-004` §8 · „keine Treffer, das Register ist leer“ | nein | Vorprüfung im Plan veraltet |
| F-9 | INFO | Die Regel `blf-module` liest auch Kommentare: `// blf-profil` in einer Build-Datei ist rot, mit der Meldung, `blf-profil` sei ausgeschlossen. Das ist die sichere Richtung, aber in der Sensor-Datei nicht genannt. | Maintainability | `tools/repo/architecture.sh` · `blf-[a-z][a-z0-9-]*` | ja — `make architecture-check` | Fehlalarm durch Textsuche |
| F-10 | INFO | Ob `open-pep-bom` alle Module nennt, prüft kein Gate: Ohne die Zeile für `open-pep-core` bleibt `make architecture-check` grün. Heute ist die Liste vollständig, und die Anleitung für neue Module nennt den Eintrag. | `spec/architecture.md` §2 | `.a-check.yml` · `files: ["open-pep-bom/build.gradle.kts"]` | ja — `make architecture-check` mit entfernter Zeile | Vollständigkeit einer Liste ungeprüft |

## Belegte Gegenproben

| Eingriff in der Kopie | Ergebnis |
|---|---|
| keiner | `make gates` grün in 26 s; `make architecture-fixtures` 140 Fälle, 0 Fehler, etwa 3 s |
| F-1, F-2 und die erste Form aus F-3, je eigene Kopie | `make gates` jeweils Exit 0; `gradlew :open-pep-core:dependencies` zeigt bei F-2 das Testkit und das Produkt; das Produkt löste ohne Netz nicht auf, und ohne Quelltext im Modul fiel das nicht auf |
| je eine zusätzliche Kante für jedes nicht erlaubte Schichtpaar | Negativbeispiele rot; grün nur, wo die Rollen-Regel von a-check weiter greift, und bei Paaren mit `bom` |
| `cycles`, `coverage`, `qualified_names`, die Regel für den BLF oder die Standardliste der Kontextprüfung entfernt | Negativbeispiele jeweils rot |
| je eine erlaubte Kante entfernt | rot, außer Komposition zu Kern, Driving Ports und Driven Ports: dafür fehlt ein erlaubtes Beispiel |
| fremde Bibliothek, die `blf-policy` nur zur Laufzeit mitbringt, Prüfsummen über `gradle.sh checksums` | rot mit `blf-module`; die Zusage „auch mittelbar“ hält in diesem Fall |
| BLF importiert in Testkit und Komposition, `blf-api` als Koordinate in einem anderen Adapter oder einer Komposition | jeweils rot mit `tech-leak` |
| Import mit Sternchen, Backticks oder Kommentar | jeweils rot |
| `buildSrc` mit Build-Datei; `includeBuild` mit `blf-policy` im Pfad | jeweils rot |
| `.a-check.yml` fehlt oder ist ungültig; a-check fehlt; Inventar nennt eine andere Version | jeweils Exit 2 |
| a-check aus leerer Ablage geholt; Prüfsumme im Pin geändert | Programm gleich dem im Repo verwendeten; bei falscher Summe Exit 1, nichts abgelegt |

Der Digest des Image-Index im Kommentar von `tools/repo/tool-pins.txt` stimmt mit der Registry überein.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `.a-check.yml`, Kanten und Schichten | geprüft, ohne Befund; sie entsprechen der Schichttabelle in `spec/architecture.md` §2 |
| `tools/repo/tools-fetch.sh`, `tools/repo/tool-pins.txt`, `tools/repo/bin/` | geprüft, ohne Befund |
| `tools/harness/environment-inventory.txt`, `repo.mk` | geprüft, ohne Befund; beide Ziele hängen an der Gate-Kette und an `environment-check` |
| `build.gradle.kts`, `settings.gradle.kts`, `open-pep-*/build.gradle.kts` | geprüft, ohne Befund; die Regeln von `open-pep-domain` liegen unverändert an gemeinsamer Stelle |
| `README.md`, `README.de.md`, `AGENTS.md`, `harness/README.md`, `harness/sensors/test.md` | geprüft, ohne Befund |
| `harness/sensors/environment-check.md` | geprüft, ohne Befund |
| Kommentare nach `AGENTS.md` §3.7 in den geänderten Dateien | geprüft, ohne Befund |
| Suppression, Gate-Lockerung, Geheimnisse, interne Adressen | geprüft, ohne Befund; `.d-check.yml` ist unverändert |

## Nicht geprüft

- `make build-fetch` als Ganzes von leerer Ablage und der Abruf von JDK, Gradle und Bibliotheken; geprüft ist nur der
  Abruf von a-check.
- Andere Plattformen, `make -j` und Gradle-Aufrufe außerhalb der Targets.
- a-check selbst über das beobachtete Verhalten hinaus.
- Echte Adapter, Kompositionen und Bibliotheken des BLF; die Proben nutzen Attrappen.
- Die DoD; sie prüft der Verifier.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 6 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Gate-Vertrag sagt mehr zu als das Gate prüft (5×) · Negativbeispiel fehlt für einen
Teil der Regel · Konvention nicht nachgezogen · Vorprüfung im Plan veraltet · Fehlalarm durch Textsuche ·
Vollständigkeit einer Liste ungeprüft

## Verdikt

**Merge-blockierend:** ja, wegen F-1 und F-2.

**Übergabe:** Findings an den Implementer, die Finding-Klassen in die Closure-Notiz von `slice-004` §7. Der Report
ersetzt keine Verifikation der DoD.

## Nachprüfung

**Gegenstand:** Arbeitsstand mit dem Hash `8c344a44176d…e71f80a0c98d`, weiter über `2e9fb93`, berechnet vor diesem
Abschnitt. Die Befunde oben stehen im Wortlaut der Erstprüfung; Zitate daraus können im korrigierten Stand fehlen.

| ID | Ergebnis | Eigene Probe am korrigierten Stand |
|---|---|---|
| F-1 | behoben | Kotlin- und Java-Datei im Paket `build` und ein Adapter namens `build`, der den Kern des Frameworks importiert: jeweils rot. `settings.gradle.kts` meldet nicht eingebundene Module namens `build` und `src`. Folge der Korrektur siehe F-14 |
| F-2 | behoben | `build.gradle` in `open-pep-core` und in einem Adapter: jeweils rot mit `groovy-build`; ein nicht eingebundenes Modul mit `build.gradle` bricht den Gradle-Lauf ab |
| F-3 | behoben | `package …; import …`, zweiter Import nach Semikolon und Name über zwei Zeilen: jeweils rot mit `unjudged`. Ausgeschriebene Produkte außerhalb von `tech` nennt jetzt die Grenze. Zwei Randfälle siehe F-12 |
| F-4 | behoben | Testkit-Paket unter `adapters/driven/blf/`, mit Import und ausgeschrieben: rot mit `forbidden-construct`. `adapters/driven/blf-audit` bleibt grün, wie die Grenze es jetzt sagt |
| F-5 | behoben | Untermodul in `open-pep-core` mit fremdem Produkt: rot mit `module-place` |
| F-6 | behoben | BLF im Testkit oder in Kompositionen erlaubt, `java.util.concurrent` freigegeben: die Negativbeispiele werden rot. Die Ausnahme für `cycle` steht in der Sensor-Datei |
| F-7 | behoben | MR-002 nennt a-check und `make architecture-check`; das Verhalten bei abweichendem Inventar entspricht dem |
| F-8 | behoben | §8 nennt beide Beobachtungen; die neue Begründung geht zu weit, siehe F-15 |
| F-9 | dokumentiert | Grenze 6 beschreibt das Verhalten zutreffend |
| F-10 | behoben | BOM ohne die Zeile für `open-pep-core`: rot mit `bom-missing`. Eine Lücke der Regel siehe F-13 |

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-11 | LOW | Grenze 4 sagt, eine nicht erkannte Form einer Abhängigkeit melde a-check als Hinweis. `dependencies.add("implementation", project(":open-pep-core"))` in einem Adapter bleibt ohne Hinweis und grün, `make gates` endet mit 0, und Gradle bindet das Modul ein. Ebenso still ist `apply(from = …)` auf ein weiteres Skript. Ein Import aus dem Modul bliebe rot. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur) | `harness/sensors/architecture-check.md` · „meldet a-check nur als Hinweis“ | ja — `make architecture-check` | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-12 | LOW | Zwei Formen in `open-pep-core` bestehen `make gates` trotz Import von `java.net.http.HttpClient`. Enthält der Dateiname ein Leerzeichen, wird aus dem Hinweis von a-check kein Befund `unjudged`. Steht der Import direkt hinter einem UTF-8-BOM am Dateianfang, meldet niemand etwas. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur) | `tools/repo/architecture.sh` · `[^ :]+\.kt:[0-9]+` | ja — `make gates` mit diesen Dateien | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-13 | LOW | `bom-missing` sucht den Text in der ganzen Datei, auch in Kommentaren. Eine auskommentierte Zeile in `open-pep-bom` gilt als vorhanden; `make gates` bleibt grün, und das Modul fehlt in der BOM. | `spec/architecture.md` §2, Maintainability | `tools/repo/architecture.sh` · `grep -qF "project(\":$modul\")"` | ja — `make architecture-check` | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-14 | LOW | Seit der Korrektur zu F-1 liest das Gate auch Build-Ausgaben. Szenario: Ein Adapter erzeugt Java-Code nach `build/generated`, etwa für gRPC; der erste Lauf ist grün, weil die Architekturprüfung vor dem Build läuft, der nächste rot mit `java-source`. Heute erzeugt kein Modul Quelltext, ein zweiter Lauf nach `make gates` ist grün. Die Grenze nennt den Fall nicht. | [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md), Maintainability | `tools/repo/architecture.sh` · „Ausgenommen sind allein versteckte Verzeichnisse der Wurzel“ | ja — `make architecture-check` mit Java-Datei unter `build/generated` | Ergebnis hängt vom vorigen Lauf ab |
| F-15 | LOW | §8 sagt, die Negativbeispiele deckten jede Form eines zugesagten Verstoßes ab und würden selbst durch Abschwächen der Regeln geprüft. Der Kopf des Skripts sagt das Gegenteil („nicht jede Schreibweise“), und kein Target schwächt Regeln ab. Grün bleiben etwa: `grpc` oder `java.sql` aus `tech` gestrichen, die Suche nach Java-Dateien wieder ohne Verzeichnisse `build`, `*.gradle` aus der Suche nach BLF-Modulen gestrichen. | Maintainability | Plan von `slice-004` §8 · „decken darum jede Form eines zugesagten Verstoßes ab“ | ja — `make architecture-fixtures` mit abgeschwächten Regeln | Plan sagt mehr zu als belegt ist |
| F-16 | INFO | Ein Arbeitsbaum unter `.claude/worktrees/` macht `make architecture-check` rot mit `layer-unassigned`. `AGENTS.md` §6 sieht für diesen Ort eine Ausnahme nur in `.d-check.yml` vor; `.a-check.yml` hat keine. Das war schon in der Erstprüfung so. | `AGENTS.md` §6 | `.a-check.yml` · `exclude:` | ja — `make architecture-check` mit solchem Arbeitsbaum | Fehlalarm durch fremden Arbeitsbaum |
| F-17 | INFO | `unjudged` trifft auch Text, der kein Import ist: `import /*` in einem KDoc und `import a; import b` in der Zeichenkette einer Annotation. Sichere Richtung, in der Sensor-Datei nicht genannt. | Maintainability | `tools/repo/architecture.sh` · „Kommentar direkt hinter import“ | ja — `make architecture-check` | Fehlalarm durch Textsuche |

**Nichts Neues gebrochen, soweit geprobt:** `make gates` am unveränderten Stand grün, `make architecture-check` danach
ebenfalls; `make architecture-fixtures` 165 Fälle, 0 Fehler. Grün bleiben Testquellen in Modulen, Adaptern und
Kompositionen mit freien Importen, `src/integrationTest` mit JUnit, Importe mit Alias und Zeilenkommentar, mehrzeilige
Aufrufketten, geschachtelte Kommentare, der BLF in Kommentaren von Testkit und Komposition und eine Komposition mit
dem BLF-Adapter.

**Nicht geprüft:** ein echter Codegenerator (F-14 mit abgelegten Dateien), der Abruf aus dem Netz, andere Plattformen.

| Kategorie | neu |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 5 |
| INFO | 2 |

**Merge-blockierend nach der Nachprüfung:** nein. F-1 und F-2 sind behoben, die neuen Befunde sind LOW und INFO.
