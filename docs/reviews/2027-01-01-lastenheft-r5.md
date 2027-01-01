# Review-Report: Lastenheft Open PEP 0.1.0 (Draft), Folgelauf r5 — 2027-01-01

**Review-Art:** Plan — geprüft wird das Vertrags-Stratum vor jeder Umsetzung. Prüffragen: Sind R4-1 bis R4-16 behoben,
haben die Änderungen neue Mängel erzeugt, und ist das Lastenheft reif für `Accepted`?

**Gegenstand:** nur die Änderungen zwischen dem in r4 geprüften Arbeitsstand und `1368ae2`; unveränderte Stellen, soweit
die Änderungen sie berühren. Bewertete Stände (SHA-256, gekürzt), gleich Commit `1368ae2`:

| Datei | Stand |
|---|---|
| `spec/lastenheft.md` | `2a65ec388400…1124134` |
| `spec/specification.md` | `f7ebd5530693…ccd56b7` |
| `spec/architecture.md` | `67f056da2a11…f2296e4` |
| `docs/plan/adr/0001-framework-in-hexagonaler-architektur.md` | `636bb2be7e5d…7b450f29` |
| `docs/reviews/2026-12-31-datenschutz-standardfristen.md` | `5276708833f8…f72f218` |

Vorgänger: `docs/reviews/2027-01-01-lastenheft-r4.md` (R4-1 bis R4-18).

**Skill:** `.harness/skills/reviewer.md`, Version 2, SHA-256 `78dde672…65c7b` ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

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

**Eingangs-Kontext:** `AGENTS.md`, `harness/conventions.md`, Report r4, Datenschutzprüfung,
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md) (Status `Proposed`), die drei Spec-Dateien.
Slice-Plan und angenommene ADRs: keine vorhanden. Berührte Kennungen: LH-FA-07, LH-FA-10, LH-FA-14, LH-FA-15, LH-QA-02,
LH-QA-04 sowie §1 und §6 des Lastenhefts.

**Einschränkungen des Laufs:** Die Szenarien sind am Text hergeleitet; Code gibt es nicht. Der BLF-Vertrag wurde nicht
erneut gelesen, weil das Delta das BLF-Profil inhaltlich nicht ändert. Die Entscheidungen des Auftraggebers zu Abnahme
je Paar, Mindestfrist, Nachweisablage und Datenschutzprüfung gelten als gesetzt. Vorschläge verlangt der Auftrag, nicht
der Skill; sie stehen getrennt und binden den Autor nicht.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills. Der Pfad ist `spec/lastenheft.md`, sofern nichts anderes steht.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R5-1 | MEDIUM | Der Löschvermerk wird gegen die Frist geprüft, die er selbst nennt, nicht gegen die Frist, die für die Einträge galt. Szenario: Nachweise entstanden unter 180 Tagen, danach wurde auf 30 Tage verkürzt. Ein Löschlauf wendet fälschlich die neue Frist an und entfernt 40 Tage alte Einträge. Der Vermerk nennt 30 Tage, diese sind abgelaufen und halten die Mindestfrist ein; kein Kriterium verlangt, dass die Prüfung das meldet. Ein Auditor sieht eine fristgerechte Löschung, obwohl sie 140 Tage zu früh kam. Die Messung in LH-QA-04 prüft das Löschen bei der Abnahme, nicht die Erkennung im Betrieb. Ebenso bleibt eine Löschung trotz Ausnahme unerkannt. Rest von R4-3. | LH-FA-15, LH-QA-04 | „Gültig ist er nur, wenn diese Frist für den ganzen Zeitraum abgelaufen war“ (Z. 538); „Eine geänderte Frist gilt nur für Nachweise“ (Z. 916) | nein | Nachweis deckt die Zusage nicht ab |
| R5-2 | MEDIUM | Ein Entzugssignal wird bestätigt, sobald alle *erreichbaren* Replikate es haben. Für ein getrenntes Replikat ist nur gesagt, dass es nichts neu freigibt; seine laufenden Zugriffe sind nicht geregelt. Szenario: Replikat A führt einen Zugriff und verliert die Verbindung zur Signalverteilung. B nimmt das Signal an und bestätigt, die Instanz wiederholt nicht mehr, und der Zugriff auf A läuft bis zu 5 min weiter, statt dass seine Beendigung binnen 1 s beginnt. Niemand weist das als Exposition aus. Rest von R4-7. | LH-FA-12, LH-QA-03 | `spec/specification.md` · „erst, wenn alle erreichbaren Replikate es übernommen haben“ (Z. 191); dort „gibt in diesem Profil nichts neu frei“ | nein | Mitteilung ohne Reihenfolge und Replikate |
| R5-3 | LOW | Der neue Halbsatz „Sobald die Änderung verbindlich wirksam ist“ steht neben einem unveränderten Satz ohne diese Einschränkung. Ob ein Replikat mit altem Stand vor diesem Zeitpunkt noch freigeben darf, hat weiter zwei Lesarten. Rest von R4-8. | LH-FA-14 | „Nicht abgestimmte Instanzen dürfen betroffene Zugriffe nicht freigeben“ (Z. 499) | nein | Fehlerverhalten nicht eindeutig |
| R5-4 | LOW | Die Messung verlangt Löschprüfungen „für die Standardwerte“, also auch für 30 Tage Betriebslogs. Geliefert wird aber nur eine selbst verwaltete Ablage für Nachweise; die Logausgabe an die Plattform zählt als andere Ablage. Für den Log-Standardwert gibt es damit womöglich kein Prüfobjekt. | LH-QA-04, §1 | „eine einfache selbst verwaltete Nachweisablage“ (Z. 39); „auch die Logausgabe an die Plattform“ (Z. 1061); „Die Standardwerte sind 180 und 30 Tage“ (Z. 913) | nein | Lieferumfang nicht entschieden |
| R5-5 | LOW | Eine geänderte Frist gilt nur für neue Nachweise, gemessen wird das nur für die Verkürzung. Eine Umsetzung, die bei Verlängerung auch alte Nachweise länger behält, besteht die Messung. | LH-QA-04 | „nach einer Verkürzung behalten vorhandene Nachweise“ (Z. 930) | nein | Nachweis deckt die Zusage nicht ab |
| R5-6 | LOW | Der Port `ARC-018` liest nur noch in der selbst verwalteten Ablage. Die Prüfung auf fehlende Einträge und das Erkennen unklarer Ausgänge nach Wiederanlauf verlangt LH-FA-15 aber für jede Ablage. Auch der gemeinsame Speicher für verwendete Kontexte und die Verteilung der Signale an Replikate haben keine Stelle in der Architektur, obwohl beide eine Schnittstelle voraussetzen. | LH-FA-15, LH-FA-10 | `spec/architecture.md` · „in der selbst verwalteten Ablage auch lesen“ (Z. 156); `spec/specification.md` · „teilen sich diesen Speicher“, „dafür sorgt die Komposition“ | nein | Nachrangiges Stratum weicht ab |
| R5-7 | LOW | Der Algorithmus wird in Schritt 1 geprüft, der Aussteller erst in Schritt 2 gewählt. Eine Einschränkung „je Aussteller“ ist in Schritt 1 noch nicht anwendbar, und kein späterer Schritt nennt sie. | LH-FA-02 | `spec/specification.md` · „wird gegen die Liste in `SPEC-024` geprüft“ (Z. 29); „je Aussteller weiter einschränkbar“ (Z. 227) | nein | Ablauf in sich widersprüchlich |
| R5-8 | LOW | Die Nachweisablage ist neu im Lieferumfang, fehlt aber in den Lieferlisten beider README. Die vorgeschlagene ADR liefert sie, nennt LH-FA-15 und LH-QA-04 jedoch nicht im Bezug. | §1 | `README.md` · „a test kit with contract tests“; `README.de.md` · „ein Testkit mit Vertragsfällen“; ADR · „**Bezug:**“ | nein | Nachrangiges Stratum weicht ab |
| R5-9 | INFO | Die Prüfbibliothek muss nach einem Verlust des Speichers strenger abweisen. Wie sie den Verlust eines *gemeinsamen* Speichers bemerkt, der selbst neu startete, ist nicht gesagt. | LH-FA-10 | `spec/specification.md` · „Ging sein Inhalt“ (Z. 95) | nein | Technische Festlegung fehlt |
| R5-10 | INFO | Vorhandene Nachweise behalten auch eine Frist über 180 Tagen, wenn deren dokumentierter Zweck entfällt. Ein Weg zur früheren Löschung ist nicht vorgesehen. Das folgt aus der Entscheidung des Auftraggebers; die Folge trägt der Betreiber. | LH-QA-04 | „Eine geänderte Frist gilt nur für Nachweise“ (Z. 916) | nein | Folge eines Grenzwerts |

### Vorschläge

Unverbindlich. Eine Entscheidung des Auftraggebers braucht nur R5-4, falls eine Log-Ablage geliefert werden soll.

| ID | Vorschlag |
|---|---|
| R5-1 | Gültig ist der Vermerk nur, wenn er die bei Entstehung geltende Frist anwendet und keinen ausgenommenen Eintrag umfasst; die Prüfung muss diese Frist unabhängig vom Vermerk feststellen können. Dazu ein Negative: Löschung nach einer kürzeren als der geltenden Frist. |
| R5-2 | In `SPEC-023` festlegen, dass ein getrenntes Replikat auch laufende Zugriffe nach einer genannten Zeit beendet, oder dass die Bestätigung die nicht erreichten Replikate nennt und Open PEP die Exposition ausweist. |
| R5-3 | Satz in Z. 499 streichen oder an denselben Zeitpunkt binden. |
| R5-4 | Messung für Betriebslogs auf Kompositionen mit selbst verwalteter Log-Ablage beschränken oder eine solche liefern. |
| R5-5 | „nach einer Änderung“ statt „nach einer Verkürzung“, mit beiden Richtungen. |
| R5-6 | `ARC-018` für jede Ablage lesbar machen; die beiden Schnittstellen in §3 und §6 der Architektur aufnehmen. |
| R5-7 | Einschränkung je Aussteller nach der Auswahl des Ausstellers prüfen. |
| R5-8 | README und `Bezug:` der ADR nachziehen, solange sie `Proposed` ist. |

## Stand der Findings aus r4

Zeilen beziehen sich auf `1368ae2`.

| ID | Stand | Beleg |
|---|---|---|
| R4-1 | behoben | Z. 48 „Abgenommen wird je Paar aus Schutzprofil und Referenzkomposition“; Z. 51 „Nur abgenommene Paare darf das Projekt“ |
| R4-2 | behoben | Z. 1052 „sind die übrigen anwendbaren Pflichtfälle unter den dort genannten Bedingungen gemeint“; der Ausschluss ist entfallen, „Betrieb ohne Kubernetes“ zählt |
| R4-3 | teilweise | Z. 915 „Die Mindestfrist beträgt 30 Tage“, Z. 916 Wirkung nur auf neue Nachweise, Z. 537 Inhalt des Vermerks. Rest: R5-1 |
| R4-4 | behoben | Z. 1061 „Selbst verwaltete Ablage“ bestimmt; Z. 39 Lieferumfang; Z. 540 „In anderen Ablagen meldet sie jeden fehlenden Eintrag“ mit Kriterium in Z. 570. Nebenfrage zu Logs: R5-4 |
| R4-5 | behoben | Z. 567 „der Abruf ist mit Principal, Zeitpunkt und Umfang protokolliert“ |
| R4-6 | behoben | Z. 385 „ein bereits verwendeter Kontext“, abgewiesen „auch wenn er noch gültig ist“; Verfahren in der Spezifikation, LH-FA-10.a |
| R4-7 | teilweise | `SPEC-023` Nr. 1 bis 6 regeln Wiederholung, frühe Signale und Verteilung. Rest: R5-2 |
| R4-8 | teilweise | Z. 502 „Sobald die Änderung verbindlich wirksam ist“. Rest: R5-3 |
| R4-9 | behoben | Der Satz zur Datenschutzprüfung fehlt in LH-QA-04; die Erledigung steht in der Datenschutzprüfung |
| R4-10 | behoben | LH-FA-02.a Nr. 2: Aussteller und Schlüsselkennung „dienen vor der Signaturprüfung nur dazu“, auszuwählen; Nr. 4 Bestätigung nach der Signatur. Andere Frage: R5-7 |
| R4-11 | behoben | `ARC-024` „Nachweiszugang“ in §3 und §6 der Architektur. Neue Abweichung bei `ARC-018`: R5-6 |
| R4-12 | behoben | Kasten „Kontextprüfung“ im Diagramm; Z. 26 und Z. 1062 nennen die Prüfbibliothek; ADR schärft auch `ARC-021` bis `ARC-024` und nennt LH-FA-10 |
| R4-13 | behoben | Zeile 2026-12-31 wieder wie in `f64ce80`, eigene Zeile 2027-01-01; Architektur „**Letzte Änderung:** 2027-01-01“ |
| R4-14 | behoben | Z. 284 „ihr nicht selbsttätig“; Z. 285 neue Anfrage des Aufrufers als eigener Zugriff |
| R4-15 | behoben | Z. 913 „ohne Mandantenbezug gilt die Einstellung der Installation“; Z. 544 „Principal“ |
| R4-16 | behoben | Der Auftraggeber hat entschieden; festgehalten in der Datenschutzprüfung, Abschnitt „Entscheidung“ |

Damit sind 13 behoben und 3 teilweise behoben (R4-3, R4-7, R4-8). Die INFO R4-17 bleibt als bekannte Folge stehen;
R4-18 ist für LH-FA-10 zur Wiederholung erledigt, für Veränderungsschutz und Löschvermerk weiter offen.

## Noch nicht bestätigte Festlegungen des Autors

| Festlegung | Urteil |
|---|---|
| Verlängerung nur für neue Nachweise | widerspruchsfrei; für Einzelfälle gibt es die Ausnahme von der Löschung. Vertragsinhalt, daher vom Auftraggeber zu bestätigen |
| `SPEC-026`, 30 s | vertretbar und durch LH-FA-10 gedeckt; konfigurierbar. Nachrangig, kein Vertragsinhalt |
| Gemeinsamer Speicher bei mehreren Backend-Instanzen | sachlich nötig, damit die Zusage „einmalig“ über Instanzen hinweg gilt; keine Erweiterung des Lastenhefts. Für Betreiber skalierter Backends eine spürbare Pflicht; siehe R5-6, R5-9 |
| Replikate bei Entzugssignalen | für neue Zugriffe sicher, für laufende lückenhaft: R5-2 |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Abnahmeregel in §1 gegen LH-FA-16, LH-FA-24, LH-QA-02, LH-QA-03 und Glossar | geprüft, ohne Befund |
| LH-FA-07 (Umleitung), LH-FA-10 (Wiederholung) | geprüft, ohne Befund |
| Rangfolge und Decken-Regel in `spec/` | geprüft, ohne Befund; keine ADR-, Slice- oder Wellen-Bezüge, keine erweiterte Zusage in der Spezifikation |
| LH-FA-10.a gegen Uhrabweichung und Gültigkeit | nachgerechnet, ohne Befund; nach erkanntem Verlust werden alle vorher ausgestellten Kontexte abgewiesen |
| Fail-open im Delta | geprüft; kein Satz führt bei Fehler oder vollem Speicher zu einer neuen Freigabe |
| `docs/plan/adr/` | geprüft; Entscheidung und Lastenheft stimmen überein; nur R5-8 |
| `docs/reviews/`, Datenschutzprüfung | geprüft, ohne Befund; Entscheidungen stimmen mit LH-FA-15 und LH-QA-04 überein |
| Reiner Neuumbruch im Delta | geprüft, ohne Bedeutungsänderung |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 6 |
| INFO | 2 |

Gezählt sind nur die Findings dieses Laufs; die Reste von R4-3, R4-7 und R4-8 stecken in R5-1, R5-2 und R5-3.

**Finding-Klassen dieses Laufs:** Nachweis deckt die Zusage nicht ab · Mitteilung ohne Reihenfolge und Replikate ·
Fehlerverhalten nicht eindeutig · Lieferumfang nicht entschieden · Nachrangiges Stratum weicht ab · Ablauf in sich
widersprüchlich · Technische Festlegung fehlt · Folge eines Grenzwerts

## Verdikt

**Merge-blockierend:** ja für den Wechsel auf `Accepted`, allein wegen R5-1; nein für das Weiterführen als `Draft`.

Das Lastenheft ist bis auf diese eine Stelle reif. Ein weiterer voller Review-Lauf ist nicht nötig; es genügt, die
Korrektur gegen R5-1 zu lesen.

**Hält `Accepted` auf:**

- R5-1: Textkorrektur in LH-FA-15. Sie folgt aus der schon getroffenen Entscheidung zur Verkürzung. Nach `Accepted`
  bräuchte sie einen Change Request.
- Die Bestätigung des Auftraggebers, dass auch eine Verlängerung nur für neue Nachweise gilt. Sie kann mit der Freigabe
  selbst erfolgen.

**Im selben Zug sinnvoll, aber nicht aufhaltend:** R5-3, R5-4 und R5-5, weil sie das Lastenheft betreffen.

**Später oder in nachrangigen Dokumenten:** R5-2, R5-6, R5-7, R5-8 und R5-9; die Bestätigung von `SPEC-026`, des
gemeinsamen Speichers und des Replikat-Verhaltens; der Referenzprozessor; die Annahme von
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md). R5-2 ist vor der Umsetzung des Profils mit
externer Entscheidung zu klären.

**Gate-Lauf:** `make gates` am 2027-01-01 mit diesem Bericht im Arbeitsbaum: grün, Exit-Code 0. `environment-check`
5 von 5 Pflicht-Werkzeugen, `baseline-verify` v7.2.0 mit 58 Dateien, `d-check` 32 Dateien mit 0 Befunden.

**Übergabe:** Findings gehen an den Autor, die Bestätigung und die Freigabe an den Auftraggeber. Dieser Report ist ein
**Lauf-Beleg** und ersetzt keine Verifikation (Modul 11).
