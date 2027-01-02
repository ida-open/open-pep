# Verifikationsbericht: slice-007-tokenpruefung — 2027-01-02

**Art:** Verifikation gegen DoD, Plan, [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--providerneutrale-authentisierung),
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung),
[LH-QA-03](../../spec/lastenheft.md#lh-qa-03--resilienz-und-entzug),
[LH-RB-01](../../spec/lastenheft.md#lh-rb-01--externer-identity-provider), `LH-FA-02.a`, `SPEC-024` und
[ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md); kein Review.

**Rolle:** Verifier, Claude (claude-opus-5-6), eigener Kontext. **Datum:** 2027-01-02.

**Regelwerk:** `v7.2.0` · `regelwerk/modul-11-verification.md`.

**Gegenstand:** uncommitteter Arbeitsstand über `d157cb2`, Stand nach `tools/harness/working-tree-hash.sh`:
`0e3311c8118e…a7f5c3`. Der Gate-Nachweis nennt denselben Hash, und die Mutationen liefen auf einer Kopie dieses Stands.

## Gesamturteil

**Noch nicht bestätigt.** Am Code fand sich kein Fehler: Jeder zusätzlich geprüfte Fall verhält sich richtig, und
`make gates` ist grün. Der erste Liefer-Punkt ist aber nicht ganz belegt: Der Boundary-Fall zum Schlüsselwechsel ist
nur zur Hälfte getestet (V-1), und ein Fall ändert zwei Angaben (V-3). Dazu hält kein Test, dass der Schlüssel zum
Algorithmus passt (V-2). Es fehlen nur Testfälle. Die beiden anderen Liefer-Punkte sind erfüllt.

## DoD-Punkte

| DoD-Punkt | Ergebnis | Eigener Beleg |
|---|---|---|
| LH-FA-02: Happy Path, Boundary und jeder Negativfall haben einen Test, der genau eine Angabe ändert | **teilweise** | Happy Path und alle Negativfälle belegt; Boundary zur Hälfte, siehe V-1; eine Angabe zu viel in V-3 |
| LH-FA-02.a: unzulässiger Algorithmus oder Aussteller löst keinen Abruf aus | **erfüllt** | Mutationen 2 und 5 verschieben den Abruf nach vorn; die Tests werden wegen des Abrufs rot. Zu Schritt 4 siehe V-4 |
| Der ausgelieferte Zugriffsport erreicht das Testziel mit gültigem Token und verweigert sonst | **erfüllt** | `AccessTest`: vier Verweigerungen mit drei Gründen, danach genau eine Freigabe mit Principal und Ende 35 s nach Beginn; Mutationen 11, 34 und 35 rot |
| `make gates` grün | **erfüllt** im Arbeitsstand | eigener Lauf, Exit 0; nach dem Commit auf `main` zu wiederholen |
| Review durchgeführt, Report liegt vor, kein Self-Review | **erfüllt** | Report zu `slice-007` vom selben Tag, eigener Kontext. F-1 bis F-3 sind im Arbeitsstand behoben, siehe unten; den Nachtrag des Reviewers, parallel entstanden, hat der Verifier nicht gelesen |
| Doku-Update bei berührtem öffentlichem Vertrag | **erfüllt** | `OpenPep.accessPort` verlangt neu die Aussteller, KDoc angepasst; Sensor-Beschreibung und ADR-Index nachgezogen. Die README bleibt richtig: Ohne Adapter gibt es keine nutzbare Funktion |
| Closure-Notiz, Beobachtungs-Register, Ausgang der Risiken | **ausstehend** | entsteht nach der Verifikation, kein Einwand |

## Fälle aus LH-FA-02

Spalte „rot“ nennt die Mutation, die den Schutz entfernt und den Test rot macht.

| Fall | Test in `TokenAuthenticationTest` | Rot |
|---|---|---|
| Happy Path: Principal ermittelt | „gueltige Tokens ergeben den Principal …“, je Algorithmus | 35 |
| Happy Path: ohne Zugriff zu gewähren | `AccessTest`: gültiges Token und ablehnende Entscheidung ergeben `FORBIDDEN` | nicht mutiert |
| Boundary: zurückgezogener Schlüssel abgewiesen | „nur vertrauenswuerdige Schluessel …“ | 29, nur zur doppelten Kennung |
| Boundary: weiterhin vertrauenswürdiger Schlüssel akzeptiert | **keiner**, siehe V-1 | 28 bleibt grün |
| Signatur passt nicht oder fehlt | „eine fehlende oder falsche Signatur …“ | 1 |
| Aussteller nicht freigegeben | „ein nicht freigegebener Aussteller …“ | 5 |
| Algorithmus nicht zugelassen | „unzulaessige Algorithmen …“ | 2, 3, 4 |
| Erforderlicher Claim fehlt | „fehlende erforderliche Claims …“, für `aud` und `iss` eigene Tests | 10, 23, 24, 25 |
| Lebensdauer über der Grenze | „die Lebensdauer ist begrenzt“ | 11, 12 |
| Zeitbezug nicht vertrauenswürdig | „die Zeitgrenzen gelten …“, „ohne nutzbaren Vertrauensanker …“ | 13, 14, 17, 18 |
| ID-Token | „ein ID-Token ist kein Access Token“ | 8 |
| Abgelaufenes Token | „die Zeitgrenzen gelten …“ | 16 |
| Falsche Audience | „die Zielgruppe muss genannt sein“ | 9 |

„Abgelaufen“ ändert `iat` und `exp` gemeinsam. Das genügt: Das angenommene Gegenstück unterscheidet sich nur um eine
Sekunde in `exp`, und Mutation 16 macht den Test rot.

## Mutationen

35 einzelne Änderungen am Code in einer Kopie, je mit allen 63 Tests von `open-pep-core`; 29 rot, 6 grün. Außer bei 7
scheitert mindestens ein Test an der passenden Zusicherung. Vier eigene Zusatztests liefen mit; am unveränderten Code
sind sie grün.

| Nr. | Entfernter oder geänderter Schutz | Tests des Repos |
|---|---|---|
| 1–5 | Signatur ohne Wirkung; Algorithmus erst nach dem Abruf; Einschränkung je Aussteller weg; unbekannter Algorithmus gilt als `ES256`; Abruf vor der Wahl des Ausstellers | 5 von 5 rot |
| 6 | Schlüssel passt nicht zum Algorithmus | **grün**, siehe V-2 |
| 7 | Schlüsselkennung ignoriert | rot, aber nur über den Test zum Algorithmus |
| 8–12 | Token-Art, Zielgruppe, zusätzliche Claims, größte Lebensdauer, Lebensdauer über null | 5 von 5 rot |
| 13, 14 | Zeiten in der Zukunft; `nbf` ignoriert | 2 von 2 rot |
| 15 | `iat` in der Zukunft ignoriert, wenn `nbf` vorliegt | **grün**, siehe V-5 |
| 16–19 | Ablauf; Alter der Schlüssel; Bestätigung in der Zukunft; Schlüssel eines anderen Ausstellers | 4 von 4 rot |
| 20 | Höchstwerte statt der Einstellung des Ausstellers (F-3 des Reviews) | rot |
| 21–25 | `crit`; zweite Schreibweise in Base64url; `sub`, `iat`, `exp` entbehrlich | 5 von 5 rot |
| 26 | Claims vor der Signatur ausgewertet | **grün**, siehe V-4 |
| 27 | Schlüsselkennung entbehrlich | **grün**, siehe V-3 |
| 28 | Zwei Schlüssel desselben Algorithmus gelten als mehrdeutig | **grün**, siehe V-1 |
| 29 | Doppelte Kennung: der erste Schlüssel gilt | rot |
| 30 | Uhr vor dem Abruf gelesen | **grün**, ohne Folge: `AccessRun` prüft die Gültigkeit danach erneut |
| 31–35 | RSA unter 2048 Bit; andere Kurve; doppelte Namen in JSON; Port ohne Tokenprüfung; Gültigkeit ohne Uhrabweichung | 5 von 5 rot |

## Abnahme

`make gates` lief einmal im Repo, Exit 0: Umgebung, Baseline, Doku-Gate, Architektur-Gate und 276 Beispielfälle ohne
Fehler. Es liefen 107 Tests in jeder der vier Kombinationen aus JDK und Kotlin. Beide Regeln der Fitness Function aus
[ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md) stehen als Beispielfälle:
`KeyStore` in der Anwendungsschicht und `Signature` in den übrigen Modulen sind rot.

## Plan gegen Umsetzung

- Aus §3 fehlt keine Datei. Happy, Boundary und Negative in `TokenAuthenticationTest` sind bis auf V-1 umgesetzt.
- Nicht in §3 genannt, aber nötig: `harness/sensors/architecture-check.md` beschreibt die neue Importregel.
- Ausschlüsse aus §1 eingehalten: Der Mandant bleibt leer, es gibt keinen Abruf und keine Introspection. Die Roadmap
  nennt Abruf und Integrationstest mit Keycloak jetzt bei wave-003; LH-RB-01 ist bis dahin nicht nachgewiesen.
- Grenzen aus LH-QA-03: 15 min Lebensdauer, 5 s Abweichung und 1 h Schlüsselvertrauen sind die Höchstwerte von
  `TrustedIssuer`; ein Test hält, dass sie sich nicht überschreiten lassen.
- LH-FA-12: Die Gültigkeit endet mit dem Token zuzüglich der Abweichung, belegt durch Mutation 35.
- `SPEC-024`: genau die vier Verfahren; `none` und `HS256` sind im Test abgewiesen.
- Review: F-1 durch die Annahme von [ADR-0002](../plan/adr/0002-tokenpruefung-im-hexagon.md) erledigt,
  F-2 durch Zeile und Drift-Log der Roadmap, F-3 durch zwei neue Tests; Mutation 20 ist jetzt rot.

## Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | MEDIUM | Der Boundary-Fall verlangt zwei Schlüssel eines Ausstellers und dass der weiterhin vertrauenswürdige akzeptiert wird. Der Test prüft nur Abweisungen; ein Token des neuen Schlüssels kommt nicht vor. Mutation 28 weist während eines Schlüsselwechsels jedes Token ab, und alle Tests bleiben grün. Der Code ist richtig: Ein eigener Test mit altem und neuem Schlüssel, vor und nach dem Rückzug, besteht. Naheliegend: diesen Fall aufnehmen. | `TokenAuthenticationTest.kt` · „nur vertrauenswuerdige Schluessel werden akzeptiert“ |
| V-2 | MEDIUM | `LH-FA-02.a` Schritt 3 verlangt, dass der Schlüssel zum Algorithmus passt. Der Test dafür signiert mit einem anderen Schlüssel als dem genannten, scheitert also schon an der Signatur. Ohne den Schutz (Mutation 6) bleibt er grün, und ein Aussteller, der nur `PS256` zulässt, nimmt ein mit `RS256` signiertes Token an, dessen Header `PS256` nennt. Der Code weist es ab. Naheliegend: Header `PS256`, Kennung und Signatur vom `RS256`-Schlüssel. | `TokenAuthenticationTest.kt` · „ein Schluessel gilt nur fuer seinen Algorithmus“ |
| V-3 | LOW | Die fehlende Schlüsselkennung wird geprüft, während die Schlüsselquelle zwei gleiche Schlüssel liefert; das allein führt schon zur Abweisung. Der Fall ändert damit zwei Angaben, und Mutation 27 bleibt grün. Naheliegend: vorher die gültigen Schlüssel zurücksetzen. | `TokenAuthenticationTest.kt` · `header("kid" to null)` |
| V-4 | INFO | Dass Claims erst nach der Signatur gelten (`LH-FA-02.a` Schritt 4), steht im Code, aber kein Test hält es (Mutation 26). Der DoD-Punkt verlangt nur den Abruf. Sichtbar wäre der Unterschied am Grund: Ein Token mit falschem Claim und unbrauchbarem Schlüssel ist „nicht prüfbar“, nicht „ungültig“. | `TokenAuthentication.kt` · `authenticate` |
| V-5 | INFO | `iat` in der Zukunft ist nur ohne `nbf` getestet; mit gültigem `nbf` hält kein Test die Abweisung (Mutation 15). Der Code bildet das Maximum beider Werte und ist richtig. | `TokenAuthentication.kt` · `maxOf(issued, begins)` |

## Offen vor der Closure

- V-1 bis V-3 mit Testfällen beheben, danach `make gates`; V-4 und V-5 nach Ermessen.
- Commit, `make gates` auf `main`, DoD-Häkchen, Closure-Notiz mit Lerneintrag, Register und Ausgang der drei Risiken.
  V-2 und V-3 gehören zur Klasse hinter `AGENTS.md` §3.8: Der Test sagt mehr zu, als er zeigt.

## Grenzen

- Die Mutationen liefen mit JDK 21 und Kotlin 2.5.0 ohne Gradle, auf stark belasteter Maschine.
- Sie sind eine Auswahl. Im JSON-Leser ist allein der doppelte Name mutiert, in `TrustedIssuer` nichts.
- ID-Token, abgelaufenes Token und falsche Audience sind an der Tokenprüfung belegt, nicht einzeln über den
  Zugriffsport; dort steht für ungültige Tokens ein unlesbares und eines mit zu langer Lebensdauer.
