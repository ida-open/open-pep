# Review-Report: Lastenheft Open PEP 0.1.0 (Draft), Folgelauf r3 — 2026-12-31

**Review-Art:** Plan — geprüft wird das Vertrags-Stratum selbst, vor jeder Umsetzung. Maßstab sind Regelwerk, Vorlage,
innere Widerspruchsfreiheit und der externe BLF-Vertrag. Prüffrage: Ist das Lastenheft reif für `Accepted`?

**Gegenstand:** `spec/lastenheft.md`, Version 0.1.0, Status `Draft`, ganzes Dokument, Arbeitsbaum über Commit `1b1c4f9`
(Änderungen nicht committet).

- SHA-256 des bewerteten Stands: `c5bb63ee6b05d2fb287f6c1acd7f2da3662407a3497bccacbe50135a8ba941b3`
- Während des Laufs änderte sich Zeile 7 (Name des Auftraggebers). Der Kopf wurde neu gelesen, F-25 am neuen Text
  bewertet.
- Vorgänger: `docs/reviews/2026-12-31-lastenheft.md` (F-1 bis F-30) und `docs/reviews/2026-12-31-lastenheft-r2.md`
  (R2-1 bis R2-18)

**Skill:** `.harness/skills/reviewer.md`, Version 2, SHA-256 `78dde672…65c7b` ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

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
  `regelwerk/grundlagen-referenz-richtung.md`, `regelwerk/grundlagen-source-precedence.md` §Spec-Stratifizierung
- `v7.2.0` · `templates/spec/lastenheft.template.md`
- `AGENTS.md` (Hard Rules), `harness/conventions.md`, `harness/sensors/environment-check.md`
- Auf Widerspruch gelesen: `spec/specification.md` (`ab30b672…`), `spec/architecture.md` (`4c03d03a…`), `README.md`
  (`249123de…`), `README.de.md` (`0bf7d601…`) und die vorgeschlagene
  [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md) (`5ab02150…`, Status `Proposed`)
- BLF-Vertrag: Open IAM `spec/specification.md` @ `a284372921e4b8d4d7da66d58522741ffc133d69`, dort SPEC-647, SPEC-650
  bis SPEC-656, SPEC-659 und SPEC-661 bis SPEC-673
- Slice-Plan und angenommene ADRs: keine vorhanden
- Berührte Kennungen: LH-FA-01 bis LH-FA-24, LH-QA-01 bis LH-QA-09, LH-RB-01 bis LH-RB-06

**Einschränkungen des Laufs:**

- Die Szenarien sind am Text hergeleitet. Es gibt keinen Code, an dem eines ausgeführt werden konnte.
- Der Skill schließt Lösungsvorschläge aus; der Auftrag dieses Laufs verlangt sie. Sie stehen deshalb getrennt von den
  Findings im Abschnitt „Vorschläge“ und binden den Autor nicht.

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
| R3-1 | MEDIUM | Für die Abnahme eines Schutzprofils sind allein seine Pflichtfälle maßgeblich, und Pflichtfälle sind nur Kriterien aus LH-FA-01 bis LH-FA-23. LH-FA-24 und fast alle LH-QA und LH-RB haben damit keine geregelte Wirkung auf die Abnahme; wann Open PEP als Ganzes abgenommen ist, steht nur als Verneinung da. Szenario: Alle Pflichtfälle des Tokenprofils bestehen, die p99-Latenz liegt bei 80 ms und das Testkit fehlt; der Lieferant verlangt die Abnahme und beruft sich auf §1. | §1; LH-FA-24, LH-QA-02, LH-QA-04, LH-RB-06 | „Maßgeblich sind seine Pflichtfälle“ (Z. 44); „Akzeptanzkriterium aus LH-FA-01 bis LH-FA-23“ (Z. 957) | nein | Prüfmenge nicht bestimmt |
| R3-2 | MEDIUM | LH-RB-06 legt protokollgebundene Pflichtprüfungen ausnahmslos in den Driving Adapter und sperrt das Profil ohne dessen Nachweis. LH-FA-16 weist dieselben Prüfungen bei der eingebetteten Integration dem Server der Anwendung und den Nachweis dem Betreiber zu. Ob der gelieferte Filter ein „HTTP-Adapter“ mit dem Pflichtumfang aus LH-FA-20 ist, bleibt ebenfalls offen. Szenario: Der Filter kann widersprüchliche Längenangaben nicht sehen und weist die Fähigkeit nicht nach; nach LH-RB-06 ist die Pflichtvariante gesperrt, nach LH-FA-16 freigebbar. Rest von R2-5. | LH-RB-06, LH-FA-16, LH-FA-20 | „Pflichtprüfungen liegen im Driving Adapter; er weist sie als Fähigkeit nach“ (Z. 925); „leistet dort dieser Server“ (Z. 519); ebenso ohne Ausnahme `spec/architecture.md` · „Protokollgebundene Prüfungen“ (Z. 112) | nein | Architekturvorgabe widerspricht Anforderung |
| R3-3 | MEDIUM | Kein Kriterium von LH-FA-02 prüft eine ungültige Signatur, einen fremden Aussteller, einen unzulässigen Algorithmus, fehlende Claims oder eine zu lange Lebensdauer. Da nur Akzeptanzkriterien Pflichtfälle sind, fehlen diese Fälle auch dem Testkit. Szenario: Ein Adapter wählt den Schlüssel nach seiner Kennung aus, prüft aber die Signatur nicht; ein selbst geschriebenes, nicht abgelaufenes Token mit richtiger Audience gilt, und alle Pflichtfälle bestehen. | LH-FA-02, LH-FA-24 | „ein ID-Token, abgelaufenes Token oder falsche Audience“ (Z. 110) gegen „Aussteller, Zielgruppe, Signatur, Gültigkeit“ (Z. 95) | nein | Zusage ohne Akzeptanzkriterium |
| R3-4 | MEDIUM | Weitere Sicherheitszusagen haben keinen Pflichtfall: Schutz der Nachweise gegen unbemerkte Veränderung (LH-FA-15), automatische Wiederholung und Umleitung (LH-FA-07), Rollback nach einem Entzug (LH-FA-14, LH-FA-18), doppelte Zugriffskennung über Replikate (LH-FA-06). Szenario: Das Ziel antwortet mit einer Umleitung, der Adapter folgt ihr mit demselben Token auf einen nicht entschiedenen Pfad; kein Kriterium schlägt an. | LH-FA-06, LH-FA-07, LH-FA-14, LH-FA-15, LH-FA-18 | „Sie müssen gegen unbemerkte Veränderung“ (Z. 481); „Automatische Wiederholungen und Umleitungen“ (Z. 232); „Rollback darf keine inzwischen verbindlich entzogene Freigabe“ (Z. 461); „keine Zugriffskennung doppelt vergeben“ (Z. 210) | nein | Zusage ohne Akzeptanzkriterium |
| R3-5 | MEDIUM | Die Meldung des ordentlichen Endes ist jetzt Pflicht, geprüft wird aber nur der nicht genutzte Zugriff nach unklarer Eröffnung; auch die Tabelle in LH-FA-19 enthält den Fall nicht. Szenario: Ein Adapter meldet das normale Ende nie. Beim BLF läuft der Zugriff ab, die Beendigung bleibt unverifiziert, und jede neue Erlaubnis für dasselbe Paar aus Subjekt und Ressource wird abgelehnt; alle Pflichtfälle bestehen. Rest von F-5. | LH-FA-07, LH-FA-19; Open IAM SPEC-652 Nr. 2, SPEC-653 Nr. 4 und Nr. 5 c | „Das ordentliche Ende jedes eröffneten Zugriffs meldet“ (Z. 243); „meldet das Ende des nicht genutzten Zugriffs“ (Z. 259) | nein | Zusage ohne Akzeptanzkriterium |
| R3-6 | MEDIUM | Für das Profil mit externer Entscheidung ist der Entzug nicht bestimmt. Die Gültigkeit endet nach höchstens 5 min, ohne Bindung an den Ablauf des Tokens; für Invalidierungssignale verweist der Text auf einen „jeweiligen Vertrag“, die Tabelle hat keine Zeile dafür, und kein Kriterium behandelt es. Szenario: Ein Token läuft 10 s nach Beginn eines Stroms ab, die Übertragung läuft fast 5 min weiter; oder die Entscheidungsinstanz widerruft, und der PEP reagiert erst am Ende der Gültigkeit. Rest von R2-1. | LH-FA-12, LH-QA-03 | „Im Profil mit externer Entscheidung und im“ (Z. 387); „Gültigkeit einer externen Entscheidung“ (Z. 818) | nein | Messgröße ohne Grenzwert und Zuständigkeit |
| R3-7 | MEDIUM | Nicht erreichbare oder veraltete Replikate müssen ausgeschlossen sein, es fehlt aber eine Grenze, wie lange ein Replikat ohne Kontakt zur Konfigurationsquelle seinen Stand für aktuell halten darf. Szenario: Ein Sidecar verliert die Verbindung, eine Route wird verengt; er kennt die Änderung nicht und gibt stundenlang nach altem Stand frei. LH-FA-14 ist verletzt, ohne dass eine Frist sagt, ab wann er hätte sperren müssen. Rest von R2-1. | LH-FA-14, LH-FA-18, LH-QA-03 | „Nicht erreichbare oder veraltete Replikate müssen“ (Z. 460); Tabelle ab Z. 809 ohne Zeile zum Konfigurationsstand | nein | Messgröße ohne Grenzwert und Zuständigkeit |
| R3-8 | MEDIUM | Open PEP muss einen neu entstandenen Umgehungsweg binnen 5 min ab Entstehen erkennen, obwohl solche Wege außerhalb seiner Sicht liegen können. Wer die Prüfung ausführt oder das Signal liefert, ist nicht zugewiesen; die Architektur führt keinen Port dafür. Szenario: Eine Netzwerkregel wird gelöscht, ein fremder Pod erreicht das Ziel direkt; der Sidecar kann das von innen nicht feststellen, und Lieferant und Betreiber verweisen aufeinander. | LH-FA-09, LH-QA-03 | „Open PEP erkennt das, sperrt die betroffenen Freigaben“ (Z. 329); „binnen 5 min erkannt“ (Z. 817); `spec/architecture.md` §3, `ARC-009` bis `ARC-020` ohne LH-FA-09 | nein | Kriterium außerhalb der Systemgrenze |
| R3-9 | MEDIUM | Das Negative von LH-FA-10 prüft einen „Prüfweg“, den Open PEP dem Backend bereitstellt. Weder die Beschreibung noch der Lieferumfang in §1 noch die Architektur kennen ihn. Szenario: Geliefert wird nur ein signierter Header ohne Prüfmittel; das Kriterium ist nicht ausführbar, und ein Backend ohne JVM weiß nicht, womit es Wiederholungen erkennen soll. Folge der Behebung von F-15. | LH-FA-10; §1 | „Wenn: der Prüfweg, den Open“ (Z. 352); „Das Projekt liefert Adapter für HTTP“ (Z. 36) | nein | Lieferumfang nicht entschieden |
| R3-10 | MEDIUM | Für selbst verwaltete Ablagen sind 400 und 30 Tage feste Werte, nicht Höchst- oder Standardwerte. Beide README nennen die Fristen als noch offen (Datenschutzprüfung), das Lastenheft nicht. Szenario: Ein Betreiber muss personenbezogene Nachweise nach 90 Tagen löschen; stellt er das ein, erfüllt Open PEP LH-QA-04 nicht mehr. Rest von R2-4. | LH-QA-04, LH-FA-15 | „werden Durchsetzungsnachweise 400 Tage und Betriebslogs 30 Tage aufbewahrt“ (Z. 832); `README.de.md` · „Aufbewahrungsfristen brauchen noch eine Datenschutzprüfung“ (Z. 85) | nein | Messgröße ohne Grenzwert und Zuständigkeit |
| R3-11 | LOW | Das Messverfahren lässt Rechenweg und Umgebung offen: ob p95 und p99 aus der Differenz der Perzentile oder je Anfrage gebildet werden, wie die Antwortzeit der Entscheidungsinstanz abgezogen wird, ob 4 KiB für Anfrage, Antwort oder beide gelten. Der Prozessor wird nur dokumentiert, nicht festgelegt; ein Lauf im BLF-Profil fehlt in der Messmethode. Rest von R2-3. | LH-QA-02 | „die Differenz zum direkten Aufruf desselben Ziels“ (Z. 797); „Messumgebung und Prozessor sind im Nachweis dokumentiert“ (Z. 800) | nein | Messverfahren nicht eindeutig |
| R3-12 | LOW | „In beiden“ hat keinen eindeutigen Bezug: Der Satz davor nennt nur das Tokenprofil, gemeint sind wohl die zwei anderen Profile aus Z. 387. Nach Wortlaut bleibt unklar, für welche Profile der Verlust der Aktualität sperrt. | LH-FA-12 | „In beiden muss Verlust der erforderlichen Aktualität“ (Z. 393) | nein | Bezug beim Umformulieren verloren |
| R3-13 | LOW | Drei Unschärfen im HTTP-Umfang: Der Relativsatz kann sich auf Ereignisströme statt auf gestreamte Antworten beziehen; optionale Uploads „ohne Begrenzung des Body“ widersprechen den verbindlichen Größengrenzen in LH-QA-08; das erste Boundary nennt als Ergebnis nur, dass die Grenze „eingehalten“ wird, nicht Abweisung oder Abbruch. | LH-FA-20, LH-QA-08 | „außer Ereignisströmen, die spätestens mit der Gültigkeit“ (Z. 668); „Uploads ohne Begrenzung des Body“ (Z. 669); „die dokumentierte Grenze wird eingehalten“ (Z. 680); „verbindliche Grenzen für Nachrichtengröße“ (Z. 859) | nein | Mindestumfang nicht überschneidungsfrei |
| R3-14 | LOW | Begriffe sind noch nicht einheitlich: „Schutzprofil“ ist in §1 eines von drei, im Glossar eine Kombination je Schutzbereich; LH-RB-01 nennt Tokens ein „Pflichtprofil“; „lokales Profil“, „Tokenprofile“ und „tokenbasierte Variante“ stehen neben „Tokenprofil“; „Vertragsfall“ steht undefiniert neben „Pflichtfall“. Kriterien wie „alle anwendbaren Pflichtfälle bestehen“ sind nach Glossar selbst Pflichtfälle. Rest von F-7. | Glossar; §1, LH-FA-06, LH-FA-13, LH-FA-16, LH-RB-01, LH-RB-02 | „und Fristen für einen Schutzbereich“ (Z. 955); „sind Pflichtprofil; Keycloak“ (Z. 879); „konfigurierte lokale Profil“ (Z. 441); „Die tokenbasierte Variante“ (Z. 889) | nein | Glossar deckt Begriffe nicht |
| R3-15 | LOW | Zwei Zuständigkeiten passen nicht zum Vorgang: Über nicht anwendbare Pflichtfälle entscheidet auch für fremde Kompositionen der Auftraggeber des Projekts, obwohl deren Betreiber den Nachweis führt. Umgekehrt verlangt das Boundary der eingebetteten Referenzkomposition einen Nachweis „des Betreibers“, den es bei der Abnahme nicht gibt. | §1, LH-FA-16 | „gibt der Auftraggeber mit Begründung frei“ (Z. 45); „liegt der Nachweis des Betreibers vor“ (Z. 530) | nein | Abnahmezuständigkeit nicht benannt |
| R3-16 | LOW | Offen ist, ob nach geklärtem Stand noch weitergeleitet werden darf: „leitet nicht ungeklärt weiter“ lässt es zu, die Beschreibung und das Ende des „nicht genutzten Zugriffs“ sprechen dagegen; die Spezifikation verweigert (LH-FA-07.a Nr. 4). | LH-FA-07 | „Open PEP leitet nicht ungeklärt weiter“ (Z. 259); „Ablehnung, unklarer Ausgang oder“ (Z. 239) | nein | Kriterium in sich widersprüchlich |
| R3-17 | LOW | Das Messende beim zurückgezogenen Schlüssel ist die „erste Ablehnung“ und hängt davon ab, wann der nächste Aufruf kommt. Beim verlorenen Nachweis nennt der Grenzwert das Erkennen, das Messende aber Sperre und Meldung. | LH-QA-03 | „erste Ablehnung eines damit signierten Tokens“ (Z. 815); „binnen 5 min erkannt“ (Z. 817) | nein | Messverfahren nicht eindeutig |
| R3-18 | LOW | Der Übergang zur unbekannten Wirkung ist doppelt bestimmt: LH-FA-12 nennt die vertragliche Frist des BLF, die Tabelle feste 60 s, den heutigen Wert des BLF. Ändert dieser ihn, gelten zwei Fristen. Rest von F-6. | LH-FA-12, LH-QA-03; Open IAM SPEC-666 | „bis zur vertraglichen Frist aus“ (Z. 407); „danach im Betrieb unbekannte Wirkung“ (Z. 822) | nein | Fristende doppelt bestimmt |
| R3-19 | LOW | Beim Neustart während eines Ausfalls der Schlüsselquelle ist nicht gesagt, ob zuvor abgerufene Schlüssel innerhalb der einen Stunde als „aktuell“ zählen oder das Profil nicht bereit ist. | LH-FA-18, LH-QA-03 | „Schutzkonfiguration noch nicht aktuell“ (Z. 599); „höchstens 1 h überbrückt“ (Z. 816) | nein | Fehlerverhalten nicht eindeutig |
| R3-20 | LOW | Der Lieferumfang nennt keine Adapter für Schlüsselquelle, Nachweisablage, Konfiguration und Auflagen, obwohl die Referenzkompositionen sie brauchen; für die „externe Entscheidungsinstanz“ fehlt auch in der Spezifikation jede Angabe zu Vertrag oder Protokoll. | §1; LH-FA-05, LH-FA-08 | „lokale und für eine externe Entscheidungsinstanz“ (Z. 37) | nein | Lieferumfang nicht entschieden |
| R3-21 | LOW | Die Architektur folgt zwei Änderungen noch nicht: Eine Komposition ist dort stets ein lauffähiges Programm, „keine Bibliothek“, während die eingebettete Integration nach §1 Teil der Anwendung ist; der Ablauf zu LH-FA-07 endet ohne die Meldung des Endes an den BLF. | §1, LH-FA-07 | `spec/architecture.md` · „Komposition verbindet es mit Adaptern zu einem lauffähigen Programm“ (Z. 28), „ein Programm je Referenzkomposition“ (Z. 110), Sequenz ab Z. 155 | nein | Nachrangiges Stratum weicht ab |
| R3-22 | INFO | Das Repo erfüllt LH-QA-09 heute nicht und sagt das selbst: Die Gate-Skripte rufen `awk`, `sed`, `grep` und weitere Werkzeuge auf, die das Inventar nicht führt. Der Text ist in Ordnung; zuständig sind Implementer und Verifier. | LH-QA-09 | `harness/sensors/environment-check.md` · „LH-QA-09 ist insoweit nicht belegt“ | ja — Textvergleich Skripte gegen Inventar; kein vorhandenes Gate | Messmethode deckt Zusage nicht |
| R3-23 | INFO | Mehrere für das BLF-Profil verlangte Fälle prüfen den BLF selbst, etwa Nebenläufigkeit, Registrierung und Vertrauensankersperre (`DEC-CT-12`, `DEC-CT-14`, `PEP-CT-08`). Open PEP kann sie nicht allein bestehen; die Abnahme hängt insoweit an Nachweisen von Open IAM. | LH-FA-19; Open IAM SPEC-659 | „zusätzlich als Schnittstellenregressionen zur Abnahme des BLF-Profils zu bestehen“ (Z. 638) | nein | Kriterium außerhalb der Systemgrenze |

### Vorschläge

Auf Wunsch des Auftrags, unverbindlich. „AG“ nennt, ob der Auftraggeber entscheiden muss.

| ID | Vorschlag | AG |
|---|---|---|
| R3-1 | In §1 festlegen, welche LH-QA, LH-RB und LH-FA-24 je Schutzprofil und welche für die Gesamtabnahme bestehen müssen; die Gesamtabnahme positiv formulieren. | ja |
| R3-2 | In LH-RB-06 die Ausnahme aus LH-FA-16 nennen und in LH-FA-20 sagen, welche Zeilen der Tabelle für den Filter gelten; Architektur §2 und §5 nachziehen. | nein |
| R3-3 | Negative-Kriterien für Signatur, Aussteller, Algorithmus, fehlende Claims und Lebensdauer ergänzen; die zulässigen Algorithmen in der Spezifikation festlegen. | nein |
| R3-4 | Je Zusage ein Kriterium ergänzen; für den Veränderungsschutz sagen, wer eine Veränderung woran erkennt. | nein |
| R3-5 | Happy Path für das BLF-Profil ergänzen: normal beendeter Zugriff, das Ende ist dem BLF gemeldet. | nein |
| R3-6 | Gültigkeit auf das frühere Ende von Entscheidung und Subjektnachweis begrenzen; eine Zeile für Invalidierungssignale aufnehmen oder ausdrücklich sagen, dass allein der Ablauf den Entzug bewirkt. | ja |
| R3-7 | Zeile „Höchstalter des Konfigurationsstands ohne Kontakt zur Quelle“ mit Messbeginn und Messende aufnehmen, danach Verweigerung. | ja, Wert |
| R3-8 | Festlegen, wer die Prüfung liefert (Open PEP aktiv, Betreiber oder Plattform), und die 5 min auf die dokumentierten Aufrufwege und das Ausbleiben des Signals beziehen; danach einen Port in der Architektur vorsehen. | ja |
| R3-9 | Prüfmittel in §1 und in der Beschreibung aufnehmen, mit Form (Bibliothek oder dokumentiertes Prüfverfahren), oder das Kriterium auf die Eigenschaften des Kontexts beschränken. | ja |
| R3-10 | Fristen als Standardwerte mit Einstellbarkeit durch den Betreiber formulieren oder die Datenschutzprüfung vor `Accepted` abschließen. | ja |
| R3-11 | Rechenweg, feste Antwortzeit der simulierten Instanz, Richtung der Nutzdaten und Referenzprozessor nennen; einen Lauf mit BLF aufnehmen. | nein |
| R3-12 | Die beiden gemeinten Profile nennen. | nein |
| R3-13 | Relativsatz umstellen; für optionale Uploads eine Grenze je Zeit oder Rate nennen; Ergebnis des Boundary ausschreiben. | nein |
| R3-14 | Einen Begriff je Sache; „Vertragsfall“ ins Glossar; selbstbezügliche Kriterien aus der Menge der Pflichtfälle ausnehmen. | nein |
| R3-15 | Für fremde Kompositionen den Betreiber zuständig machen, für die Referenzkomposition das Projekt. | nein |
| R3-16 | „leitet nicht weiter“ schreiben. | nein |
| R3-17 | Als Messende den Zeitpunkt nennen, ab dem jeder Aufruf mit dem Schlüssel abgelehnt wird; Grenzwert auf „erkannt, gesperrt und gemeldet“ beziehen. | nein |
| R3-18 | Für den Betrieb auf die Frist des BLF verweisen, die 60 s nur als Abnahmegrenze führen. | nein |
| R3-19 | Festlegen, ob zwischengespeicherte Schlüssel einen Neustart überdauern dürfen. | nein |
| R3-20 | „und die übrigen Adapter, die die Referenzkompositionen brauchen“ ergänzen; Vertrag der externen Instanz in der Spezifikation festlegen. | nein |
| R3-21 | Definition und Sequenz der Architektur anpassen. | nein |

### Stand der offenen und teilweise behobenen Findings der Vorgänger

Zeilen beziehen sich auf den heutigen Text. „Rest“ nennt, wo der verbliebene Teil gezählt wird.

| ID | Stand | Beleg am heutigen Text |
|---|---|---|
| F-4 | behoben | Z. 910 „die zwei jüngsten JDK-LTS-Versionen sowie die aktuelle und die vorherige Kotlin-Minor-Version“; Z. 895 bindet Kubernetes an die gepflegten Minor-Versionen |
| F-5 | teilweise | Pflicht steht in Z. 242 bis 244 (Klärung des Stands, Meldung des Endes). Rest: R3-5 |
| F-6 | teilweise | Sequenz, Epoche, Bindungsprüfwert und atomare Auditierung kommen nicht mehr vor (Textsuche); Z. 198 überlässt die Technik dem BLF-Vertrag. Rest: R3-18 |
| F-7 | teilweise | Drei Profile in Z. 42, Definitionen in Z. 955 und 956. Rest: R3-14 |
| F-8 | behoben | Z. 228 bis 230 und Glossar Z. 958 bestimmen den Zugriff je Anfrage; Negative dazu in Z. 262 |
| F-9 | behoben | „Pflichtfall“ in Z. 957 definiert; Z. 45 regelt, wer Nichtanwendbarkeit freigibt. Neue Folgefragen: R3-1, R3-15 |
| F-10 | teilweise | Zuständigkeit in Z. 805, Werte in der Tabelle ab Z. 809. Rest: R3-6, R3-7 |
| F-11 | behoben | Kriterien ohne BLF in Z. 256 und 414 |
| F-14 | behoben | Kriterien in Z. 328 (Nachweisverlust), Z. 504 (Absturz) und Z. 752 (Berechtigungskontext) |
| F-15 | behoben | Z. 374 prüft das Verhalten von Open PEP, Z. 352 den Prüfweg. Neue Folgefrage: R3-9 |
| F-16 | behoben | Z. 429 verweigert bei Ausfall der Auditierung; Z. 482 bestimmt „nachweispflichtig“; Negative in Z. 446 |
| F-18 | behoben | Textsuche nach beiden Standard-Vorbedingungen ergibt keinen Treffer |
| F-19 | behoben | Z. 396 „Es muss die Nutzung spätestens an dieser Grenze beenden“ |
| F-20 | behoben | Z. 210 „keine Zugriffskennung doppelt vergeben“ |
| F-21 | behoben | Z. 355 und 449 nennen nicht Gefordertes statt Verbotenes |
| F-22 | behoben | Z. 84 „ein Pfad, den keine Route erfasst“ |
| F-23 | behoben | Z. 468 „durch Entzug oder durch eine neue Schutzregel“ |
| F-24 | behoben | Glossar Z. 953 (Principal auch für den PEP), Z. 954 (Subjekt), Z. 960 (Auflage), Z. 964 (BLF-Orakel); „Fail Closed“ entfallen |
| F-25 | teilweise | Z. 7 „Auftraggeber: pt9912“ und Z. 63 mit der Zuständigkeit für `Accepted`: Der Kern ist behoben. Der Verweis auf eine fehlende Konvention ist aus Z. 978 entfernt. Rest (LOW): Welche Stelle der Version steigt, ist weder hier noch in `harness/conventions.md` festgelegt; die Vorlage verlangt es dort. Das Werkzeug als Autor ist eine zutreffende Angabe und kein Mangel mehr |
| F-26 | behoben | Z. 59 „bei Ausfall sicher verweigernde Integration“; Z. 432 schließt einen Verfügbarkeitswert aus |
| F-27 | behoben | Z. 638 „zur Abnahme des BLF-Profils zu bestehen“ |
| F-29 | offen | Doppelungen bestehen, etwa Z. 99 und 879; keine Aktion erwartet |
| F-30 | behoben | Z. 629 „beendet den Zugriff“, Z. 630 „als veraltet gekennzeichnet“ |
| R2-1 | teilweise | Z. 805 nennt den Auftraggeber und die Tabelle als Ort; Schlüsselüberbrückung Z. 816, Erkennung Z. 817. Rest: R3-6, R3-7 |
| R2-2 | behoben | Z. 822 „in der Abnahme nicht bestanden“; die Zeit bis zur Mitteilung regeln Z. 821 und 824 |
| R2-3 | teilweise | Überlast getrennt (Z. 799), Messpunkt Aufrufer (Z. 797), Nachweisbeginn und BLF geregelt (Z. 794), eingebettete Variante erfasst (Z. 791). Rest: R3-11 |
| R2-4 | teilweise | Z. 831 beschränkt die Fristen auf eigene Ablagen, Z. 833 regelt fremde. Rest: R3-10 |
| R2-5 | teilweise | Z. 518 weist die Prüfungen dem Server der Anwendung zu. Rest: R3-2 |
| R2-6 | behoben | Z. 923 bis 926 trennt protokollunabhängige und protokollgebundene Prüfungen; Nachweise in Z. 930 bis 932. Neuer Widerspruch: R3-2 |
| R2-7 | behoben | Z. 668 und 669 trennen Ereignisströme und Uploads; Z. 687 regelt die erst an der Antwort erkennbare Aufrufart. Neue Unschärfe: R3-13 |
| R2-8 | behoben | Z. 30 „ohne gültige Schutzkonfiguration gibt sie keinen geschützten Zugriff frei“ |
| R2-9 | behoben | LH-FA-24 ab Z. 759, auch zur Grenze des simulierten Ziels |
| R2-10 | behoben | Z. 36 bis 38 nennt beide Entscheidungsadapter und ordnet den BLF-Adapter seinem Profil zu. Kleinere Lücke: R3-20 |
| R2-11 | behoben | Kriterien ohne BLF in Z. 256, 294, 414, 502 und 599 |
| R2-12 | behoben | Z. 429, 482 und 862 stimmen überein |
| R2-13 | behoben | Z. 872 verlangt den Abgleich der aufgerufenen Werkzeuge. Zum Stand des Repos: R3-22 |
| R2-14 | behoben | Z. 386 und Z. 814 nennen dasselbe Ende |
| R2-15 | behoben | Z. 27 und Glossar Z. 969 „oder als Teil der geschützten Anwendung“; in der Architektur noch nicht: R3-21 |
| R2-16 | behoben | Z. 541 „für das betroffene Schutzprofil“; Boundary in Z. 547 |
| R2-17 | behoben | Z. 819 begrenzt die BLF-Eröffnung auf 2 s; Z. 820 „kein Zugriff nach dem Messbeginn“ |
| R2-18 | teilweise | Die Abweichung zum Nachweispuffer ist weg (Z. 862). Weiter offen: 1000 parallele Zugriffe mit 10 MiB Body (`SPEC-016`, `SPEC-017`) gegen 512 MiB (Z. 791); ob gepuffert wird, sagt kein Dokument |

Von 41 geprüften Findings sind 30 behoben, 10 teilweise behoben (F-5, F-6, F-7, F-10, F-25, R2-1, R2-3, R2-4, R2-5,
R2-18) und 1 offen (F-29). F-28 war schon im Vorlauf gegenstandslos. F-1, F-2, F-3, F-12, F-13 und F-17 galten dort als
behoben und sind es am heutigen Text weiter.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ID-Schema, Eindeutigkeit und Lückenlosigkeit (24 FA, 9 QA, 6 RB) | geprüft, ohne Befund |
| Vollständigkeit der Pfade: jede LH-FA mit Happy Path, Boundary, Negative und Out-of-Scope | per Textsuche geprüft, ohne Befund (Form); Inhalt siehe R3-3 bis R3-5 |
| Gliederung gegen die Vorlage, Kopf, Historie | geprüft, ohne Befund außer dem Rest von F-25 |
| Decken-Regel: Verweise auf ADR, Slice, Welle, Spezifikation, Architektur | per Textsuche geprüft, ohne Befund; die Wörter stehen nur im Verbot in §7 |
| Technische Festlegung im falschen Stratum | geprüft, ohne eigenen Befund außer R3-18; Ports und Architekturstil sind als Randbedingung zulässig, der Sensor in LH-QA-09 als Messmethode |
| Fail-open, Zugriff ohne Eröffnung, Rechte aus ungeprüfter Quelle, Geheimnis in der Ausgabe | geprüft, kein Satz verlangt oder erlaubt es ausdrücklich; Lücken R3-3, R3-6, R3-7 |
| LH-FA-01, LH-FA-03, LH-FA-04, LH-FA-11, LH-FA-17, LH-FA-21, LH-FA-22, LH-FA-23 | geprüft, ohne eigenen Befund |
| LH-QA-01, LH-QA-05, LH-QA-06, LH-QA-07, LH-RB-03, LH-RB-04, LH-RB-05 | geprüft, ohne eigenen Befund |
| Verhalten bei Audit-Ausfall und vollem Puffer (LH-FA-13, LH-FA-15, LH-QA-08) | geprüft, untereinander verträglich |
| Acht Vertragsfälle in LH-FA-19 gegen `PEP-CT-01` bis `PEP-CT-08` | geprüft, vollständig und ohne sachlichen Widerspruch |
| BLF-Aussagen zu Auflagenphasen, Beendigungsfähigkeit, Eröffnung, Invalidierung vor Zustellung, Bestand, Freigabesperre | geprüft gegen SPEC-650, SPEC-652, SPEC-653 und SPEC-655, ohne Widerspruch |
| `spec/specification.md` gegen das Lastenheft | geprüft, kein Widerspruch; der gepinnte Commit des BLF-Vertrags ist der gelesene; Hinweise R3-20, R2-18 |
| `spec/architecture.md` gegen das Lastenheft | geprüft; Abweichungen nur R3-2, R3-8, R3-21 |
| `docs/plan/adr/` | geprüft, kein Widerspruch zum Lastenheft; die ADR nennt die Ausnahme der eingebetteten Integration, die in LH-RB-06 fehlt (R3-2) |
| `README.md` und `README.de.md` | geprüft, untereinander inhaltsgleich; Abweichung zum Lastenheft nur R3-10 |

## Summary

| Kategorie | Neu | Fortbestehend | Anzahl |
|---|---|---|---|
| HIGH | 0 | 0 | 0 |
| MEDIUM | 10 | 0 | 10 |
| LOW | 11 | 1 | 12 |
| INFO | 2 | 2 | 4 |

Fortbestehend zählen F-25 (LOW), F-29 und R2-18 (INFO). Die Reste der übrigen teilweise behobenen Findings sind unter
ihrer R3-Kennung gezählt.

**Finding-Klassen dieses Laufs:** Prüfmenge nicht bestimmt · Architekturvorgabe widerspricht Anforderung · Zusage ohne
Akzeptanzkriterium · Messgröße ohne Grenzwert und Zuständigkeit · Kriterium außerhalb der Systemgrenze · Lieferumfang
nicht entschieden · Messverfahren nicht eindeutig · Bezug beim Umformulieren verloren · Mindestumfang nicht
überschneidungsfrei · Glossar deckt Begriffe nicht · Abnahmezuständigkeit nicht benannt · Kriterium in sich
widersprüchlich · Fristende doppelt bestimmt · Fehlerverhalten nicht eindeutig · Nachrangiges Stratum weicht ab ·
Messmethode deckt Zusage nicht

„Zusage ohne Akzeptanzkriterium“ tritt damit im dritten Lauf in Folge auf (F-11, F-13, F-14; R2-9, R2-11; R3-3 bis
R3-5). Nach der Pflege-Regel des Skills ist das ein Anlass, die Vorbeugung zu prüfen.

## Verdikt

**Merge-blockierend:** ja für den Wechsel auf `Accepted`, nein für das Weiterführen als `Draft`. Vor `Accepted` ist das
Lastenheft frei änderbar; danach braucht jede der folgenden Klärungen einen Change Request
(`v7.2.0` · `regelwerk/grundlagen-source-precedence.md` §Spec-Stratifizierung).

Das Lastenheft ist noch nicht reif für `Accepted`, aber deutlich näher daran als im Vorlauf: Statt 21 stehen 10 MEDIUM
offen, und Grundbegriffe, Framework-Zuschnitt und die meisten Grenzwerte sind geklärt. Entgegen stehen:

1. **Abnahmeregel:** Nach Wortlaut entscheiden allein die Pflichtfälle; Leistung, Datenschutz und Testkit bleiben ohne
   geregelte Wirkung (R3-1).
2. **Lücken in den Pflichtfällen:** Weil nur Kriterien zählen, wiegen fehlende Kriterien schwerer als bisher (R3-3 bis
   R3-5).
3. **Entscheidungen zu Fristen und Zuständigkeit:** R3-6 bis R3-10.
4. **Ein Widerspruch** zur eingebetteten Integration (R3-2).

Ein HIGH liegt nicht vor: Kein Satz verlangt oder erlaubt ausdrücklich einen Zugriff ohne gültige Freigabe.

**Übergabe:** Findings gehen an den Autor des Lastenhefts. Eine Entscheidung des Auftraggebers brauchen R3-1 und R3-6
bis R3-10. Die übrigen MEDIUM (R3-2 bis R3-5) sind ohne Sachentscheidung am Text behebbar. Eine Slice-Closure gibt es
nicht, die Finding-Klassen bleiben vorerst nur hier. Dieser Report ist ein **Lauf-Beleg** (Audit: dieser Stand, dieser
Skill, dieses Modell, dieses Verdikt). Er ersetzt keine Verifikation; DoD- und Spec-Konformität prüft der Verifier
separat (Modul 11).
