# Review-Report: Lastenheft Open PEP 0.1.0 (Draft), Folgelauf r4 — 2027-01-01

**Review-Art:** Plan — geprüft wird das Vertrags-Stratum selbst, vor jeder Umsetzung. Maßstab sind Regelwerk, Vorlage,
innere Widerspruchsfreiheit und der externe BLF-Vertrag. Prüffragen: Sind die Findings aus r3 behoben, sind DS-1 bis
DS-6 umgesetzt, und ist das Lastenheft reif für `Accepted`?

**Gegenstand:** alle nicht committeten Änderungen über Commit `f64ce80`; `spec/lastenheft.md` (Version 0.1.0, Status
`Draft`) als ganzes Dokument. Bewertete Stände (SHA-256, gekürzt):

| Datei | Stand |
|---|---|
| `spec/lastenheft.md` | `ced67824b88b…b476` |
| `spec/specification.md` | `f02b8e60dead…c4a7` |
| `spec/architecture.md` | `d9015bc89072…602c60` |
| `docs/plan/adr/0001-framework-in-hexagonaler-architektur.md` | `89f8ffa9c2e7…763d8f` |
| `harness/conventions.md` | `fc9b6806b6fd…4c870` |
| `README.md`, `README.de.md` | `33d1821f6c08…4bd2`, `65128a19b586…8ebc` |
| `docs/reviews/2026-12-31-datenschutz-standardfristen.md` | `f460a07a234e…2df` |

Vorgänger: `docs/reviews/2026-12-31-lastenheft.md` (F-1 bis F-30), `docs/reviews/2026-12-31-lastenheft-r2.md` (R2-1 bis
R2-18) und `docs/reviews/2026-12-31-lastenheft-r3.md` (R3-1 bis R3-23).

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- `v7.2.0` · `regelwerk/modul-03-spec.md`, `regelwerk/modul-10-review-harness.md`,
  `regelwerk/grundlagen-referenz-richtung.md`, `regelwerk/grundlagen-source-precedence.md`, jeweils in den einschlägigen
  Abschnitten
- `v7.2.0` · `templates/spec/lastenheft.template.md`, `templates/docs/reviews/review-report.template.md`
- `AGENTS.md` (Hard Rules), `harness/conventions.md`, `harness/sensors/environment-check.md`
- Vorgeschlagene [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md), Status `Proposed`
- BLF-Vertrag: Open IAM `spec/specification.md` @ `a284372921e4b8d4d7da66d58522741ffc133d69`, in diesem Lauf gelesen:
  SPEC-651, SPEC-652, SPEC-656, Anfang von SPEC-653 und SPEC-657, `PEP-CT-01` bis `PEP-CT-08`, SPEC-661 bis SPEC-673
- Slice-Plan und angenommene ADRs: keine vorhanden
- Berührte Kennungen: LH-FA-01 bis LH-FA-24, LH-QA-01 bis LH-QA-09, LH-RB-01 bis LH-RB-06

**Einschränkungen des Laufs:**

- Die Szenarien sind am Text hergeleitet. Es gibt keinen Code, an dem eines ausgeführt werden konnte.
- Die externen Quellen der Datenschutzprüfung (CNIL, SDM, BSI, DSGVO) wurden nicht nachgelesen. Geprüft ist die
  Umsetzung der Entscheidungen, nicht ihre rechtliche Richtigkeit.
- Der Skill schließt Lösungsvorschläge aus; der Auftrag dieses Laufs verlangt sie. Sie stehen getrennt im Abschnitt
  „Vorschläge“ und binden den Autor nicht.

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.2.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

Der Pfad ist in jeder Zeile `spec/lastenheft.md`, sofern nichts anderes steht.

### Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R4-1 | MEDIUM | Nur für das Tokenprofil ist gesagt, in welchen Referenzkompositionen es bestehen muss; für das Profil mit externer Entscheidung und das BLF-Profil fehlt das. Auch ein Verbot, ein nicht abgenommenes Profil als unterstützt auszuweisen, gibt es nur für den BLF, obwohl der externe Entscheidungsadapter unbedingt zum Lieferumfang gehört. Szenario: Der Lieferant weist das externe Profil nur am Proxy nach und verlangt dessen Abnahme; im Sidecar wird es danach ungeprüft eingesetzt. Rest von R3-1. | §1; LH-FA-16 | „wenn das Tokenprofil in allen drei“ (Z. 48); „wenn seine Pflichtfälle bestehen“ (Z. 47); „Ein nicht abgenommenes BLF-Profil darf nicht“ (Z. 58) | nein | Prüfmenge nicht bestimmt |
| R4-2 | MEDIUM | Das Glossar nimmt Kriterien, die das Bestehen von Pflichtfällen fordern, aus der Abnahmemenge aus. Das trifft auch Kriterien mit eigenem Inhalt, vor allem den Happy Path „Betrieb ohne Kubernetes“, und §1 zählt von den LH-FA-01 bis LH-FA-23 nur Pflichtfälle. Szenario: Alle drei Referenzkompositionen werden nur in Kubernetes geprüft; Secret-Wechsel und die vollen Pflichtfälle auf einem Linux-Host laufen nie, die Abnahmeregel ist trotzdem erfüllt. Folge der Behebung von R3-14. | Glossar; §1, LH-FA-16 | „Kriterien, die selbst das Bestehen von Pflichtfällen fordern“ (Z. 1031); „Gegeben: ein Linux-Host ohne Kubernetes-API“ (Z. 599) | nein | Prüfmenge nicht bestimmt |
| R4-3 | MEDIUM | Eine kürzere Frist hat keine Untergrenze, und offen ist, ob eine geänderte Frist für schon vorhandene Nachweise gilt. Was einen Löschvermerk „gültig“ macht, steht nirgends. Szenario: Ein Administrator stellt die Frist auf einen Tag; die Nachweise der letzten Monate werden gelöscht, und die Prüfung weist das als fristgerecht aus, sodass ein Auditor die Spurenbeseitigung nicht erkennt. | LH-QA-04, LH-FA-15 (DS-1, DS-2) | „Nach Ablauf der eingestellten Frist wird binnen 7 Tagen gelöscht“ (Z. 896); „ohne gültigen Löschvermerk“ (Z. 556) | nein | Messgröße ohne Grenzwert und Zuständigkeit |
| R4-4 | MEDIUM | Fristen, Leserechte und Leseprotokoll gelten nur in Ablagen, „die Open PEP selbst verwaltet“; was das ist und ob eine Referenzkomposition eine solche enthält, ist nicht bestimmt. Für andere Ablagen fehlt zudem eine Regel zum Löschvermerk, obwohl die Prüfung auf fehlende Einträge auch dort gilt. Szenario: Der Betreiber löscht in seiner Datenbank nach 90 Tagen, und die Prüfung meldet jeden Eintrag als Manipulation; oder der Lieferant liefert nur einen Adapter für fremde Ablagen, und die Löschprüfung aus LH-QA-04 ist nicht ausführbar. | LH-QA-04, LH-FA-15 (DS-2, DS-4); §1 | „In Ablagen, die Open PEP selbst verwaltet“ (Z. 893); „**Andere Ablagen:** Der Betreiber legt Fristen“ (Z. 904); „ohne der Ablage zu vertrauen“ (Z. 523) | nein | Lieferumfang nicht entschieden |
| R4-5 | MEDIUM | Der Kern von DS-4, das Protokoll jedes Lesezugriffs, hat kein Kriterium: Geprüft wird nur der verweigerte Abruf. Auch LH-QA-04 misst weder Leseprotokoll noch dessen Frist. Szenario: Ein Adapter protokolliert nur Verweigerungen; ein Berechtigter liest das Nutzungsprotokoll einer Person aus, es bleibt keine Spur, und alle Pflichtfälle bestehen. | LH-FA-15 (DS-4) | „jeder Lesezugriff über Open PEP wird“ (Z. 531); „Gegeben: ein Principal ohne Leserecht für Nachweise“ (Z. 558) | nein | Zusage ohne Akzeptanzkriterium |
| R4-6 | MEDIUM | Die Beschreibung verbietet jede Wiederholung desselben Kontexts für einen neuen Aufruf, geprüft wird nur ein „für eine andere Aktion“ wiederholter. Szenario: Ein abgefangener Kontext wird für dieselbe Aktion ein zweites Mal vorgelegt; die Prüfbibliothek prüft Signatur, Empfänger und Aktion und nimmt ihn an, und alle Pflichtfälle bestehen. Mit der Aufnahme der Prüfbibliothek in den Lieferumfang ist das eine Zusage des Projekts. | LH-FA-10 | „Eine Wiederholung desselben Kontexts für einen neuen Aufruf ist“ (Z. 368); „für eine andere Aktion wiederholter Kontext“ (Z. 378) | nein | Zusage ohne Akzeptanzkriterium |
| R4-7 | MEDIUM | Der Vertrag der externen Entscheidungsinstanz lässt offen, was mit einem Entzugssignal geschieht, das vor der zugehörigen Antwort oder bei einem anderen Replikat eintrifft; LH-FA-12 verlangt diese Festlegung je Profil. Szenario: Das Signal erreicht über den Lastverteiler Replikat B, der Zugriff läuft auf Replikat A; B kennt die `requestId` nicht und verwirft das Signal, und der Zugriff läuft bis zu 5 min weiter. | LH-FA-12, LH-QA-03 | `spec/specification.md` · „beendet den Zugriff mit dieser Kennung“; `spec/lastenheft.md` · „der Umgang mit getrennten Replikaten“ (Z. 419) | nein | Mitteilung ohne Reihenfolge und Replikate |
| R4-8 | LOW | Nicht erreichbare Replikate müssen nach dem einen Satz bis zur Abstimmung ausgeschlossen sein, nach der Tabelle dürfen sie ohne Kontakt noch 5 min freigeben. Der Satz davor löst das nur für den Zeitpunkt der verbindlichen Wirkung. | LH-FA-14, LH-QA-03 | „Nicht erreichbare oder veraltete Replikate“ (Z. 495); „Stand der Schutzkonfiguration ohne Kontakt“ (Z. 878) | nein | Fehlerverhalten nicht eindeutig |
| R4-9 | LOW | Die Anforderung enthält eine Bedingung an ihren eigenen Freigabevorgang. Nach `Accepted` ist der Satz keine prüfbare Eigenschaft von Open PEP mehr und nur noch per Change Request entfernbar. | LH-QA-04 | „liegt eine Datenschutzprüfung vor, bevor dieses Lastenheft“ (Z. 897) | nein | Arbeitsstand im Vertrag |
| R4-10 | LOW | Claims sollen erst nach der Signaturprüfung ausgewertet werden, der Schlüssel stammt aber aus der Quelle „des freigegebenen Ausstellers“, der bei mehreren Ausstellern nur aus dem noch ungeprüften Token hervorgeht. | LH-FA-02 | `spec/specification.md` · „erst danach werden Claims ausgewertet“ | nein | Ablauf in sich widersprüchlich |
| R4-11 | LOW | Die Architektur führt keinen Driving Port, über den ein Prüfer Nachweise liest oder prüft oder ein Betreiber eine Löschausnahme setzt. „berechtigt lesen“ steht allein am Driven Port, also beim Adapter der Ablage. | LH-FA-15, LH-QA-04 | `spec/architecture.md` · „berechtigt lesen, fristgerecht löschen“; `ARC-011`, `ARC-012` | nein | Nachrangiges Stratum weicht ab |
| R4-12 | LOW | Die neuen Teile sind nicht überall nachgezogen: `ARC-021` steht in der Komponententabelle, hat aber keinen Kasten im Diagramm; die Prüfbibliothek gehört zum Lieferumfang, fehlt aber in der Aufzählung des Frameworks in §1 und im Glossar; die vorgeschlagene ADR liefert sie, schärft aber nur bis `ARC-020` und nennt LH-FA-10 nicht im Bezug. | §1, LH-FA-10; [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md) | „Kern, Anwendungsschicht, Ports, Adapter und Testkit; ohne“ (Z. 1040); `spec/architecture.md` · „eine Zeile je Kasten des Diagramms“; ADR · „`ARC-009` bis `ARC-020`“ | nein | Nachrangiges Stratum weicht ab |
| R4-13 | LOW | Die Spezifikation hat neue Festlegungen in ihre committete Zeile „Initiale Fassung“ hineingeschrieben statt eine Zeile anzufügen. Die Architektur trägt als letzte Änderung den 2026-12-31, wurde aber am 2027-01-01 geändert. | `v7.2.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation, §Ziel-Form: Architektur-Sicht | `spec/specification.md` · „zur Token-Signatur, zur externen“; `spec/architecture.md` · „**Letzte Änderung:** 2026-12-31“ | ja — `git diff`; kein vorhandenes Gate | Frische-Marker nicht fortgeschrieben |
| R4-14 | LOW | Das Kriterium zur Umleitung hat zwei Lesarten: Ob Token und Sicherheitskontext auch dann nicht gesendet werden, wenn für das neue Ziel eine eigene Entscheidung vorliegt, bleibt offen. | LH-FA-07 | „ihr nicht ohne eigene Entscheidung und sendet“ (Z. 281) | nein | Kriterium in sich widersprüchlich |
| R4-15 | LOW | Für Betriebslogs ohne Bezug zu einem Mandanten, etwa beim Start, ist keine Frist bestimmt. Das Leseprotokoll verlangt eine „Person“, obwohl auch technische Principals lesen können. | LH-QA-04, LH-FA-15 (DS-4, DS-6) | „vom Betreiber je Mandant einstellbar“ (Z. 894); „mit Person, Zeitpunkt und Umfang“ (Z. 532) | nein | Glossar deckt Begriffe nicht |
| R4-16 | INFO | Die Datenschutzprüfung stammt nach eigener Angabe vom selben Lauf, der die Texte bearbeitet hat, und ist keine unabhängige Prüfung. Nach Wortlaut ist die Bedingung in LH-QA-04 erfüllt; ob das genügt, entscheidet der Auftraggeber. | LH-QA-04 | `docs/reviews/2026-12-31-datenschutz-standardfristen.md` · „keine unabhängige Prüfung“ | nein | Abnahmezuständigkeit nicht benannt |
| R4-17 | INFO | Nach 5 min ohne Konfigurationsquelle verweigern alle Replikate, während der Ausfall der Schlüsselquelle 1 h überbrückt wird. Das ist sicher und widerspruchsfrei, macht aber die Konfigurationsquelle zur engsten Verfügbarkeitsgrenze. | LH-QA-03 | „höchstens 5 min, danach Verweigerung“ (Z. 878) | nein | Folge eines Grenzwerts |
| R4-18 | INFO | Die Spezifikation legt das Verfahren für den weitergegebenen Sicherheitskontext (LH-FA-10) sowie für Veränderungsschutz und Löschvermerk (LH-FA-15) noch nicht fest. Ein Widerspruch besteht nicht; für `Accepted` ist es nicht erforderlich. | LH-FA-10, LH-FA-15 | `spec/specification.md` §1, §2 | nein | Technische Festlegung fehlt |

### Vorschläge

Auf Wunsch des Auftrags, unverbindlich. „AG“ nennt, ob der Auftraggeber entscheiden muss.

| ID | Vorschlag | AG |
|---|---|---|
| R4-1 | In §1 je Schutzprofil die Referenzkompositionen nennen, oder die Abnahme je Paar aus Profil und Komposition aussprechen; das Ausweisverbot auf jedes nicht abgenommene Paar beziehen. | ja |
| R4-2 | Nur den selbstbezüglichen Teil ausnehmen, oder in §1 „und LH-FA-16 und LH-FA-19 erfüllt sind“ ergänzen. | nein |
| R4-3 | Untergrenze festlegen; Verkürzung nur für neue Nachweise oder mit eigenem Vermerk; der Löschvermerk nennt Umfang, angewandte Frist und deren letzte Änderung. | ja |
| R4-4 | „selbst verwaltet“ im Glossar bestimmen; festlegen, dass mindestens eine Referenzkomposition eine solche Ablage enthält; für andere Ablagen einen Löschvermerk über Open PEP vorsehen oder die Grenze der Prüfung ausweisen. | ja, zum Lieferumfang |
| R4-5 | Happy Path ergänzen: berechtigter Abruf gelingt und ist mit Principal, Zeitpunkt und Umfang protokolliert. | nein |
| R4-6 | Negative ergänzen: bereits verwendeter Kontext für dieselbe Aktion wird abgewiesen; in der Spezifikation sagen, wo sich die Bibliothek verwendete Kontexte merkt. | nein |
| R4-7 | In `SPEC-023` frühe Signale, Wiederholung und Verteilung an alle Replikate festlegen. | nein |
| R4-8 | „sobald die Änderung verbindlich wirksam ist“ ergänzen. | nein |
| R4-9 | Satz vor `Accepted` streichen; der Bericht belegt die Prüfung. | nein |
| R4-10 | Aussteller und Schlüsselkennung als Auswahlhilfe ausnehmen, die erst nach der Signaturprüfung als bestätigt gilt. | nein |
| R4-11 | Port für Nachweisabruf, Prüfung und Löschausnahme vorsehen oder `ARC-011` erweitern. | nein |
| R4-12 | Diagramm, Glossar, §1 sowie `Schärft:` und `Bezug:` der ADR nachziehen, solange sie `Proposed` ist. | nein |
| R4-13 | Historienzeile anfügen und Datum fortschreiben. | nein |
| R4-14 | In zwei Aussagen trennen: keine automatische Folge; Weitergabe nur an ein gebundenes, entschiedenes Ziel. | nein |
| R4-15 | Installationsweite Frist nennen; „Principal“ statt „Person“. | nein |

### Stand der Findings aus r3

Zeilen beziehen sich auf den heutigen Text. „Rest“ nennt, wo der verbliebene Teil gezählt wird.

| ID | Stand | Beleg am heutigen Text |
|---|---|---|
| R3-1 | teilweise | Z. 47 bis 50 regeln die Abnahme je Profil und als Ganzes, einschließlich LH-QA, LH-RB und LH-FA-24. Rest: R4-1 |
| R3-2 | behoben | Z. 998 „bei der eingebetteten Integration auch im Server der Anwendung mit dem Nachweis nach LH-FA-16“; Z. 715 bindet den Filter an den Umfang; `spec/architecture.md` §2 ebenso |
| R3-3 | behoben | Drei Negative in Z. 117 bis 123 (Signatur, Aussteller und Algorithmus, Claims mit Lebensdauer und Zeitbezug); Algorithmen in `SPEC-024` |
| R3-4 | behoben | Vier Kriterien: Z. 232 Zugriffskennung, Z. 280 bis 283 Umleitung und Wiederholung, Z. 506 Rollback, Z. 556 Veränderung |
| R3-5 | behoben | Happy Path in Z. 274 „Open PEP meldet dem BLF das Ende“; vereinbar mit Open IAM SPEC-652 Nr. 2 (`CLOSED`) |
| R3-6 | behoben | Z. 413 bis 416 binden die Gültigkeit an das frühere Ende und regeln Signale; Tabelle Z. 879 und 880; Kriterien Z. 445 und 447. Neue Frage nur in der Spezifikation: R4-7 |
| R3-7 | behoben | Tabelle Z. 878 mit 5 min; Negative in Z. 508. Neue Unschärfe: R4-8 |
| R3-8 | behoben | Z. 338 bis 341 teilen zu: Open PEP prüft dokumentierte Wege, der Betreiber meldet andere; Messbeginn in Z. 877; Port `ARC-022` |
| R3-9 | behoben | Prüfbibliothek in Z. 38, Z. 365 und Z. 379; für andere Plattformen ist das Verfahren zu beschreiben (Z. 366). Neue Lücke: R4-6 |
| R3-10 | behoben | Z. 894 „vom Betreiber je Mandant einstellbar“ mit Standardwerten; beide README nennen die Fristen nicht mehr als offen. Neue Lücken: R4-3, R4-4 |
| R3-11 | behoben | Z. 854 bis 860: Differenz der Perzentile, feste Antwortzeit, Lauf mit simuliertem BLF; Z. 849 und 850 4 KiB „in Anfrage und Antwort“. Den Prozessor legt der Auftraggeber vor der ersten Messung fest |
| R3-12 | behoben | Z. 421 „Im Profil mit externer Entscheidung und im BLF-Profil“ |
| R3-13 | behoben | Z. 724 Relativsatz umgestellt, Z. 725 Uploads mit Grenzen für Dauer und Übertragungsrate, Z. 736 Ergebnis ausgeschrieben |
| R3-14 | behoben | Z. 1029 bis 1032 definieren Schutz- und Pflichtprofil, Pflicht- und Vertragsfall; Textsuche nach „lokales Profil“, „Tokenprofile“ und „tokenbasierte Variante“ ohne Treffer. Neue Folge: R4-2 |
| R3-15 | behoben | Z. 51 und 52 für eigene Kompositionen; Z. 582 „bei der Referenzkomposition vom Projekt, sonst vom Betreiber“ |
| R3-16 | behoben | Z. 277 „Open PEP leitet diesen Zugriff nicht weiter“ |
| R3-17 | behoben | Z. 875 „Zeitpunkt, ab dem jedes damit signierte Token abgelehnt wird“; Z. 877 „erkannt, gesperrt und gemeldet“ |
| R3-18 | behoben | Z. 884 „im Betrieb die vertragliche Frist des BLF“, 60 s nur in der Abnahme |
| R3-19 | behoben | Z. 635 bis 637 „erst als aktuell, wenn ihre Quelle seit dem Start erreicht wurde“ |
| R3-20 | behoben | Z. 37 „die übrigen Adapter, die seine Referenzkompositionen brauchen“; Vertrag in `SPEC-023` |
| R3-21 | behoben | `spec/architecture.md` §1 „als eigenes Programm oder als Teil der geschützten Anwendung“; Sequenz mit „ordentliches Ende melden“ |
| R3-22 | offen (INFO) | `harness/sensors/environment-check.md` sagt weiter „LH-QA-09 ist insoweit nicht belegt“; kein Mangel des Lastenhefts |
| R3-23 | offen (INFO) | Die Schnittstellenregressionen stehen unverändert ab Z. 692; keine Aktion erwartet |

Damit sind von 23 Findings 20 behoben, 1 teilweise behoben (R3-1) und 2 offen (R3-22, R3-23, beide INFO). Von den in r3
fortgeführten älteren Findings ist F-25 behoben (`harness/conventions.md` §Versionsstellen des Lastenhefts) und R2-18
behoben (`SPEC-025`: 64 KiB je Zugriff und Richtung, bei 1000 Zugriffen rund 125 MiB). F-29 bleibt als INFO offen.

### Umsetzung von DS-1 bis DS-6

| ID | Stand | Beleg und Lücke |
|---|---|---|
| DS-1 | umgesetzt | Z. 895: 180 Tage, länger nur mit dokumentiertem Zweck; Messung in Z. 908. Offen ist die Untergrenze: R4-3 |
| DS-2 | teilweise | Z. 529 und 530 mit Kriterien in Z. 554 und 556. Gültigkeit des Vermerks offen (R4-3), andere Ablagen nicht erfasst (R4-4) |
| DS-3 | umgesetzt | Z. 898 bis 900: benannt, befristet, begründet, protokolliert; Messung in Z. 908 |
| DS-4 | teilweise | Z. 530 bis 532. Kein Kriterium für das Protokoll erlaubter Lesezugriffe (R4-5), „Person“ (R4-15), kein Port (R4-11) |
| DS-5 | umgesetzt | Z. 901 bis 903; Messung mit markierten Personenkennungen und Netzadressen in Z. 906 |
| DS-6 | umgesetzt | Z. 894; Messung mit zwei Mandanten in Z. 908. Logs ohne Mandantenbezug offen: R4-15 |

Einen Widerspruch zwischen LH-FA-15 und LH-QA-04 gibt es nicht; die Fundstellen im Abschnitt „Entscheidung“ der
Datenschutzprüfung stimmen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ID-Schema, Gliederung, vier Blöcke je LH-FA | geprüft, ohne Befund |
| Decken-Regel in `spec/` (ADR, Slice, Welle, abwärts gerichtete Verweise) | per Textsuche geprüft, ohne Befund; im Lastenheft stehen die Wörter nur im Verbot in §7 |
| Technische Festlegung im falschen Stratum | geprüft, ohne Befund; Algorithmen, Felder und Puffergrößen stehen in der Spezifikation |
| Fail-open, Zugriff ohne Eröffnung, Rechte aus ungeprüfter Quelle, Geheimnis in der Ausgabe | geprüft, kein Satz verlangt oder erlaubt es |
| LH-FA-01, LH-FA-03 bis LH-FA-06, LH-FA-08, LH-FA-09, LH-FA-11, LH-FA-13, LH-FA-17 bis LH-FA-24 | geprüft, ohne eigenen Befund; LH-FA-19 mit R3-23 |
| LH-QA-01, LH-QA-02, LH-QA-05 bis LH-QA-09, LH-RB-01 bis LH-RB-06 | geprüft, ohne eigenen Befund; LH-QA-09 mit R3-22 |
| Fristen in LH-FA-09, LH-FA-12, LH-FA-14, LH-FA-18 gegen die Tabelle in LH-QA-03 | geprüft, ohne Befund außer R4-8 |
| `spec/specification.md` gegen das Lastenheft | geprüft; Befunde R4-7, R4-10, R4-13; keine Erweiterung einer Zusage gefunden |
| `spec/architecture.md` gegen das Lastenheft | geprüft; Befunde R4-11 bis R4-13 |
| `docs/plan/adr/` | geprüft; Entscheidung und Lastenheft stimmen überein; Befund R4-12 |
| Meldung des Endes, Gültigkeit und 60 s gegen Open IAM SPEC-651, SPEC-652 und SPEC-666 | geprüft, ohne Widerspruch |
| `harness/conventions.md`, neuer Abschnitt zu den Versionsstellen | geprüft, ohne Befund; er steht als eigener Abschnitt neben dem Adaptions-Block, den das Regelwerk dafür nennt, ohne erkennbare Folge |
| `README.md` und `README.de.md` | geprüft, inhaltsgleich und mit dem Lastenheft vereinbar |
| Suppression und Gate-Lockerung im Diff | geprüft, ohne Befund |

## Summary

| Kategorie | Neu | Fortbestehend | Anzahl |
|---|---|---|---|
| HIGH | 0 | 0 | 0 |
| MEDIUM | 7 | 0 | 7 |
| LOW | 8 | 0 | 8 |
| INFO | 3 | 3 | 6 |

Fortbestehend zählen F-29, R3-22 und R3-23. Der Rest von R3-1 ist unter R4-1 gezählt.

**Finding-Klassen dieses Laufs:** Prüfmenge nicht bestimmt · Messgröße ohne Grenzwert und Zuständigkeit · Lieferumfang
nicht entschieden · Zusage ohne Akzeptanzkriterium · Mitteilung ohne Reihenfolge und Replikate · Fehlerverhalten nicht
eindeutig · Arbeitsstand im Vertrag · Ablauf in sich widersprüchlich · Nachrangiges Stratum weicht ab · Frische-Marker
nicht fortgeschrieben · Kriterium in sich widersprüchlich · Glossar deckt Begriffe nicht · Abnahmezuständigkeit nicht
benannt · Folge eines Grenzwerts · Technische Festlegung fehlt

„Zusage ohne Akzeptanzkriterium“ tritt im vierten Lauf in Folge auf (zuletzt R3-3 bis R3-5, jetzt R4-5 und R4-6). Die
Pflege-Regel des Skills ist damit weiter einschlägig.

## Verdikt

**Merge-blockierend:** ja für den Wechsel auf `Accepted`, nein für das Weiterführen und Committen als `Draft`.

Das Lastenheft ist noch nicht reif für `Accepted`, aber nahe daran. Von den zehn MEDIUM aus r3 sind
neun behoben und eines teilweise. Die neuen MEDIUM betreffen überwiegend Text, der seit r3 hinzugekommen ist. Ein HIGH
liegt nicht vor.

**Textmangel, ohne Sachentscheidung behebbar:**

- vor `Accepted`: R4-2, R4-5 und R4-6; sinnvoll im selben Zug die LOW am Lastenheft (R4-8, R4-9, R4-12, R4-14, R4-15)
- unabhängig von `Accepted`, weil nicht im Lastenheft: R4-7, R4-10, R4-11 und R4-13

**Entscheidung des Auftraggebers:**

- R4-1: In welchen Referenzkompositionen müssen das externe und das BLF-Profil bestehen?
- R4-3: Untergrenze der Aufbewahrungsfrist und Wirkung einer Verkürzung auf vorhandene Nachweise
- R4-4: Gehört eine selbst verwaltete Nachweisablage zum Lieferumfang?
- R4-16: Genügt die vorliegende Datenschutzprüfung?
- danach `Accepted` selbst; nach `harness/conventions.md` wird die Version dabei `1.0.0`

**Keine Voraussetzung für `Accepted`:** Der Referenzprozessor, weil LH-QA-02 seine Festlegung ausdrücklich bis zur
ersten Messung aufschiebt, und die Annahme von
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md), weil sie im Rang unter dem Lastenheft steht.

**Gate-Lauf:** `make gates` am 2027-01-01 mit diesem Bericht im Arbeitsbaum: grün, Exit-Code 0.
`environment-check` 5 von 5 Pflicht-Werkzeugen, `baseline-verify` v7.2.0 mit 58 Dateien, `d-check`
31 Dateien mit 0 Befunden.

**Übergabe:** Findings gehen an den Autor des Lastenhefts, die vier Entscheidungen an den Auftraggeber. Eine
Slice-Closure gibt es nicht, die Finding-Klassen bleiben vorerst nur hier. Dieser Report ist ein **Lauf-Beleg** (Audit:
dieser Stand, dieser Skill, dieses Modell, dieses Verdikt). Er ersetzt keine Verifikation; DoD- und Spec-Konformität
prüft der Verifier separat (Modul 11).
