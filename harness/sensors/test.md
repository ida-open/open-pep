# `make test` — übersetzt und testet alle Module

## Vertrag

Rot heißt: Ein Modul übersetzt nicht, ein Test scheitert oder wird übersprungen, in einem Modul mit Testquellen findet
Gradle keinen Test, ein Verzeichnis mit `build.gradle.kts` ist nicht eingebunden, oder die Prüfsumme einer Abhängigkeit
passt nicht. Jeder Lauf führt die Tests aus; ein früheres Ergebnis zählt nicht. Die Regeln stehen für alle Module in
`build.gradle.kts` und `settings.gradle.kts` im Wurzelverzeichnis.

Bindung: [LH-RB-05](../../spec/lastenheft.md#lh-rb-05--plattform) und
[LH-QA-09](../../spec/lastenheft.md#lh-qa-09--umgebungs-zusage). Der Lauf setzt `make environment-check` voraus.

## Grenze — was das Grün nicht abdeckt

1. **Eine Version.** Geprüft ist ein JDK und eine Kotlin-Version, nicht die Matrix aus LH-RB-05.
2. **Herkunft der Prüfsummen.** Die Werte in `gradle/verification-metadata.xml` stammen vom ersten Abruf. Sie halten
   spätere Änderungen fest und belegen nicht die Herkunft vom Hersteller.
3. **JDK und Gradle-Distribution.** Ihre Prüfsummen prüft allein der Abruf; was danach in `.harness/state/` verändert
   wird, bemerkt der Lauf nicht. Bibliotheken und Wrapper-JAR prüft jeder Lauf.
4. **Netz.** Gradle holt nichts nach; die Tests selbst sind nicht vom Netz getrennt.
5. **Plattform.** Das gepinnte JDK gilt für Linux auf x86_64.
6. **Modul ohne Testquellen.** Es wird übersetzt und ist grün; dass Tests fehlen, meldet der Lauf nicht.
7. **Abdeckung und Lint** prüft der Lauf nicht; die Architekturregeln hält
   [`make architecture-check`](architecture-check.md).

## Ausgänge von `tools/repo/gradle.sh`

`make` meldet jeden Ausgang ungleich 0 selbst mit Exit 2.

| Exit | Bedeutung |
|---|---|
| 0 | alle Module übersetzt, alle Tests bestanden |
| 1 | Befund von Gradle: Übersetzung, Test, nicht eingebundenes Modul oder Prüfsumme; auch eine fehlende Bibliothek (`No cached version … available for offline mode` oder `Plugin … was not found`), dann hilft `make build-fetch` |
| 2 | kein Urteil: JDK oder Gradle fehlt, Wrapper verändert, oder Inventar und Pin nennen verschiedene Versionen |

## Sperren

- **JDK, Gradle oder Bibliotheken fehlen** — in einem frischen Klon der Normalfall → `make build-fetch`
  (braucht Netz, `curl` und `tar`).
- **Neue oder geänderte Abhängigkeit** → `make build-checksums` (braucht Netz), danach den Diff der Prüfsummen prüfen.
