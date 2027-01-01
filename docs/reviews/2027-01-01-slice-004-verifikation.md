# Verifikationsbericht: slice-004-modulschnitt-und-architekturtest — 2027-01-01

**Art:** Verifikation gegen DoD, Plan, [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur),
[LH-QA-05](../../spec/lastenheft.md#lh-qa-05--austauschbarkeit),
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md) und `spec/architecture.md` §1 und §2; kein Review.

**Rolle:** Verifier, Claude (claude-opus-5-6), eigener Kontext. **Datum:** 2027-01-01.

**Regelwerk:** `v7.2.0` · `regelwerk/modul-11-verification.md`.

**Gegenstand:** uncommitteter Arbeitsstand über `2e9fb93`, Stand nach `tools/harness/working-tree-hash.sh`:
`8c344a44176d…e71f80a0c98d`. Danach änderte sich bis zum Ende der Proben nur der Review-Report.

## Gesamturteil

**Bestätigt** für die drei Liefer-Punkte: Was die DoD abweisen lässt, wird in der üblichen Schreibweise abgewiesen, und
die Negativbeispiele hängen nachweislich an den Regeln.

Ein Befund (V-1, MEDIUM) betrifft die Gegenrichtung: Das Gate sperrt auch das zulässige `blf-api`, sobald dessen
Prüfsummen eingetragen sind. Er verletzt keinen Liefer-Punkt und wirkt erst mit dem ersten BLF-Adapter. Er sollte vor
der Closure behoben werden oder dort einen Folge-Slice bekommen. Die Closure-Punkte sind offen und hier nicht bestätigt.

## Liefer-Punkte

| DoD-Punkt | Ergebnis | Eigener Beleg |
|---|---|---|
| Sieben Module bauen | erfüllt | `gradlew build` mit den Einstellungen aus `tools/repo/gradle.sh`, ohne Netz, ohne alte Ausgaben: Exit 0, sechs JARs. Fünf davon sind leer, die Module haben planmäßig noch keinen Quelltext. Mit je einer Klasse samt erlaubten Abhängigkeiten übersetzen alle; ein scheiternder Test in `open-pep-core` macht den Lauf rot. Die BOM hat kein eigenes Artefakt; eine Probe-Komposition bezog `open-pep-core` und `open-pep-context-verifier` ohne Versionsangabe über sie und übersetzte |
| Schichttabelle und Zyklenfreiheit in `make gates`, je Regel ein Negativbeispiel | erfüllt, Grenze siehe V-2 | siehe „Schichttabelle“ und „Negativbeispiele“ |
| Protokolle, Produkte und BLF im Hexagon, `blf-policy` und `blf-decision` überall | erfüllt, siehe V-1 und V-4 | siehe „Protokolle, Produkte und BLF“ |

`make gates` an einer unveränderten Kopie: Exit 0, 67 s bei stark belasteter Maschine; der Gate-Nachweis trägt den
Hash oben. Der Nachweis im Repo nennt denselben Hash.

### Schichttabelle

Abgeleitet aus der Spalte „Darf importieren“ für neun Schichten: 20 erlaubte und 52 verbotene Paare, dazu Driving zu
Driving und Driven zu Driven. Jedes Paar lief einmal als Import und einmal als `implementation(project(":…"))`.

| Probe | Ergebnis |
|---|---|
| 54 verbotene Paare als Abhängigkeit im Build | alle rot |
| 54 verbotene Paare als Import | 45 rot; 9 grün, alle aus Driving Adapter, Driven Adapter oder Testkit auf Adapter oder Komposition, siehe V-2 |
| 20 erlaubte Paare als Import | alle grün |
| 20 erlaubte Paare als zusätzliche Build-Zeile | bei Adaptern und Kompositionen grün; bei Framework-Modulen rot mit `shape-unlisted`, weil deren Datei nur die feste Form zulässt, in der die Kante schon steht |
| gegenseitige Abhängigkeit von Kern des Frameworks und Testkit im Build | rot mit `cycle` |

### Negativbeispiele

`make architecture-fixtures`: 165 Fälle, 0 Fehler. Gegenprobe mit 99 einzeln abgeschwächten Fassungen von `.a-check.yml`
und `tools/repo/architecture.sh`, dazu 8 weiteren Läufen, weil 4 davon eine ungültige Konfiguration ergaben:

| Abschwächung | Ergebnis |
|---|---|
| je verbotenem Schichtpaar eine zusätzliche Kante (52) | 37 rot; 15 grün, weil die Rollen-Regel von a-check das Paar weiter meldet. Ohne die Rollen werden die Beispiele rot |
| `cycles`, `coverage`, `qualified_names`, BLF unter `tech`, jede Zeile unter `forbidden_constructs` und `shapes`, `allowed_imports` je Schicht | jeweils rot; ohne `cycles` scheitert genau der Fall „Zyklus zwischen den Ports“ |
| jede eigene Regel aus `tools/repo/architecture.sh`, `blf-module` je Dateiart, `unjudged` in beiden Teilen | jeweils rot |
| erlaubte Kante Komposition zu Kern, Driving Ports oder Driven Ports entfernt | grün: dafür fehlt ein erlaubtes Beispiel. Die DoD verlangt nur Negativbeispiele |

Je Regel gibt es also mindestens ein Negativbeispiel, das an ihr hängt, nicht für jede Schreibweise.

### Protokolle, Produkte und BLF

| Probe | Ergebnis |
|---|---|
| 24 Importe je Modul in Kern, beiden Ports, Anwendungsschicht und Kontextprüfung, darunter Socket, Datei, SQL, TLS, Servlet, gRPC, Kafka, Keycloak, Kubernetes, Redis, CEL, Open IAM, Open NET, Open PAM | alle rot; grün ist `java.util.ServiceLoader`, weil `java.util` frei ist |
| fünf fremde Abhängigkeiten je Modul im Build, darunter Katalog, Test, `files(…)` und `blf-api` | alle rot |
| ausgeschriebene Namen ohne Import, neun je Modul | vier rot (`java.net.http`, Keycloak, gRPC, BLF); fünf grün (Redis, Kubernetes-Client, CEL, Open NET, `java.util.logging`). Grenze 2 der Sensor-Datei nennt das; die nötige Abhängigkeit wäre im Build rot |
| `blf-policy` und `blf-decision` in zwölf Modulen, je als `implementation`, `testImplementation` und `testRuntimeOnly` | alle 72 rot |
| beide im Versionskatalog, in `settings.gradle.kts` oder in der Prüfsummenliste | rot |
| mittelbar: Probe-Bibliothek `blf-api`, deren POM `blf-policy` zur Laufzeit mitbringt | ohne Prüfsummen bricht Gradle ab; mit eingetragenen Prüfsummen rot mit `blf-module`. Ausnahme siehe V-4 |
| `blf-api` als Import, ausgeschrieben und im Build in Testkit, Komposition und fremden Adaptern | alle rot |

### Verstoß in `make gates`

| Verstoß in einer Kopie | Ergebnis |
|---|---|
| `import java.net.URI` in `open-pep-domain` | Exit 2, `core-impurity` und `import-unlisted`; vorhandener Nachweis unverändert, keiner neu geschrieben |
| `open-pep-context-verifier` hängt von `open-pep-core` ab | Exit 2, `wrong-direction` und `shape-unlisted`; ebenso |

## Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | MEDIUM | Das zulässige `blf-api` wird rot, sobald seine Prüfsummen eingetragen sind. Gradle schreibt `<artifact name="blf-api-1.0.0.jar">`; die Suche liest daraus `blf-api-1` und meldet es als ausgeschlossen. Ohne diese Einträge bricht Gradle ab. Ein Adapter des BLF-Profils kann `make gates` so nicht bestehen, obwohl `spec/architecture.md` §2 ihm `blf-api` erlaubt. Das Beispiel „nutzt blf-api“ enthält keine Prüfsumme und bleibt deshalb grün. | `tools/repo/architecture.sh` · `blf-[a-z][a-z0-9-]*`; `tools/repo/architecture-fixtures.sh` |
| V-2 | LOW | Importe auf Adapter und Kompositionen erkennt das Gate nicht, solange deren Quellwurzel unter `resolution` fehlt; mit Wurzel ist der Import rot. Den Schutz trägt bis dahin allein die Build-Datei, und dort ist eine andere Schreibweise nur ein Hinweis. Probe: Driving Adapter mit `add("implementation", project(":adapters:driven:zwei"))` und Import daraus übersetzt, `make gates` endet mit 0. Der Satz in F-11 des Reviews, ein Import bliebe rot, gilt also nicht zwischen Adaptern. Heute gibt es keinen Adapter; die Sensor-Datei sollte die Wurzel als Pflicht nennen statt „für genaue Ziele“, oder das Gate sollte sie verlangen. | `harness/sensors/architecture-check.md` · „Die Regeln gelten ab der ersten Datei“; `.a-check.yml` · `roots` |
| V-3 | LOW | Adapter und Kompositionen dürfen das Testkit auch in Tests nicht einbinden: `testImplementation(project(":open-pep-testkit"))` ist rot. Das folgt der Schichttabelle wörtlich. Dieselbe Sicht nennt aber Adapterprojekt und Betreiber einer Komposition als Nutzer des Testkits, und [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--testkit) verlangt den Nachweis damit. Ebenso ist die BOM für eine Komposition gesperrt. Zu klären durch Architect oder Planner, bevor der erste Adapter entsteht. | `spec/architecture.md` §2; `.a-check.yml` · `edges` |
| V-4 | LOW | „Auch mittelbar“ gilt nur, solange die Prüfsummenliste keine Gruppe pauschal zulässt. Mit `<trust group="io.github.pt9912.openiam"/>` löst Gradle `blf-policy` mittelbar auf, und `make architecture-check` bleibt grün. Heute steht dort kein solcher Eintrag. | `tools/repo/architecture.sh` · „Gradle loest nur Abhaengigkeiten mit Pruefsumme auf“; `harness/sensors/architecture-check.md` |

## Plan gegen Code

- Geplant und nicht geliefert: nichts aus §3; offen sind nur die Closure-Punkte.
- Geliefert und nicht in §3 genannt: Pin, Abruf und Inventar-Zeile für a-check, MR-002, `AGENTS.md`, beide README (folgt
  aus dem Risiko zur Werkzeugwahl); gemeinsame Modulregeln in `build.gradle.kts`; `settings.gradle.kts` findet auch
  `build.gradle` und Module namens `build` oder `src` (folgt aus dem Review); eigenes Target
  `make architecture-fixtures`. Nichts davon geht über das Ziel hinaus.
- Abgrenzung eingehalten: kein Inhalt in Ports oder Kernmodell, kein Adapter, keine Komposition.
- [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md): Die beiden Architekturprüfungen der Fitness
  Function haben jetzt ein Target. Die Vertragsfälle des Testkits folgen in einer späteren Welle.
- Gate-Index, Sensor-Datei und Targets stimmen überein.

## Hinweise zum Ausgang der Risiken

| Risiko aus §6 | Was die Belege sagen |
|---|---|
| Wahl des Werkzeugs offen | entschieden: a-check 0.29.1, mit Pin, Prüfsumme und Zeile im Inventar. Vorschlag: entfallen, mit Begründung der Wahl in §7 |
| Leere Module täuschen Schutz vor | Die Negativbeispiele legen je Modul Typen an, und die Gegenprobe oben zeigt, dass sie an den Regeln hängen. Vorschlag: entfallen für die Framework-Module; für Adapter und Kompositionen bleibt V-2 |

## Offen vor der Closure

- Entscheidung zu V-1; V-2 bis V-4 beheben, als Grenze aufschreiben oder einem Slice zuweisen.
- Die LOW-Befunde F-11 bis F-15 der Nachprüfung im Review-Report.
- DoD-Häkchen, Closure-Notiz mit Lerneintrag, Ausgang beider Risiken.
- Beobachtungs-Register: Dieser Slice liefert weitere Belege für `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`.
- Commit auf `main` und `make gates` dort.

## Grenzen und Abweichungen

- Nicht geprüft: `make build-fetch` und `make build-checksums` gegen das Netz, `make -j` und `make -k`, andere
  Plattformen, echte Bibliotheken des BLF (Attrappen in einer lokalen Ablage), Veröffentlichung der BOM als POM.
- Die Befunde F-11 bis F-17 des Reviews sind nicht nachgestellt, außer wo V-2 sie berührt.
- Die Proben liefen in Kopien mit verlinkten Werkzeugen und der Gradle-Ablage des Repos, deren Cache sie mitbenutzten.

## Nachprüfung

**Gegenstand:** korrigierter Arbeitsstand, weiter über `2e9fb93`, Hash `0950a16733e2…28bbee8dfe`, berechnet vor diesem
Abschnitt. Der Text oben steht im Wortlaut der Erstprüfung; Zitate daraus können im korrigierten Stand fehlen.

**Gesamturteil: bestätigt.** Die drei Liefer-Punkte gelten auch nach dem Umbau von `tools/repo/architecture.sh`. V-1 und
V-2 sind behoben, V-4 teilweise; der offene Rest ist LOW (V-5, V-6) und betrifft erst Adapter oder eine geänderte
Prüfsummen-Konfiguration. Die Closure-Punkte bleiben offen.

### Ergebnis je Befund

| ID | Ergebnis | Eigene Probe am korrigierten Stand |
|---|---|---|
| V-1 | behoben | grün: `blf-api-1.0.0.jar`, `…-1.0.0-sources.jar`, `…-2.0.0-beta1.pom`, `…-1.0.0-RC1.module`, `…-0.1.0-SNAPSHOT.jar` und ein Name mit Zeitstempel. Rot: `blf-api-http`, auch als `blf-api-http-1.0.0.jar`, `blf-api2`, `blf-api-testkit`, `blf-core`, `blf-policy-1.0.0.jar`, `blf-decision-2.0.0-beta1.pom` |
| V-2 | behoben für `src/main/kotlin`, Rest siehe V-5 | fehlende Wurzel in Adapter und Komposition: rot mit `root-missing`. Mit Wurzel ist der Import zwischen Adaptern in acht verschiedenen Schreibweisen der Abhängigkeit rot mit `lateral-adapter` |
| V-3 | teilweise entschieden | Komposition mit BOM: grün; Adapter und `open-pep-core` mit BOM: rot. Testkit in Tests von Adaptern bleibt rot, bewusst offen als Frage an den Auftraggeber. Im Repo steht diese Frage noch nirgends; sie gehört in §6 oder §7 des Plans |
| V-4 | teilweise behoben, Rest siehe V-6 | `<trust group=…>`: rot mit `trusted-group` |
| F-11 | behoben, übrige Umwege als Grenze beschrieben | `add(`, `add (`, `dependencies.add`, auch mit Zeilenumbruch, und `apply(from = …)`: rot mit `unjudged`. `project(variable)`, `projects.…` oder `apply { from(…) }` bleiben grün; das deckt Grenze 4 |
| F-12 | behoben | Leerzeichen im Dateinamen und Bytereihenfolge-Marke, mit und ohne `package`: rot |
| F-13 | behoben | Zeile auskommentiert mit `//`, `/* … */` in einer und über mehrere Zeilen: jeweils rot mit `bom-missing`. Folge siehe V-7 |
| F-14 | behoben | Java und Kotlin unter `build/` von Framework-Modul, Adapter und Komposition: grün; Pakete namens `build` und ein Adapter namens `build`: weiter rot. `make architecture-check` direkt nach `make gates`: grün |
| F-15 | behoben | §8 nennt ein Negativbeispiel je Regel und die Gegenprobe als einmalig; das trifft zu |
| F-16 | behoben | Arbeitsbaum unter `.claude/worktrees/` mit Kotlin-, Java- und Groovy-Dateien: grün |
| F-17 | überwiegend als Grenze beschrieben | `import /*` in einem Kommentar: rot, wie Grenze 6 sagt. Auch `import a; import b` in einer mehrzeiligen Zeichenkette ist rot; das nennt die Grenze nicht. Sichere Richtung, keine Aktion nötig |

### Umbau

| Probe | Ergebnis |
|---|---|
| 54 verbotene Paare, Quellwurzeln der Adapter eingetragen | als Abhängigkeit im Build 54 rot, als Import 54 rot (Erstprüfung: 45) |
| 20 erlaubte Paare | als Import alle grün; im Build wie in der Erstprüfung |
| `blf-policy` und `blf-decision`: zwölf Module in drei Konfigurationen, BLF-Adapter, Katalog, `settings.gradle.kts`, Build-Datei der Wurzel, `buildSrc`, Prüfsummenliste, Build-Datei mit ungültigem UTF-8 | alle rot |
| elf Importe, ein ausgeschriebener Name und ein Alias je Modul in Kern, Ports, Anwendungsschicht und Kontextprüfung | alle rot |
| erlaubte Formen: gewöhnliche Build-Datei eines Adapters, Testquellen, BLF-Adapter mit `blf-api` | grün |
| `make gates` an einer unveränderten Kopie | Exit 0; `make architecture-fixtures` 185 Fälle, 0 Fehler |
| 16 einzelne Abschwächungen der neuen und umgebauten Regeln | 15 machen die Negativbeispiele rot. Grün bleibt nur der Teil `dependencies.` von `unjudged`: Sein Beispiel enthält auch `add(` |

### Aussagen

Sensor-Datei, Skriptkopf und §8 des Plans treffen zu, mit zwei Ausnahmen: „Jede Quellwurzel steht unter `resolution`“
(V-5) und „keine Gruppe ist von der Prüfsumme ausgenommen“ (V-6) gehen zu weit.

### Neue Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-5 | LOW | `root-missing` sieht nur `src/main/kotlin`; Kotlin übersetzt `.kt` auch unter `src/main/java`. Probe: ein Driven Adapter mit Quelltext dort, ein Driving Adapter mit Import daraus und `implementation(project(ziel))` mit `ziel` als Variable: beide übersetzen, `make gates` endet mit 0, es bleibt ein Hinweis. In der üblichen Schreibweise der Abhängigkeit wäre es rot. Naheliegend: `.kt` außerhalb von `src/main/kotlin` und `src/test` melden. | `tools/repo/architecture.sh` · `adapters/*/*/src/main/kotlin`; `harness/sensors/architecture-check.md` · „Jede Quellwurzel“ |
| V-6 | LOW | Eine Gruppe lässt sich auch über einen Signaturschlüssel pauschal zulassen. Probe mit `verify-signatures` und `<trusted-key id=… group="io.github.pt9912.openiam"/>`: Gradle löst `blf-policy` mittelbar ohne Prüfsumme auf, `make architecture-check` bleibt grün. Die Suche kennt nur `<trust` mit Leerzeichen oder `>` dahinter; auch ein Zeilenumbruch danach entgeht ihr. Heute steht nichts davon in der Datei. | `tools/repo/architecture.sh` · `'<trust[ >]'` |
| V-7 | INFO | Ein harmloser einzeiliger Kommentar `/* … */` in `open-pep-bom/build.gradle.kts` lässt `bom-missing` alle folgenden Module als fehlend melden, weil `sed` das Ende erst ab der nächsten Zeile sucht. Sichere Richtung, irreführende Meldung. | `tools/repo/architecture.sh` · `sed '/\/\*/,/\*\//d'` |
| V-8 | INFO | Enthält eine Datei ein NUL-Zeichen, behandelt `grep` sie als binär und die eigenen Textregeln melden nichts; `import/* */java.net.http.HttpClient` blieb so grün. Ob Kotlin eine solche Datei übersetzt, ist nicht geprüft. `grep -a` schlösse den Fall. | `tools/repo/architecture.sh` · `melde`, `blf-module` |

### Grenzen der Nachprüfung

- Die Proben liefen wie in der Erstprüfung in Kopien mit verlinkten Werkzeugen und mitbenutzter Gradle-Ablage; `blf-api`
  und `blf-policy` waren Attrappen mit einem eigens erzeugten Probe-Schlüssel.
- Nicht erneut geprüft: die Abschwächungen der unveränderten Regeln in `.a-check.yml`, Abrufe aus dem Netz, `make -j`.

## Zweite Nachprüfung

**Gegenstand:** Arbeitsstand über `2e9fb93`, Hash `5b95c1b6…da951c0`, vor diesem Abschnitt berechnet. Geprüft sind
allein V-3, V-5 bis V-8 und der Rest von F-17. Der Gate-Nachweis im Repo nennt denselben Hash; ein eigener Gradle-Lauf
war nicht nötig.

**Gesamturteil: bestätigt.** V-3 ist entschieden und umgesetzt, V-5 bis V-8 und der Rest von F-17 sind behoben. Neu sind
ein LOW- und zwei INFO-Befunde; keiner blockiert. Die Closure-Punkte bleiben offen.

| Gegenstand | Ergebnis | Eigene Probe |
|---|---|---|
| V-3, erlaubt | erfüllt | `testImplementation(project(":open-pep-testkit"))` samt Import in `src/test` in Driving Adapter, Driven Adapter und Komposition: grün |
| V-3, Build | erfüllt | `implementation`, `api`, `runtimeOnly`, `compileOnly`, `compileOnlyApi`, `testRuntimeOnly`, `testFixturesImplementation`, `testFixtures(…)`, mehrzeilig, als Koordinate und neben einer erlaubten Zeile: je Modul rot mit `testkit-leak` |
| V-3, Quelltext | erfüllt bis auf V-9 | Import, mit Sternchen, mit Alias, ausgeschrieben, über zwei Zeilen und aus gleichnamigem Paket in `src/main`, Import in `src/testFixtures`: rot |
| V-3, Framework-Module | erfüllt | `testImplementation` des Testkits in Kern, beiden Ports, Anwendungsschicht, Kontextprüfung und BOM: rot |
| V-5 | behoben | `.kt` unter `src/main/java`, `src/test/java` oder direkt unter `src`: rot mit `unjudged`; `src/test/kotlin` und `src/integrationTest/kotlin`: grün |
| V-6 | behoben | `<trust …>`, auch mit Zeilenumbruch, `<trusted-key …>` und eingeschaltete Signaturprüfung: rot. Gewöhnlicher Eintrag, auch mit `trust` im Namen: grün |
| V-7 | behoben | Kommentar oben, mehrzeilig oder am Zeilenende: grün; auskommentiertes Modul: rot |
| V-8 | behoben | NUL-Zeichen vor `import/* */…` und vor `blf-policy`: rot; Rest siehe V-11 |
| F-17, Rest | behoben | Grenze 6 nennt jetzt auch zwei Importe in einer Zeile |
| gewöhnliche Dateien | grün | Adapter mit Ports, Produkt, Testkit in Tests, Blockkommentar und `tasks.test { … }`; Ausnahmen siehe V-10 |
| `make architecture-fixtures` | grün | 196 Fälle, 0 Fehler |

Skriptkopf und Sensor-Datei stimmen mit dem Verhalten überein, bis auf die in V-9 und V-10 genannten Stellen.

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-9 | LOW | In Adaptern und Kompositionen ist ein Import des Testkits mit Backticks in `src/main` grün, etwa ``import io.github.pt9912.openpep.`testkit`.Typ``: `forbidden_constructs` vergleicht Text, und die Kante ist jetzt erlaubt. Übersetzbar wird das nur, wenn die Build-Datei das Testkit auf einem Umweg in den ausgelieferten Code holt. Ein solcher ist `extendsFrom(configurations.testImplementation.get())`, ebenfalls grün und durch Grenze 4 gedeckt. | `.a-check.yml` · `forbidden_constructs`; `harness/sensors/architecture-check.md` · „allein in Tests“ |
| V-10 | INFO | `testkit-leak` weist auch erlaubte Nutzung in gewöhnlicher Schreibweise ab: mit Kommentar hinter dem Aufruf oder als `dependencies { testImplementation(…) }` in einer Zeile. Ein Import des Testkits in `src/integrationTest` ist ebenfalls rot. Sichere Richtung; der Skriptkopf nennt „je Zeile ein Aufruf“, die Sensor-Datei nichts davon. | `tools/repo/architecture.sh` · `testkit-leak`; `harness/sensors/architecture-check.md` Grenze 3 |
| V-11 | INFO | Die Suche zu `testkit-leak` läuft ohne `grep -a`: Mit einem NUL-Zeichen in der Build-Datei blieb `implementation(project(":open-pep-testkit"))` grün. | `tools/repo/architecture.sh` · `grep -n 'open-pep-testkit'` |
