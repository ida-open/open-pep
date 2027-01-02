# `make architecture-check` — hält den Modulschnitt und das Hexagon frei

## Vertrag

Rot heißt: Eine Abhängigkeit im Build oder ein Import verletzt eine Regel aus `.a-check.yml`, eine Quelldatei oder ein
Modul liegt außerhalb der vorgesehenen Orte, ein anderes Modul des BLF als `blf-api` ist eingebunden, die BOM ist
unvollständig, oder eine Datei hat eine Form, die das Gate nicht beurteilen kann (Java, Groovy-Build-Datei, ein Name
über mehrere Zeilen, eine offene Zeichenkette). Jeder Befund steht als `pfad:zeile: regel: meldung`. Der Lauf braucht
weder Docker noch Netz.

Bindung: [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur),
[LH-QA-05](../../spec/lastenheft.md#lh-qa-05--austauschbarkeit) und
[ADR-0001](../../docs/plan/adr/0001-framework-in-hexagonaler-architektur.md). Die erlaubten Kanten folgen der
Schichttabelle in [`architecture.md` §2](../../spec/architecture.md#2-schichten-und-constraints).

| Regel | Befund | Ort |
|---|---|---|
| Schichttabelle | `core-impurity`, `port-impurity`, `app-impurity`, `wrong-direction`, `port-direction-mismatch` | `layers`, `edges` |
| Kein Adapter hängt von einem anderen ab | `lateral-adapter` | `layers` |
| Keine Zyklen zwischen Schichten | `cycle` | `cycles` |
| Kern, Ports, Anwendungsschicht und Kontextprüfung importieren nur eine kurze Liste der Standardbibliothek, die Anwendungsschicht dazu die Signaturprüfung des JDK | `import-unlisted` | `allowed_imports` |
| Protokolle und Produkte nur in Adaptern, Kompositionen und Testkit, auch ohne Import ausgeschrieben | wie Schichttabelle, `tech-leak` | `tech`, `qualified_names` |
| Schnittstellen des BLF nur in `adapters/driving/blf` und `adapters/driven/blf` | wie Schichttabelle, `tech-leak`, `forbidden-construct` | `tech`, `forbidden_constructs` |
| Build-Datei eines Framework-Moduls nennt nur das Erlaubte | `shape-unlisted` | `shapes` |
| Vom BLF allein `blf-api`, in jedem Modul, auch mittelbar | `blf-module` | `tools/repo/architecture.sh` |
| Alles liegt in einer Schicht, Module nur an festen Orten | `layer-unassigned`, `module-place` | `coverage`, `tools/repo/architecture.sh` |
| Quelltext und Build-Dateien nur in Kotlin und in beurteilbarer Form | `java-source`, `groovy-build`, `unjudged` | `tools/repo/architecture.sh` |
| Jede Quellwurzel steht unter `resolution`, keine Gruppe ist von der Prüfsumme ausgenommen | `root-missing`, `trusted-group` | `tools/repo/architecture.sh` |
| Jedes Framework-Modul steht mit seinem Ort unter `build_edges` | `place-missing` | `tools/repo/architecture.sh` |
| Adapter und Kompositionen nutzen das Testkit allein in Tests | `testkit-leak`, `tech-leak`, `forbidden-construct` | `tech`, `forbidden_constructs`, `tools/repo/architecture.sh` |
| Die BOM nennt jedes Framework-Modul | `bom-missing` | `tools/repo/architecture.sh` |

`make architecture-fixtures` belegt jede Zeile mit mindestens einem Verstoß: Es legt je Fall einen Baum mit den echten
Regeln an und verlangt genau die erwarteten Befunde. Ein zusätzlicher Befund `cycle` zählt dabei nicht, weil eine
verbotene Gegenkante auch einen Zyklus schließt. Erlaubte Formen müssen grün sein.

## Grenze — was das Grün nicht abdeckt

1. **Text statt Übersetzung.** a-check liest Quelltext und löst keine Typen auf. Reflexion und abgeleitete Typen sieht
   es nicht.
2. **Ausgeschriebene Namen.** Ohne Import erfasst das Gate die Liste unter `tech` und die Pakete der eigenen Schichten;
   ein anderer Typ, etwa `java.util.logging.Logger`, fällt allein als Import auf. Ein Produkt außerhalb der Liste
   braucht eine Abhängigkeit, und die ist in einem Framework-Modul ein Befund. Auch ein erfasster Name bleibt ohne
   Befund, wenn er am Punkt ein Leerzeichen trägt oder in einer Zeichenkette steht, etwa als Ausdruck
   `"${java.net.http.HttpClient.newHttpClient()}"`. Strenger ist `forbidden_constructs`: Ein dort gesperrter Name ist
   auch in einer Zeichenkette rot, dort aber nur in einer Zeile und ohne Backticks. Ein- und Ausgabe über `println` oder
   `System` prüft niemand.
3. **Tests.** Importe in `src/test` sind frei; die Abhängigkeiten der Tests in der Build-Datei gelten wie alle anderen.
   Ausnahme ist das Testkit in Tests von Adaptern und Kompositionen: Der Aufruf `testImplementation(…)` steht dafür
   allein in seiner Zeile, der Import in `src/test`. In `src/main` erkennt das Gate das Testkit nicht, wenn sein Name
   ohne Import mit einem Leerzeichen am Punkt oder in einer Zeichenkette mit Backticks oder Umbruch ausgeschrieben ist,
   oder wenn die Datei selbst das Paket des Testkits mit Backticks deklariert. Das übersetzt nur, wenn die Build-Datei
   das Testkit auf einem Umweg nach Grenze 4 einbindet.
4. **Adapter und Kompositionen.** Ihre Build-Dateien haben keine geschlossene Liste. Einen Alias des Versionskatalogs
   meldet a-check nur als Hinweis. `add(…)`, `apply(…)` und `dependencies.…` sind rot; weitere Umwege über die
   Programmierschnittstelle von Gradle sieht das Gate nicht.
5. **Orte als Teil des Pfads.** Die Ausnahmen unter `tech` vergleicht a-check als Teil des Pfads: Auch ein Adapter
   `adapters/driven/blf-…` darf `blf-api` nutzen.
6. **Kommentare in Build-Dateien.** `blf-module` liest sie mit; ein Name `blf-…` außer `blf-api` ist auch dort rot.
7. **Erzeugter Code.** Was unter `build/` eines Moduls liegt, prüft das Gate nicht; seine Abhängigkeiten stehen in der
   Build-Datei und gelten.
8. **Build-Logik.** Das Verzeichnis eines Projekts nennt `build_edges`; ob `settings.gradle.kts` dasselbe einbindet,
   prüft niemand. Was die Build-Datei im Wurzelverzeichnis oder ein Plugin einem Modul hinzufügt, sieht das
   Gate nicht.

## Ein Modul hinzufügen

- **Adapter:** `adapters/driving/<name>` oder `adapters/driven/<name>`; **Komposition:** `compositions/<name>`. Die
  Regeln gelten ab der ersten Datei; die Quellwurzel kommt unter `resolution`.
- **Framework-Modul:** `modules/open-pep-<name>`; Schicht, Kanten, Ort unter `build_edges`, Zeile unter `shapes`, Wurzel
  unter `resolution` und Negativbeispiel in `tools/repo/architecture-fixtures.sh`, dazu der Name in
  `settings.gradle.kts` und der Eintrag in `open-pep-bom`.

Ein Diff an `.a-check.yml`, der etwas erlaubt, ändert eine Architekturregel; dafür gilt `AGENTS.md` §3.6.

## Ausgänge von `tools/repo/architecture.sh`

`make` meldet jeden Ausgang ungleich 0 selbst mit Exit 2.

| Exit | Bedeutung |
|---|---|
| 0 | kein Befund |
| 1 | mindestens ein Befund |
| 2 | kein Urteil: a-check fehlt (`make build-fetch`), Inventar und Pin nennen verschiedene Versionen, oder `.a-check.yml` ist ungültig |
