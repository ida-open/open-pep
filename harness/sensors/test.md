# `make test` — testet alle Module in jeder Kombination der Laufzeitmatrix

## Vertrag

Rot heißt: Ein Modul übersetzt nicht, ein Test scheitert oder wird übersprungen, in einem Modul mit Testquellen findet
Gradle keinen Test, ein Verzeichnis mit `build.gradle.kts` ist nicht eingebunden, oder die Prüfsumme einer Abhängigkeit
passt nicht. Rot ist auch ein Modul mit Testquellen, das für eine Kombination der Matrix keinen Test meldet. Jeder Lauf
führt die Tests aus; ein früheres Ergebnis zählt nicht. Die Regeln stehen für alle Module in `build.gradle.kts`,
`settings.gradle.kts` und `tools/repo/gradle.sh`.

Bindung: [LH-RB-05](../../spec/lastenheft.md#lh-rb-05--plattform) und
[LH-QA-09](../../spec/lastenheft.md#lh-qa-09--umgebungs-zusage). Der Lauf setzt `make environment-check` voraus.

## Laufzeitmatrix

Die Matrix hat vier Kombinationen: zwei JDK-LTS-Versionen mal zwei Kotlin-Minor-Versionen. Jede Kotlin-Version übersetzt
alle Module mit dem kleineren JDK, und dieselben Klassen laufen in den Tests auf beiden JDKs. Am Ende steht je
Kombination eine Zeile `Matrix: JDK …, Kotlin …: … Tests in … von … Modulen`. Im grünen Lauf sind das die Version, die
das gestartete JDK von sich meldet, und die Kotlin-Standardbibliothek im Klassenpfad der Tests; weicht eine vom Soll ab,
ist der Lauf rot. Auch nach einem Befund laufen die übrigen Kombinationen weiter; die Zeile nennt dann die verlangten
Versionen, und jedes Modul ohne Ergebnis steht einzeln da.

Ein Modul mit Tests braucht deshalb die Kotlin-Standardbibliothek im Klassenpfad; ein reines Java-Modul ohne sie ist
rot.

Die Versionen stehen je einmal: die JDKs in `tools/repo/tool-pins.txt`, Kotlin in `gradle/libs.versions.toml`. Das
Umgebungs-Inventar nennt für die JDKs das Soll; weicht es ab, gibt es kein Urteil.

## Grenze — was das Grün nicht abdeckt

1. **Aktualität der Matrix.** Ob die Versionen noch die zwei jüngsten sind, prüft niemand; ein neues JDK-LTS oder eine
   neue Kotlin-Minor-Version trägt ein Mensch ein. Dass das größere JDK auch übersetzt und dass ein Projekt mit der
   vorherigen Kotlin-Version das ausgelieferte Artefakt nutzen kann, prüft der Lauf nicht.
2. **Herkunft der Prüfsummen.** Die Werte in `gradle/verification-metadata.xml` stammen vom ersten Abruf. Sie halten
   spätere Änderungen fest und belegen nicht die Herkunft vom Hersteller.
3. **JDK und Gradle-Distribution.** Ihre Prüfsummen prüft allein der Abruf; was danach in `.harness/state/` verändert
   wird, bemerkt der Lauf nicht. Bibliotheken und Wrapper-JAR prüft jeder Lauf.
4. **Netz.** Gradle holt nichts nach; die Tests selbst sind nicht vom Netz getrennt.
5. **Plattform.** Die gepinnten JDKs gelten für Linux auf x86_64.
6. **Modul ohne Testquellen.** Es wird übersetzt und ist grün; dass Tests fehlen, meldet der Lauf nicht.
7. **Abdeckung und Lint** prüft der Lauf nicht; die Architekturregeln hält
   [`make architecture-check`](architecture-check.md).

## Ausgänge von `tools/repo/gradle.sh`

`make` meldet jeden Ausgang ungleich 0 selbst mit Exit 2.

| Exit | Bedeutung |
|---|---|
| 0 | alle Module übersetzt, alle Tests in jeder Kombination bestanden |
| 1 | Befund von Gradle: Übersetzung, Test, nicht eingebundenes Modul oder Prüfsumme; Kombination ohne Test; auch eine fehlende Bibliothek (`No cached version … available for offline mode` oder `Plugin … was not found`), dann hilft `make build-fetch` |
| 2 | kein Urteil: ein JDK oder Gradle fehlt, die Matrix hat nicht zwei JDKs und zwei Kotlin-Minor-Versionen, Wrapper verändert, oder Inventar und Pin nennen verschiedene Versionen |

## Sperren

- **JDK, Gradle oder Bibliotheken fehlen** — in einem frischen Klon der Normalfall → `make build-fetch`
  (braucht Netz, `curl` und `tar`).
- **Neue oder geänderte Abhängigkeit** → `make build-checksums` (braucht Netz), danach den Diff der Prüfsummen prüfen.
