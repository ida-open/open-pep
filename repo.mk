# repo.mk — die Make-Targets dieses Repos.
#
# Diese Datei gehoert dem Repo. Der Bootstrap legt sie an, wo sie fehlt, und
# schreibt sie danach nie wieder; harness/mk/ und das Root-Makefile dagegen
# schreibt jeder Lauf neu. Das Root-Makefile bindet sie nach den Fragmenten
# unter harness/mk/ ein (-include repo.mk); fehlt sie, laeuft make ohne sie.
#
# Ein eigenes Target steht hier wie in jedem Makefile. Ein eigenes Gate haengt
# sich an die Gate-Kette mit
#   GATE_CHECKS += <target>
# und laeuft dann in `make gates`, vor dem Gate-Nachweis. Jedes Target dieser
# Datei, Gate oder nicht, bekommt seine Zeile in harness/README.md, Abschnitt
# Sensors: das Doku-Gate (.d-check.yml, Modul targets) meldet ein Target ohne
# Zeile als gate-undocumented.
#
# Eine weitere Make-Datei, die diese Datei per include einbindet, liest das
# Doku-Gate nur im Wurzelverzeichnis (Glob "*.mk" in makefiles:). Grenze: liegt
# sie in einem Unterverzeichnis, laufen ihre Targets mit make, das Doku-Gate
# sieht sie nicht und meldet nichts.
#
# Eine Vorgabe fuer einen Marker der Fragmente (dort mit ?= belegt) steht hier
# mit einfachem = und gewinnt, weil diese Datei nach den Fragmenten gelesen wird.

.PHONY: test build-fetch build-checksums

# tools/repo/bin fuehrt jdk21 und gradle in der Aufrufform, die die Pruefform "exakt" des Inventars verlangt.
environment-check: export PATH := $(CURDIR)/tools/repo/bin:$(PATH)

test: environment-check ## Alle Module uebersetzen und testen, mit gepinntem JDK und ohne Netz — in gates
	@bash tools/repo/gradle.sh test

build-fetch: ## Gepinntes JDK, Gradle und Bibliotheken holen (braucht Netz) — KEIN Gate
	@bash tools/repo/tools-fetch.sh
	@bash tools/repo/gradle.sh fetch

build-checksums: ## Pruefsummen nach geaenderten Abhaengigkeiten ergaenzen (braucht Netz) — KEIN Gate
	@bash tools/repo/gradle.sh checksums

GATE_CHECKS += test
