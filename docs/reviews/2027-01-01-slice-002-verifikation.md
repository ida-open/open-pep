# Verifikationsbericht: slice-002-build-fuer-kotlin-jvm — 2027-01-01

**Art:** Verifikation gegen DoD, Plan, LH-RB-05, LH-QA-09,
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md), MR-002 und `AGENTS.md` §3; kein Review.

**Rolle:** Verifier, Claude (claude-opus-5-6), eigener Kontext. **Datum:** 2027-01-01.

**Regelwerk:** `v7.2.0` · `regelwerk/modul-11-verification.md`.

| Prüfung | Gegenstand | Ergebnis |
|---|---|---|
| Erstprüfung | Commit `a4d6a60` | nicht bestätigt |
| Nachprüfung | uncommittete Korrekturen über `0efe7a3`, Stand nach `tools/harness/working-tree-hash.sh`: `88f6f445a77b…7d8a35ea`, berechnet vor dem Anlegen dieses Berichts | bestätigt |

## Gesamturteil

**Bestätigt** für die drei Liefer-Punkte am Stand der Nachprüfung. V-1 bis V-5 sind behoben; offen ist ein Hinweis
(V-6), der nicht blockiert. Die Closure-Punkte sind noch nicht erledigt und hier nicht bestätigt: Beleg und
Closure-Notiz in §7, Beobachtungs-Register, Ausgang der Risiken.

## Erstprüfung (`a4d6a60`)

### Liefer-Punkte

| DoD-Punkt | Ergebnis | Eigener Beleg |
|---|---|---|
| Build und Tests in `make gates`, scheiternder Test macht rot | erfüllt; Beleg in §7 folgt mit der Closure | `make gates` im Repo: Exit 0, 16,9 s, `:open-pep-domain:test` ausgeführt. Falsche Erwartung in `AccessIdTest`: `AssertionFailedError at AccessIdTest.kt:12`, „4 tests completed, 1 failed“, `make gates` Exit 2, kein Gate-Nachweis |
| JDK und Build-Werkzeug mit Soll im Inventar, Abweichung macht `make environment-check` rot | erfüllt | Soll JDK 21.0.12: `Ist: 21.0.13.1`; Soll Gradle 9.9.2: `Ist: 9.9.3`; untergeschobenes JDK: `Ist: 21.0.9`; fehlendes JDK oder nur geänderter Pin: `Ist: unlesbar`; jeweils rot |
| Versionen und Prüfsummen festgelegt und beim Bauen geprüft | erfüllt, Grenze siehe V-4 | geänderte Prüfsumme von `gson` und `junit-jupiter-api` sowie gelöschter Eintrag: „Dependency verification failed“; verändertes Wrapper-JAR: Exit 2; falsche Summe von JDK oder Gradle-Distribution: Abruf bricht ab |

`make gates` ist grün, der Review-Report liegt vor, das neue Gate steht in `harness/README.md` §Sensors.

### Befunde des Reviews

| ID | Ergebnis an `a4d6a60` | Eigene Probe |
|---|---|---|
| F-1 | teilweise behoben, siehe V-1 | rot bei `@Disabled` an Klasse, `@Test` und `@Nested`, bei Assumption im Test und in `@BeforeAll`, bei einer Klasse ohne Tests; grün bei `@Disabled` an `@ParameterizedTest` und `@TestFactory` |
| F-2 | behoben, mit neuem Fehler V-2 | nicht eingebundenes Modul macht `make gates` rot |
| F-3 | behoben | zweites Modul ohne eigene Test-Einstellung: der zweite Lauf führt den Test aus und wird rot |
| F-4 | weitgehend behoben, siehe V-3 | nur JUnit fehlt: Exit 1 mit der dokumentierten Meldung |
| F-5 | behoben | Kommentar vor `jdk21` und `gradle` nennt Pin-Stellen und Abgleich richtig |

### Neue Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | MEDIUM | Ein abgeschalteter Test, den Gradle als Suite meldet (`@ParameterizedTest`, `@TestFactory`), blieb grün; zugesagt war Rot. | `build.gradle.kts`, `harness/sensors/test.md` |
| V-2 | LOW | Ein korrekt eingebundenes geschachteltes Modul (`adapters:http`) galt als nicht eingebunden und brach den Lauf ab. | `settings.gradle.kts` |
| V-3 | LOW | Fehlen alle Bibliotheken, lautet die Meldung anders als dokumentiert. | `harness/sensors/test.md` |
| V-4 | LOW | Die Prüfsummen von JDK und Gradle-Distribution prüft nur der Abruf; die Sensor-Datei nannte das nicht. | `harness/sensors/test.md` |
| V-5 | LOW | Der Netzbedarf von `make build-fetch` fehlte in beiden Sensor-Dateien. | `harness/sensors/test.md`, `harness/sensors/environment-check.md` |

## Nachprüfung

| ID | Ergebnis | Eigene Probe am korrigierten Stand |
|---|---|---|
| V-1 | behoben | `@Disabled` an `@ParameterizedTest` und `@TestFactory` und an einer Klasse mit `@RepeatedTest`: jeweils rot mit Namen des Tests. Aktive Testfabrik und `@RepeatedTest`: grün |
| V-2 | behoben | eingebundenes `adapters:http` baut, sein Test läuft; `adapters/zwei` daneben ohne `include`: rot, nur dieses wird genannt |
| V-3 | behoben | leerer Bibliotheks-Cache: Exit 1, `Plugin … was not found`, wie dokumentiert |
| V-4 | behoben | Aussage zutreffend: geänderte `distributionSha256Sum` bleibt bei vorhandener Ablage grün; ein nach grünem Lauf verändertes JUnit-JAR im Cache macht den nächsten Lauf rot; Wrapper-JAR siehe Erstprüfung |
| V-5 | behoben | beide Sperren nennen Netz, `curl` und `tar`; das entspricht `tools/repo/tools-fetch.sh` |

**Nichts Neues gebrochen:** `make gates` am unveränderten Bestand grün; der Probelauf mit `--test-dry-run`, den
`make build-fetch` nutzt, grün (offline aufgerufen).

**V-6, INFO:** `harness/sensors/test.md` Grenze 3 sagt, eine Veränderung von JDK oder Gradle in `.harness/state/`
bemerke der Lauf nicht. Meldet das veränderte Werkzeug eine andere Version, wird der vorausgesetzte
`make environment-check` rot. Genauer wäre: „was danach ohne Änderung der gemeldeten Version verändert wird“. Keine
Aktion nötig; die heutige Fassung sagt zu wenig zu, nicht zu viel.

## Plan gegen Code

- Geplant und nicht geliefert: nichts außer den Closure-Punkten.
- Geliefert und nicht im Plan: `.gitignore`, `make build-checksums`, die Regel gegen übersprungene Tests und die Prüfung
  auf nicht eingebundene Module; begründet durch Ziel oder Review.
- [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md): kein Produkt, Protokoll oder Framework im Kern.
  Die Architekturprüfungen „mit dem ersten Code“ trägt `slice-004`; die Closure-Notiz sollte das nennen.
- MR-002 und `AGENTS.md` §3: kein Verstoß gefunden.

## Hinweise zum Ausgang der Risiken

| Risiko aus §6 | Was die Belege sagen |
|---|---|
| `ai-harness-init` verliert eigene Zeilen | In einer Kopie bestätigt (v0.13.0): Ein Lauf entfernt `jdk21`, `gradle` und ihre Kommentarzeilen. `make environment-check` allein bleibt grün (5/5), `make gates` wird rot, weil `tools/repo/gradle.sh` die Zeilen verlangt. `add-lang kotlin` ersetzt die Zeile `gradle`; auch das wird rot. Im Repo nicht eingetreten; Vorschlag: weiter offen, Abgleich nach MR-002 |
| Der erste Build braucht Netz | eingetreten; Abruf und Gate sind getrennt, die Grenze steht in den Sensor-Dateien |
| `make gates` wird langsamer | eingetreten: 16,9 s mit warmem Stand, davon etwa 14 s Gradle und 2,1 s `make environment-check` |

## Grenzen und Abweichungen

- Nicht geprüft: `make build-fetch` und `make build-checksums` gegen das Netz (Vorgabe des Auftrags; die Prüfung beim
  Abruf lief mit lokalen Archiven), Herkunft der Prüfsummen beim Hersteller, `make -j`, andere Plattformen.
- Die Proben liefen in Kopien mit verlinkten Werkzeugen und der Gradle-Ablage des Repos, deren Cache sie mitbenutzten.
- Während der Erstprüfung kam `0efe7a3` auf `main` hinzu; einzelne Kopien können diesen Stand tragen. Er ändert keine
  Datei dieses Slice.
- **Regelabweichung:** Eine Probe der Erstprüfung (gelöschter Eintrag in `gradle/verification-metadata.xml`) rief
  `python3 -I` ohne die vorgeschriebene Speichergrenze über `systemd-run` auf. Sie blieb ohne Folgen; der spätere
  Aufruf hielt die Regel ein.
