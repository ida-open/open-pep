# Review-Report: slice-003-laufzeitmatrix — 2027-01-01

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen, Hard Rules und Konventionen.

**Gegenstand:** uncommitteter Arbeitsstand über `6351c47`, einschließlich der neuen Datei `tools/repo/bin/jdk25`. Die
Auswertung in `tools/repo/gradle.sh` wurde während des Laufs geändert. Stand nach `tools/harness/working-tree-hash.sh`:
erste Fassung `342aaf771c80…ee240615e`, geänderte Fassung `840a2501c3f7…4c5d2b390`, berechnet vor dem Anlegen dieses
Reports. Das Verdikt gilt für die geänderte Fassung.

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

**Eingangs-Kontext:** Plan von `slice-003`, Roadmap, LH-RB-05, LH-QA-09, `SPEC-014`, MR-002, `AGENTS.md` §3, die Reviews
zu `slice-002` und `slice-006`, die Beobachtung `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`.

**Einschränkungen des Laufs:** Alle Proben liefen in Kopien mit verlinkten Werkzeugen. Die geänderte Auswertung ist mit
einem künstlichen `gradlew` geprüft, nicht mit einem echten Gradle-Lauf. `make build-fetch`, `make build-checksums` und
`make gates` liefen nicht; die ersten beiden sind nur gelesen. Die DoD prüft der Verifier.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, behoben | Erste Fassung: Meldet ein Modul dieselbe Kombination zweimal, scheitert die Summe an einem Syntaxfehler, die Schleife bricht ab und das Skript endet mit 0. Szenario: Die Kotlin-Angabe wird übergangen, beide Läufe laufen mit 2.5.0, `make test` ist ohne eine Zeile `Matrix:` grün. Die geänderte Fassung zählt je Lauf und verlangt genau ein Ergebnis; der Fall ist dort rot. | LH-RB-05, LH-QA-09 | `tools/repo/gradle.sh` · erste Fassung „summe=$((summe + ${anzahl:-0}))“ | ja — `make test` ohne die Zeile `version("kotlin", it)` | Gate grün trotz abgebrochener Auswertung |
| F-2 | LOW | Die Matrix erfasst nur Module mit dem Kotlin-Plugin, die Modulliste nur `*.kt`. Ein eingebundenes Modul mit `java-library` und Java-Tests wird weder übersetzt noch getestet noch genannt; im Stand `6351c47` war ein solches Modul mit scheiterndem Test rot. Vertrag und Grenze nennen das nicht. In `make gates` weist `make architecture-check` Java-Quellen ab, deshalb nicht MEDIUM. | Maintainability, LH-RB-05 | `harness/sensors/test.md` · „Ein Modul übersetzt nicht, ein Test scheitert“; `build.gradle.kts` · `tasks.register("matrix")` | ja — `make test` mit Java-Modul | Gate-Vertrag sagt mehr zu als das Gate prüft |
| F-3 | LOW | Scheitert ein Gradle-Lauf, endet das Skript sofort: Es erscheint keine Zeile `Matrix:`, und die übrigen Kombinationen bleiben ungenannt. Die Sensor-Datei sagt die Zeilen ohne Einschränkung zu. | Maintainability | `harness/sensors/test.md` · „Am Ende steht je Kombination eine Zeile“ | ja — `make test` mit scheiterndem Test | Ausgang falsch beschrieben |
| F-4 | LOW | Zwei Kommentare treffen nicht mehr zu. Der Skriptkopf kennt außer 2 nur den Exit-Code von Gradle; die Auswertung endet selbst mit 1. `gradle.properties` nennt ein einziges JDK zum Übersetzen und Testen; übergeben werden zwei. | `AGENTS.md` §3.7 | `tools/repo/gradle.sh` · „sonst der Exit-Code von Gradle“; `gradle.properties` · „allein mit dem JDK, das tools/repo/gradle.sh uebergibt“ | nein | Kommentar nennt falsche Kopplung |
| F-5 | LOW | Der Kommentar begründet das eigene Ausgabeverzeichnis im Konjunktiv über die verworfene Alternative. Der Skill führt das Muster unter HIGH; ein Versagen lässt sich daraus nicht erzählen, und ohne Szenario meldet er kein HIGH. | `AGENTS.md` §3.7 | `build.gradle.kts` · „sonst uebersetzte jeder Lauf alles neu“ | nein | Kommentar trägt keine der Kommentar-Klassen |
| F-6 | INFO | Ob ein Projekt mit der vorherigen Kotlin-Version das ausgelieferte Artefakt nutzen kann, prüft der Lauf nicht; die Grenze sagt das. Der Plan legt den Kompatibilitätsnachweis in wave-007, deren Roadmap-Zeile LH-RB-05 nicht nennt. Zuständig: Planner. | LH-RB-05 | `docs/plan/planning/in-progress/roadmap.md` · „Release-Gates mit SBOM und Lizenzprüfung“ | nein | Folgepflicht ohne Träger |

## Entscheidung „ein Artefakt vom kleineren JDK“

Mit LH-RB-05 vereinbar. Die Vorgabe verlangt, dass ein Release beide JDKs unterstützt, nicht, dass beide übersetzen; der
Test derselben Klassen auf beiden ist der passende Beleg. Dass das größere JDK nicht übersetzt, steht in der Grenze. Der
Plan spricht in §1 von „Build und Tests“ gegen beide JDKs; die Abweichung gehört in die Closure-Notiz.

## Belegte Gegenproben

| Probe in der Kopie | Ergebnis |
|---|---|
| Kotlin-Angabe übergangen, erste Fassung, echter Gradle-Lauf | Exit 0 mit Syntaxfehler, keine Zeile `Matrix:`; beide Läufe meldeten 2.5.0 (F-1) |
| derselbe Fall, geänderte Fassung, künstliches `gradlew` | Exit 1, 4 von 8 Ergebnissen |
| geänderte Fassung: vollständige Meldungen | Exit 0, vier Zeilen `Matrix:` |
| geänderte Fassung: ein Ergebnis fehlt, 0 Tests, doppelte Zeilen, zweimal dasselbe JDK, keine Testquellen | jeweils Exit 1 |
| geänderte Fassung: zweiter Gradle-Lauf scheitert | Exit 1, keine Zeile `Matrix:` (F-3) |
| Auswertung der ersten Fassung mit Modulen unter `modules/`, `adapters/driven/` und `compositions/` | Orte richtig auf Projektpfade abgebildet; fehlende Komposition rot. Dieser Teil ist in der geänderten Fassung gleich |
| eingerückte Ergebniszeilen, wie Gradle Testausgaben schreibt | zählen nicht |
| Modul mit `java-library` und scheiterndem Java-Test, Stand `6351c47`, echter Gradle-Lauf | rot |
| Java-Test in einer Komposition, `architecture.sh check` | rot mit `java-source` |
| Modul ohne Kotlin-Plugin im neuen Stand | aus dem Code gelesen; der Versuch scheiterte an einem Fehler der Probe |

**Prüfsummen.** `gradle/verification-metadata.xml` ist rein ergänzt: 112 Einträge unverändert, 61 neu. 60 der neuen
Summen gleichen den Dateien auf Maven Central; das Plugin-POM von Kotlin 2.5.0 weicht dort ab und gleicht der Datei im
Gradle-Plugin-Portal, der ersten Quelle in `settings.gradle.kts`.

**JDK.** Adresse und Prüfsumme von JDK 25.0.5.1 gleichen den Angaben von `api.adoptium.net`, ebenso die von 21.0.13.1.
Adoptium nennt 21 und 25 als die jüngsten LTS. Auf Maven Central ist 2.5.0 die neueste stabile Kotlin-Version und 2.4.21
die neueste von 2.4.

**Abruf.** Laut Code rufen `fetch` und `checksums` Gradle je Kotlin-Version einmal auf, jeweils für beide Test-Tasks;
scheitert der erste Aufruf, endet das Skript rot. `tools-fetch.sh` legt jede Zeile der Pin-Datei ab, also auch JDK 25.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/` | geprüft, außer F-1 und F-4 ohne Befund |
| `build.gradle.kts`, `settings.gradle.kts` | geprüft, außer F-2 und F-5 ohne Befund; weichen JDK oder Kotlin-Standardbibliothek vom Soll ab, scheitert der Task |
| `gradle/` | geprüft, ohne Befund |
| `harness/README.md`, `harness/sensors/` | geprüft, außer F-2 und F-3 ohne Befund |
| `tools/harness/environment-inventory.txt`, `repo.mk` | geprüft, ohne Befund; MR-002 eingehalten, fehlendes JDK ergibt Exit 2 |
| `README.md`, `README.de.md` | geprüft, ohne Befund |
| Suppression, Gate-Lockerung, Geheimnisse, interne Adressen | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1, behoben |
| LOW | 4 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Gate grün trotz abgebrochener Auswertung · Gate-Vertrag sagt mehr zu als das Gate
prüft · Ausgang falsch beschrieben · Kommentar nennt falsche Kopplung · Kommentar trägt keine der Kommentar-Klassen ·
Folgepflicht ohne Träger

## Verdikt

**Merge-blockierend:** nein für die geänderte Fassung; die erste war es wegen F-1.

**Übergabe:** F-2 bis F-5 gehen an den Implementer zur Annahme oder Begründung, F-6 an den Planner, die Klassen in die
Closure von `slice-003`. Der Report ersetzt keine Verifikation; offen ist dort ein echter Lauf von `make gates` mit der
geänderten Auswertung.
