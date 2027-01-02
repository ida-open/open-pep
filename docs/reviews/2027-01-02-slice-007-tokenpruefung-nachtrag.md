# Review-Report: slice-007-tokenpruefung, Nachtrag — 2027-01-02

**Review-Art:** Code — Nachprüfung der Korrekturen zu F-1 bis F-5 aus dem
[ersten Report](2027-01-02-slice-007-tokenpruefung.md), SHA-256 `9b077833d040…1c9f303`.

**Gegenstand:** uncommitteter Arbeitsstand über `d157cb2`. Stand nach `tools/harness/working-tree-hash.sh`:
`0e3311c8118e…1a7f5c3`, berechnet vor dem Anlegen dieses Reports.

**Skill:** `.harness/skills/reviewer.md`, Version 2, SHA-256 `78dde672…65c7b` ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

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

**Eingangs-Kontext:** der erste Report, Plan von `slice-007`, Datei der Welle wave-002-kern-tokenprofil, Roadmap,
[ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md) (Accepted), `.a-check.yml`, `SPEC-015`, `AGENTS.md` §3.

**Einschränkungen des Laufs:** Alle Proben liefen in einer Kopie, die Tests von `open-pep-core` nur mit JDK 21 und
Kotlin 2.5.0. Dass der Auftraggeber die ADR angenommen hat, ist aus dem Auftrag dieses Laufs übernommen; das Repo belegt
es mit dem Eintrag in der Geschichte der ADR. `make gates` und die DoD prüft der Verifier.

---

## Stand je Finding

| ID | Stand | Beleg |
|---|---|---|
| F-1 | behoben | [ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md) steht auf Accepted, mit Zeile in der Geschichte; der ADR-Index nennt denselben Status. Die Lockerung in `.a-check.yml` hat damit ihre angenommene Entscheidung. |
| F-2 | behoben | Die Zeile von wave-003-http-proxy nennt Abruf und Erneuerung der Schlüssel mit Integrationstest gegen Keycloak samt LH-FA-02, LH-QA-03 und LH-RB-01; das Drift-Log trägt die Verschiebung mit Grund. Plan und Welle sagen dasselbe. |
| F-3 | behoben | Zwei neue Tests, „eine kleinere Uhrabweichung gilt ueberall“ und „ein kuerzeres Vertrauen in Schluessel gilt“. Beide werden rot, wenn die Prüfung die Höchstwerte nutzt; jede der vier Stellen ist einzeln gehalten, siehe unten. |
| F-4 | behoben | Nr. 2 der ADR nennt dieselben vier Typen und zwei Pakete wie das Muster in `.a-check.yml`; die Probe unten bestätigt es. |
| F-5 | behoben | Das KDoc von `TokenAuthentication` nennt die Länge des Tokens als Grenze und verweist auf `SPEC-015`. |

## Findings

Keine neuen.

## Belegte Gegenproben

| Probe | Ergebnis |
|---|---|
| unveränderter Stand | 63 Tests grün |
| alle vier Stellen nutzen die Höchstwerte | rot, beide neuen Tests |
| nur `clockSkew` bei der Bestätigung der Schlüssel | rot, Test zur Uhrabweichung |
| nur `keyTrust` | rot, Test zum Vertrauen in Schlüssel |
| nur `clockSkew` bei `iat` und `nbf` | rot, Test zur Uhrabweichung |
| nur `clockSkew` beim Ablauf | rot, Test zur Uhrabweichung |
| 21 Importe aus `java.security` in der Anwendungsschicht gegen a-check 0.29.5 | frei sind die vier Typen und einzelne Typen aus `interfaces` und `spec`; abgewiesen sind unter anderem `PrivateKey`, `KeyPair`, `KeyStore`, `SignatureSpi`, `MessageDigest`, `cert` und `java.security.*` |

Sternimporte aus `interfaces` und `spec` weist a-check ebenfalls ab. Das ist strenger als die ADR und nur eine Frage der
Schreibweise.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `TokenAuthentication.kt` gegen den zuvor geprüften Stand | geprüft, ohne Befund; außer dem KDoc ist nichts geändert (die Vergleichskopie trug noch die Mutationen des ersten Laufs) |
| `TokenAuthenticationTest.kt` | geprüft, ohne Befund; die Grenzwerte stehen je auf beiden Seiten |
| übrige Dateien unter `modules/`, `tools/`, `harness/` und `spec/` | mit dem zuvor geprüften Stand verglichen, unverändert |
| [ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md), ADR-Index, Roadmap | geprüft, ohne Befund; Entscheidung und Alternativen der ADR sind bis auf die Präzisierung in Nr. 2 unverändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen; die Klassen zu F-1 bis F-5 stehen im ersten Report.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-5 sind behoben, offene Findings gibt es nicht. Für den hier genannten Stand löst
dieses Verdikt das des ersten Reports ab.

**Übergabe:** an den Verifier; die Finding-Klassen des ersten Reports gehen in die Closure von `slice-007`. Der Report
ersetzt keine Verifikation.
