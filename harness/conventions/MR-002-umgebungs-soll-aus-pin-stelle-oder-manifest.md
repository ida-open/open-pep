# MR-002 — Umgebungs-Soll aus der Pin-Stelle oder dem Manifest, Prüfung am Host

- **Datum:** 2027-01-01
- **Geltungsbereich:** `tools/harness/environment-inventory.txt`, `tools/repo/tool-pins.txt`,
  `gradle/wrapper/gradle-wrapper.properties`, `make environment-check`, `make test`,
  `make architecture-check`, `AGENTS.md` §3.1
- **Ersetzt-Baseline-Regel:** `modul-14-docker-harness.md`
  [§Woher das Soll kommt](../../.harness/baseline/v7.2.0/regelwerk/modul-14-docker-harness.md#woher-das-soll-kommt)
- **Adaption:** Es gilt die *Mischform*. JDK, Gradle und a-check haben eine Pin-Stelle; ihre Inventar-Zeilen tragen
  das Soll als `abgeleitet:`. `make test` und für a-check `make architecture-check` brechen ab, wenn Inventar und
  Pin-Stelle verschiedene Versionen nennen. Für `bash`, `git`, `make`, `sha256sum` und `d-check` trägt das Inventar
  das Soll selbst (`manifest:`). Ausführungsort ist nur der Host, ohne Docker.
- **Begründung:** Der vorhandene Check liest allein das Inventar. Der Abgleich in den beiden Gates verhindert, dass die
  Abschrift gegen den Pin driftet oder eine Zeile verloren geht, wenn das Inventar neu geschrieben wird.
- **Auflösungs-Trigger:** sobald die Gates zusätzlich in CI oder in einem Image laufen.
- **Löst auf:** [`MR-001`](../conventions.md#mr-001)
- **Ausgelöst durch Baseline-Stand:** v7.2.0, unverändert; eingetreten ist der Trigger von MR-001 (JDK und Gradle im
  Inventar).
