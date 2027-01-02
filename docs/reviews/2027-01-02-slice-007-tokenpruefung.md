# Review-Report: slice-007-tokenpruefung — 2027-01-02

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen, Hard Rules und Konventionen; dazu ADR-Entwurf und Abschluss
von wave-001-baugrund.

**Gegenstand:** uncommitteter Arbeitsstand über `d157cb2`. Stand nach `tools/harness/working-tree-hash.sh`:
`ba884aa7aa97…1932dbea96`, berechnet vor dem Anlegen dieses Reports. Dazu die Commits `9fc68ce` bis `d157cb2`.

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

**Eingangs-Kontext:** Plan von `slice-007`, Datei der Welle wave-002-kern-tokenprofil,
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md),
[ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md) (Proposed),
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--providerneutrale-authentisierung),
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung),
[LH-QA-03](../../spec/lastenheft.md#lh-qa-03--resilienz-und-entzug),
[LH-QA-04](../../spec/lastenheft.md#lh-qa-04--datenschutz),
[LH-RB-01](../../spec/lastenheft.md#lh-rb-01--externer-identity-provider),
[LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur), `spec/specification.md` (`LH-FA-02.a`,
`SPEC-024`), `AGENTS.md` §3.

**Einschränkungen des Laufs:** Proben liefen in einer Kopie, die Tests von `open-pep-core` dort nur mit JDK 21 und
Kotlin 2.5.0. `make gates` und die DoD prüft der Verifier.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die erweiterte Importliste lockert eine Architekturregel und stützt sich auf eine ADR im Status Proposed. Wird dieser Stand übernommen, gilt die Lockerung ohne angenommene Entscheidung; der Plan selbst sieht die Ablehnung durch den Auftraggeber als Rückführung vor. | `AGENTS.md` §3.6, [ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md) | `.a-check.yml` · „frei sind nur die Typen dafuer“; `docs/plan/adr/0002-tokenpruefung-im-hexagon.md` · „**Status:** Proposed“ | nein — kein Gate liest den Status | Lockerung vor Annahme der ADR |
| F-2 | MEDIUM | Plan und Welle verschieben den Abruf der Schlüssel und den Test mit Keycloak nach wave-003, die Zeile von wave-003 in der Roadmap nennt beides nicht, und das Drift-Log hat keinen Eintrag. Die bisherige Zeile von wave-002 mit dem externen Identity Provider entfällt in diesem Diff. Wird wave-003 nach der Roadmap geschnitten, fehlen der Nachweis zu LH-RB-01 und die Frist von 5 min für zurückgezogene Schlüssel bis zur Abnahme. | [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--externer-identity-provider), [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--resilienz-und-entzug), `v7.2.0` · `regelwerk/modul-06-roadmap.md` §Roadmap-Struktur: fünf Abschnitte | `docs/plan/planning/in-progress/roadmap.md` · „HTTP-Adapter für HTTP/1.1 und HTTP/2 (LH-FA-20)“ | nein | Verschobene Arbeit fehlt am Zielort |
| F-3 | MEDIUM | Dass ein Aussteller Uhrabweichung und Schlüsselvertrauen verschärfen kann, sagt das KDoc zu, und kein Test hält die Wirkung. Ersetzt man beide Einstellungen in der Prüfung durch die Höchstwerte, bleiben alle 61 Tests von `open-pep-core` grün. Ein Betreiber mit `keyTrust` von 5 min bekäme dann unbemerkt 1 h. Der heutige Code wertet beide Einstellungen richtig aus; für die Lebensdauer gibt es den Test. | `AGENTS.md` §3.8, [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--resilienz-und-entzug) | `TrustedIssuer.kt` · „lassen sich verschärfen, nicht lockern“; `TokenAuthentication.kt` · `keys.confirmedAt.plus(trusted.keyTrust)` | ja — `make test`, sobald ein Fall mit kleineren Werten besteht | Zusage ohne Gegenprobe |
| F-4 | INFO | Der Text der ADR erlaubt nur Typen zur Signaturprüfung, das Muster erlaubt alles unter `java.security.spec` und `java.security.interfaces`, also auch Typen für private Schlüssel. Ein Schaden ist daraus nicht erkennbar; nach der Annahme ist der Wortlaut fest. | [ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md) | `.a-check.yml` · `interfaces\.\w+` | nein | Wortlaut enger als die Regel |
| F-5 | INFO | Die Prüfung begrenzt die Länge des Tokens nicht selbst und nennt das nicht als Grenze. Der Aufwand wächst linear; bei HTTP begrenzt `SPEC-015` alle Header auf 32 KiB. Relevant wird es erst für einen Driving Adapter ohne eigene Grenze. | [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--begrenzter-ressourcenverbrauch) | `TokenAuthentication.kt` · „Grenze: Der Mandant bleibt leer.“ | nein | Abhängigkeit vom Adapter nicht genannt |

## Belegte Gegenproben

| Probe | Ergebnis |
|---|---|
| Zufällige und konstante Signaturen von 0 bis 1000 Byte gegen Ed25519, ES256, RS256 und PS256, JDK 21 und 25 | je Verfahren 2520 Versuche: immer falsch oder `SignatureException`, nie bestätigt und keine andere Ausnahme |
| Token um 32 KiB mit vielen Zahlen, Namen, gleichen Hashwerten, Escapes, Leerraum, langer Zahl oder nur Punkten | höchstens 37 ms auf einem stark ausgelasteten Rechner, danach abgewiesen |
| Dieselben Formen mit rund 1 MB | höchstens 224 ms |
| Dieselbe Reihe mit 10 MB in einem Testprozess | Speicher des Testprozesses erschöpft; ohne Messwert, siehe F-5 |
| `clockSkew` und `keyTrust` in der Prüfung durch die Höchstwerte ersetzt, Uhr vor dem Abruf gelesen | alle 61 Tests grün, siehe F-3; die frühere Uhr öffnet nichts, weil `AccessRun` die Gültigkeit erneut prüft |
| 16 Dateien in `archive.zip` mit `86b9aea` verglichen | bytegleich |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Token, das durchkommen könnte: `none`, symmetrisch, fremder Algorithmus, Schlüssel eines anderen Verfahrens, Nullsignatur, zweite Schreibweise, doppelte Namen, `crit`, ID-Token, Zielgruppe, Zeiten | gelesen, kein Weg gefunden; je Fall hält ein Test die Abweisung |
| Fehler, der etwas öffnen könnte: Ausnahme, null oder Zeitfehler aus Port, JSON-Leser oder Kryptografie | geprüft, ohne Befund; jeder Weg endet in der Verweigerung |
| Reihenfolge nach `LH-FA-02.a` | geprüft, ohne Befund; Algorithmus und Aussteller stehen vor dem Abruf, Claims nach der Signatur |
| `Json.kt`, `TokenSignature.kt`, `Authentication.kt`, `AccessRun.kt`, `OpenPep.kt` | geprüft, ohne Befund |
| Geheimnisse in Ausnahmen, Nachweisen und Testdaten | geprüft, ohne Befund; Testschlüssel entstehen zur Laufzeit |
| `tools/repo/architecture-fixtures.sh`, `harness/sensors/architecture-check.md` | gelesen, ohne Befund |
| Kommentare nach `AGENTS.md` §3.7, Suppression | geprüft, ohne Befund |
| Abschluss von wave-001-baugrund: Ergebnisnotiz, `AGENTS.md` §3.8, Roadmap, Register, Archiv | geprüft, ohne Befund; beide Moves sind rein, der Zähler 5× stimmt mit den Belegen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Lockerung vor Annahme der ADR · Verschobene Arbeit fehlt am Zielort · Zusage ohne
Gegenprobe · Wortlaut enger als die Regel · Abhängigkeit vom Adapter nicht genannt

## Verdikt

**Merge-blockierend:** ja, wegen F-1 bis F-3. Keiner davon ist ein Fehler im Code der Tokenprüfung: F-1 braucht die
Entscheidung des Auftraggebers, F-2 eine Ergänzung der Roadmap, F-3 Testfälle.

**Übergabe:** Die Findings gehen an den Implementer, F-1 an den Auftraggeber, die Klassen in die Closure von
`slice-007`. Der Report ersetzt keine Verifikation.
