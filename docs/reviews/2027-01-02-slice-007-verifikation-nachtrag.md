# Nachtrag zur Verifikation: slice-007-tokenpruefung — 2027-01-02

**Art:** Nachprüfung der Befunde V-1 bis V-5 aus dem
[Verifikationsbericht zu slice-007](2027-01-02-slice-007-verifikation.md); kein Review. Was dort sonst steht, gilt
weiter.

**Rolle:** Verifier, Claude (claude-opus-5-6), eigener Kontext. **Datum:** 2027-01-02.

**Gegenstand:** uncommitteter Arbeitsstand über `d157cb2`, Stand nach `tools/harness/working-tree-hash.sh`:
`1212da7ae5d2…51ca54`, berechnet vor dem Anlegen dieses Nachtrags. Gegenüber dem ersten Bericht ist in den Modulen
Kern, Ports und Anwendungsschicht nur `TokenAuthenticationTest.kt` geändert (SHA-256 `80fba9a2337b…`); der
Produktivcode ist gleich.

## Gesamturteil

**Bestätigt, unter dem Vorbehalt von `make gates` auf dem endgültigen Stand.** V-1 bis V-5 sind behoben. Damit ist auch
der erste Liefer-Punkt erfüllt: Happy Path, Boundary und jeder Negativfall aus LH-FA-02 haben einen Test, der den
jeweiligen Schutz hält.

## Ergebnis je Befund

Am unveränderten Code sind alle 66 Tests von `open-pep-core` grün. Die Nummern der Mutationen sind die des ersten
Berichts.

| ID | Ergebnis | Beleg |
|---|---|---|
| V-1 | **behoben** | „beim Schluesselwechsel gilt jeder Schluessel bis zu seinem Rueckzug“ nimmt beide Schlüssel an und nach dem Rückzug nur den neuen; Mutation 28 vorher grün, jetzt dort rot |
| V-2 | **behoben** | „ein Schluessel gilt nur fuer seinen Algorithmus“ signiert jetzt mit dem genannten `RS256`-Schlüssel; Mutation 6 vorher grün, jetzt dort rot, weil das Token angenommen wird |
| V-3 | **behoben** | „ohne Schluesselkennung wird das Token abgewiesen“ ändert nur die Kennung, bei gültigen Schlüsseln; Mutation 27 vorher grün, jetzt dort rot |
| V-4 | **behoben** | „Claims entscheiden erst nach der Signatur“; Mutation 26 vorher grün, jetzt dort rot. Grenze: Der Test zeigt, dass die Zielgruppe nach der Wahl eines nutzbaren Schlüssels geprüft wird, nicht die Folge von Signatur und Claims selbst |
| V-5 | **behoben** | „die Zeitgrenzen gelten …“ enthält `iat` in der Zukunft mit gültigem `nbf`; Mutation 15 vorher grün, jetzt dort rot |

Zur Kontrolle liefen zwei Mutationen mit, die schon vorher rot waren. Mutation 7 ist jetzt in den Tests zur Kennung und
zum Schlüsselwechsel rot statt nur über den Algorithmus. Mutation 29 bleibt rot.

## Offen vor der Closure

- `make gates` auf dem endgültigen Stand und nach dem Commit auf `main`. Der Lauf aus dem ersten Bericht gilt für den
  Stand ohne die neuen Tests; hier lief er nicht.
- DoD-Häkchen, Closure-Notiz mit Lerneintrag, Register und Ausgang der drei Risiken.

## Grenzen

- Nur die sieben genannten Mutationen liefen erneut, mit JDK 21 und Kotlin 2.5.0 ohne Gradle.
- Mutation 30 (Uhr vor dem Abruf gelesen) lief nicht erneut; sie war im ersten Bericht grün und ohne Folge.
