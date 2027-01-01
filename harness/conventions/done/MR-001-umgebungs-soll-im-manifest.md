# MR-001 — Umgebungs-Soll im Manifest, Prüfung am Host

- **Datum:** 2026-12-31
- **Geltungsbereich:** `tools/harness/environment-inventory.txt`, `make environment-check`, `AGENTS.md` §3.1
- **Ersetzt-Baseline-Regel:** `modul-14-docker-harness.md`
  [§Woher das Soll kommt](../../../.harness/baseline/v7.2.0/regelwerk/modul-14-docker-harness.md#woher-das-soll-kommt)
- **Adaption:** Von den dort offenen Wegen gilt der Weg *Manifest*: Das Inventar trägt das Soll je Werkzeug selbst.
  Ausführungsort ist nur der Host, ohne Docker.
- **Begründung:** Für `bash`, `git`, `make` und `sha256sum` gibt es im Repo keine Pin-Stelle, aus der sich ein Soll
  ableiten ließe. Die Fassung von `d-check` legt der Digest in `d-check.mk` fest; das Inventar führt sie nicht ein
  zweites Mal, sondern verlangt die Anwesenheit.
- **Auflösungs-Trigger:** sobald das Inventar ein Werkzeug mit maschinell lesbarer Pin-Stelle führt (etwa JDK oder
  Gradle) oder die Gates zusätzlich in CI oder in einem Image laufen.
