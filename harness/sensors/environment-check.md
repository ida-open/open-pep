# `make environment-check` — prüft, ob die Umgebung die deklarierte ist

## Vertrag

Rot heißt: Die Umgebung trägt die Umgebungs-Zusage nicht — ein Werkzeug des
Inventars fehlt, weicht vom Soll ab oder hat die Fähigkeit nicht, die ein Skript
braucht. Ein **Umgebungs-Befund**, kein Befund über den Code. Der Check läuft als
**erster** in `make gates`.

Festlegung: `SPEC-014` in
[`spec/specification.md` §7](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) —
welche Prüfformen, wie verglichen wird, was rot ist und was Warnung. Bindung
der Anforderung: [LH-QA-09](../../spec/lastenheft.md#lh-qa-09--umgebungs-zusage);
dieser Check ist ihre Messmethode. Hard Rule dazu:
[`AGENTS.md` §3.1](../../AGENTS.md#31-umgebung-ist-gepinnt).

## Inventar und Soll

**Inventar:** `tools/harness/environment-inventory.txt` — je Eintrag Werkzeug ·
Prüfform · Pflichtgrad · Soll · Kontext · Grund.

**Woher das Soll kommt:** *Mischform*, deklariert in [MR-002](../conventions.md#mr-002). JDK und Gradle sind aus ihrer
Pin-Stelle abgeleitet; `make test` hält Inventar und Pin gegeneinander. Für alle übrigen trägt das Inventar den Wert.

**JDK und Gradle** meldet das gepinnte Werkzeug unter `.harness/state/` über die Aufrufe in `tools/repo/bin/`, nicht das
des Systems. Der `PATH` dafür steht in `repo.mk` und gilt nur über `make`.

**Ausführungsort:** nur der Host, ohne Docker — deklariert in derselben MR-002.

## Grenze — was das Grün nicht abdeckt

1. **Drift zwischen zwei Läufen.** Der Check stellt die Umgebung zum Zeitpunkt
   des Laufs fest — permanent.
2. **Werkzeuge außerhalb des Inventars.** Was nicht im Inventar steht, prüft der
   Check nicht. Das Inventar ist handgepflegt und nicht durch eine Probe im leeren
   Kontext belegt; die Gate-Skripte rufen auch `awk`, `sed`, `grep` und weitere
   Standardwerkzeuge auf, die es nicht führt. LH-QA-09 ist insoweit nicht belegt.
3. **Kontexte, in denen er nicht läuft** — CI-Runner und Images.
4. **Zusätzlich Vorhandenes.** Der Check prüft, was das Soll nennt; globale
   Pakete und weitere Werkzeuge am Host bleiben unbemerkt. Er isoliert nicht.
5. **Fassung von `d-check`.** Geprüft ist die Anwesenheit. Die Fassung trägt
   `make dcheck-fetch` mit dem Digest aus `d-check.mk`; nach einer Pin-Änderung
   bleibt der Check mit der alten Fassung grün, bis der Fetch läuft.
6. **Ein zu altes `make`** scheitert schon beim Einlesen des Makefiles, bevor der
   Check beginnt.

## Ausgabe und Ausgänge

Ausgänge des Skripts; `make` meldet jeden Ausgang ungleich 0 selbst mit Exit 2.

| Exit | Bedeutung |
|---|---|
| 0 | jedes Pflicht-Werkzeug trägt sein Soll; fehlt ein `optional`-Eintrag, steht eine Warnzeile mit Werkzeug, Soll und Ist — was ausfällt, sagt die Spalte Grund im Inventar |
| 1 | Umgebungs-Befund: je Werkzeug eine Zeile mit Werkzeug, Soll, Ist |
| 2 | kein Urteil: Inventar unlesbar, leer oder in ungültiger Form, falscher Aufruf oder Bash zu alt |

## Sperren

- **Bash zu alt** — unterhalb von 4.0 endet der Lauf mit einer Diagnose statt mit
  einem Syntaxfehler → eine neuere Bash in den `PATH` stellen.
- **`d-check` fehlt** — in einem frischen Klon der Normalfall → `make dcheck-fetch`
  (braucht Netz, `curl` und `tar`).
- **`jdk21`, `jdk25`, `gradle` oder `a-check` unlesbar** — in einem frischen Klon der Normalfall → `make build-fetch`
  (braucht Netz, `curl` und `tar`).
- **Inventar in ungültiger Form** — die Meldung beginnt mit `AUFFORM` und nennt die
  Zeile → den Eintrag berichtigen.

## Bindung

`SPEC-014` · `LH-QA-09` · `AGENTS.md` §3.1 · Inventar: `tools/harness/environment-inventory.txt` ·
Soll-Quelle und Ausführungsort: MR-002.
