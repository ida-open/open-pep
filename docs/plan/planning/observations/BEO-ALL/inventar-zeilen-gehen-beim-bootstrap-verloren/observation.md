# Ein Lauf von ai-harness-init entfernt eigene Zeilen des Inventars

**Sub-Area:** `*`

`ai-harness-init` schreibt `tools/harness/environment-inventory.txt` bei jedem Lauf neu. Die Zeilen für JDK und Gradle
gehen dabei verloren; `make environment-check` bleibt allein grün, `make test` bricht am Abgleich mit dem Pin ab.
Abhilfe ist, die Zeilen aus git zurückzuholen.
