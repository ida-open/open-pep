# Review-Report: Lastenheft Open PEP 0.1.0 (Draft), Folgelauf r2 — 2026-12-31

**Review-Art:** Plan — geprüft wird das Vertrags-Stratum selbst, vor jeder Umsetzung. Es gibt keinen Slice und keine
ADR; Maßstab sind Regelwerk, Vorlage, innere Widerspruchsfreiheit und der externe BLF-Vertrag. Prüffrage: Ist das
Lastenheft reif für `Accepted`?

**Gegenstand:** `spec/lastenheft.md`, Version 0.1.0, Status `Draft`, ganzes Dokument, Arbeitsbaum über Commit `dc5d8a6`
(nicht committet).

- SHA-256 zu Beginn und am Ende des Laufs: `fb74d585c5181039347e99b645351d6f124ed89e6bd07bcd05d3e43c6d73c817`
- Vorgänger: `docs/reviews/2026-12-31-lastenheft.md` (F-1 bis F-30) zum Stand `d3a4e39e…81625a`

**Skill:** `.harness/skills/reviewer.md`, Version 2, Arbeitsbaum über `dc5d8a6`, SHA-256 `78dde672…65c7b` ·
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

- `v7.2.0` · `regelwerk/modul-03-spec.md` und `regelwerk/grundlagen-source-precedence.md` §Spec-Stratifizierung;
  auszugsweise `regelwerk/modul-10-review-harness.md` und `regelwerk/modul-14-docker-harness.md`
- `v7.2.0` · `templates/spec/lastenheft.template.md`
- `AGENTS.md` (Hard Rules), `harness/conventions.md`, MR-001
- `spec/specification.md` (`a6e0193a…`) und `spec/architecture.md` (`a2ea4305…`), nur als Vergleich
- BLF-Vertrag: Open IAM `spec/specification.md` @ `a28437292`, SPEC-646, SPEC-647, SPEC-650 bis SPEC-653, SPEC-655,
  SPEC-659 und SPEC-661 bis SPEC-670
- Vergleich ohne Rang: Open NET `spec/lastenheft.md` @ `7ccf1f6` (dort LH-FA-13, LH-QA-07, LH-QA-08) und Open PAM
  `spec/lastenheft.md` @ `93cd66a` (dort LH-FA-18, LH-QA-08, LH-QA-10)
- Slice-Plan und aktive ADRs: keine vorhanden
- Berührte Kennungen: LH-FA-01 bis LH-FA-23, LH-QA-01 bis LH-QA-09, LH-RB-01 bis LH-RB-06

**Einschränkungen des Laufs:**

- Der Zwischenstand des Vorgängers liegt nicht in git. Was sich seither geändert hat, ist aus dessen Zitaten und aus
  der Angabe des Auftraggebers erschlossen, nicht aus einem Diff.
- `harness/conventions.md` trägt in §Baseline und in der Modus-Deklaration noch Platzhalter.
- Die Szenarien sind am Text hergeleitet. Es gibt keinen Code, an dem eines ausgeführt werden konnte.

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.2.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

Der Pfad ist in jeder Zeile `spec/lastenheft.md`, sofern nichts anderes steht. Neue Findings tragen `R2-<n>`, damit sie
nicht mit F-1 bis F-30 des Vorgängers verwechselt werden. Dessen weiter offene Findings stehen im Abschnitt danach und
behalten Kennung und Kategorie.

### Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R2-1 | MEDIUM | LH-QA-03 sperrt die Abnahme eines Profils, solange erforderliche Fristen außerhalb der Tabelle fehlen; wer sie festlegt und wo sie verbindlich stehen, fehlt. Für das Token-Pflichtprofil fehlen mindestens Prüfintervall und Erkennungslatenz (LH-FA-09) und die Grenze der Schlüsselüberbrückung (LH-FA-02). Szenario: Der Lieferant setzt die Erkennungslatenz selbst auf 24 Stunden und gilt als abnahmefähig, oder der Auftraggeber hält das Pflichtprofil für gesperrt; beide berufen sich auf denselben Satz. | LH-QA-03, LH-FA-09, LH-FA-02 | „die die Tabelle nicht nennt, einschließlich Messbeginn und Messende nicht verbindlich festgelegt sind“ (Z. 722); „Prüfintervalle und die maximal zulässige Erkennungslatenz sind Bestandteil des Schutzprofils“ (Z. 293) | nein | Messgröße ohne Grenzwert und Zuständigkeit |
| R2-2 | MEDIUM | Der Grenzwert für laufende BLF-Zugriffe ist nicht verfehlbar, weil die Überschreitung selbst als zulässiges Ergebnis genannt ist. Außerdem beginnt die Messung erst mit der Anforderung; die Zeit vom Commit der Invalidierung bis dahin nennt keine Zeile. Szenario: Ein PEP verifiziert nie eine Beendigung und meldet stets nach 60 s eine unbekannte Wirkung; der Grenzwert gilt als eingehalten. | LH-QA-03, LH-FA-12; Open IAM SPEC-653 Nr. 3 und 4, SPEC-666 | „höchstens 60 s, danach unbekannte Wirkung“ (Z. 732) | nein | Grenzwert nicht verfehlbar |
| R2-3 | MEDIUM | Der Lasttest ist nicht eindeutig: Jeder Lauf soll die Grenzwerte einhalten, die Tests schließen aber Überlast ein. Offen sind auch die Messpunkte der „zusätzlichen Latenz“, die Anrechnung von BLF-Eröffnung und dauerhaftem Nachweisbeginn sowie die Prozessorklasse. Die eingebettete Pflichtvariante hat keinen Grenzwert. Szenario: Ein Lauf mit 3000 Anfragen je Sekunde verfehlt 15 ms (p99); eine Seite wertet das als Mangel, die andere als erwartete Überlast. | LH-QA-02, LH-FA-16 | „einschließlich Überlast; drei Läufe“ (Z. 715); „jeder Lauf hält die Grenzwerte ein“ (Z. 716); „Referenzkompositionen Sidecar und eigenständiger HTTP-Proxy mit 2 vCPU“ (Z. 710) | nein | Messverfahren nicht eindeutig |
| R2-4 | MEDIUM | Die festen Aufbewahrungs- und Löschfristen gelten auch für Ablagen, die nicht zu Open PEP gehören; ob Open PEP selbst speichert, sagt das Lastenheft nicht. Szenario: Der Sidecar schreibt Betriebslogs auf die Standardausgabe, die Plattform hält sie 90 Tage; Open PEP kann die Löschung binnen 7 Tagen weder erfüllen noch prüfen. Ein Betreiber mit kürzerer Löschpflicht verstößt mit 400 Tagen gegen seine eigene Vorgabe. | LH-QA-04, LH-FA-15; §1 | „Durchsetzungsnachweise werden 400 Tage, Betriebslogs 30 Tage aufbewahrt“ (Z. 737) | nein | Kriterium außerhalb der Systemgrenze |
| R2-5 | MEDIUM | Die eingebettete Integration ist Pflichtvariante mit gleichem Schutzvertrag, kann aber Pflichtfälle aus LH-FA-20 nicht selbst erfüllen: Der Server der Anwendung hat die Nachricht schon zerlegt, bevor ein Filter sie sieht. Szenario: Zwei widersprüchliche Längenangaben bereinigt der Server still; Open PEP kann nicht abweisen. Nach dem Negative-Kriterium ist die Pflichtvariante dann nicht freigebbar, nach „Nicht unterstützte Fähigkeiten sind ausdrücklich auszuweisen“ schon. | LH-FA-16, LH-FA-20 | „eine eingebettete Integration muss denselben Schutzvertrag erfüllen“ (Z. 473); „Die Pflichtfälle umfassen widersprüchliche Framing-Angaben“ (Z. 609) | nein | Pflichtvariante kann Pflichtfall nicht erfüllen |
| R2-6 | MEDIUM | LH-RB-06 legt die Vollständigkeit der Pflichtprüfungen in eine Anwendungsschicht ohne Transportprotokoll; die Pflichtprüfungen aus LH-FA-20 sind aber protokollgebunden und können dort nicht liegen. Der Nachweis nennt zudem keinen Fall für „keine Möglichkeit, eine Pflichtprüfung auszulassen“. Szenario: Ein fremder Driving Adapter prüft mehrdeutige Host-Angaben nicht; die Anwendungsschicht erfährt davon nichts und gibt frei, alle drei Nachweise bestehen. | LH-RB-06, LH-FA-20; `spec/architecture.md` §5 (Prüfung liegt dort in `ARC-005`) | „ihre Ports bieten keine Möglichkeit, eine Pflichtprüfung auszulassen“ (Z. 823); „Transportprotokoll und kein Anwendungsframework“ (Z. 818) | nein | Architekturvorgabe widerspricht Anforderung |
| R2-7 | MEDIUM | Die Zeilen der Protokolltabelle überschneiden sich: Server-Sent Events sind auch gestreamte Antworten, und eine Anfrage ohne Längenangabe ist begrenzter Body oder gestreamter Upload. Szenario: Ein Ziel antwortet unerwartet mit einem Ereignisstrom. Die Aufrufart steht erst nach der Weiterleitung fest; das Negative-Kriterium „keine geschützte Weiterleitung“ ist nicht mehr erfüllbar, und als gestreamte Antwort wäre derselbe Aufruf Pflicht. | LH-FA-20 | „gestreamte Antworten, die spätestens mit der Gültigkeit der Freigabe enden“ (Z. 615); „Server-Sent Events, WebSocket, gRPC und gestreamte Uploads“ (Z. 616); „ausgewiesene Aufrufart nutzt“ (Z. 630) | nein | Mindestumfang nicht überschneidungsfrei |
| R2-8 | MEDIUM | Der neue Auslegungssatz in §1 beschränkt jede Laufzeitforderung auf Kompositionen mit freigegebener Schutzkonfiguration. LH-FA-14 und LH-FA-16 fordern Verhalten gerade ohne sie. Szenario: Eine Instanz startet ohne Konfiguration und leitet weiter; der Lieferant beruft sich darauf, dass dieser Zustand nach §1 nicht geregelt ist. Wer eine Schutzkonfiguration freigibt, steht nirgends. | §1; LH-FA-14, LH-FA-16 | „ist eine Komposition mit freigegebener Schutzkonfiguration gemeint“ (Z. 30); „fehlende Konfiguration oder fehlendes Schlüsselmaterial“ (Z. 501) | nein | Auslegungsregel schließt Pflichtfall aus |
| R2-9 | MEDIUM | Das Testkit ist Lieferbestandteil und einziges Nachweismittel für eigene Kompositionen, hat aber keine Anforderung und kein Kriterium; auch der Nachweis von LH-RB-06 nennt es nicht. Es arbeitet laut Glossar mit simuliertem Ziel, während LH-FA-01, LH-FA-09 und LH-FA-19 Eigenschaften des echten Ziels verlangen. Szenario: Ein Testkit nur mit Positivfällen wird geliefert; ein Betreiber weist damit eine Komposition nach, deren Adapter Verweigerungen verschluckt. | §1; LH-RB-06, LH-FA-19 | „die anwendbaren Vertragsfälle mit dem Testkit nach“ (Z. 31); „Nachweis von Adaptern und Kompositionen, mit simuliertem Ziel“ (Z. 859) | nein | Zusage ohne Akzeptanzkriterium |
| R2-10 | MEDIUM | Zugesagt sind nur Adapter für die Pflichtprofile, und als Pflichtprofil ist allein das Tokenprofil benannt. Ob ein Adapter für eine externe Entscheidungsinstanz und einer für den BLF geliefert werden, bleibt offen, obwohl LH-FA-05 und LH-FA-06 beide mit „muss“ fordern. Szenario: Die Abnahme erfolgt ohne BLF; geliefert ist nur die lokale Entscheidung, die externe wird in LH-QA-02 mit einem Testdouble gemessen, und ein BLF-Adapter ist nie geschuldet. | §1; LH-FA-05, LH-FA-06, LH-QA-02 | „Adapter, die seine Referenzkompositionen für die Pflichtprofile brauchen“ (Z. 34); „lokale und externe PDPs über einen einheitlichen Entscheidungsvertrag anbinden“ (Z. 159) | nein | Lieferumfang nicht entschieden |
| R2-11 | MEDIUM | Seit §1 die Abnahme ohne BLF-Profil zulässt, fehlen dafür Kriterien: Die Happy Paths von LH-FA-08, LH-FA-12 und LH-FA-15 und zwei von drei Kriterien in LH-FA-18 setzen Vorgänge des BLF voraus; LH-FA-07 nennt im Happy Path die BLF-Eröffnung ohne eigenen Fall für das Tokenprofil. Szenario: Bei der Abnahme des Tokenprofils prüft kein Kriterium, ob ein erlaubter und weitergeleiteter Aufruf überhaupt einen Nachweis hinterlässt. Rest von F-11. | LH-FA-07, LH-FA-08, LH-FA-12, LH-FA-15, LH-FA-18; §1 | „Gegeben: ein eröffneter BLF-Zugriff“ (Z. 460); „eine gebundene Erlaubnis und eine erfolgreiche BLF-Eröffnung im BLF-Profil“ (Z. 239) | nein | Zusage ohne Akzeptanzkriterium |
| R2-12 | MEDIUM | Bei vollem Nachweispuffer verbietet LH-QA-08 jeden neuen Zugriff, LH-FA-13 stellt den Ausfall der Auditierung ins Ermessen des Profils, und LH-FA-15 bestimmt „nachweispflichtig“ nicht. Szenario: Die Nachweisablage fällt aus, der Puffer ist noch nicht voll; ein Profil lässt weiter durch und beruft sich auf LH-FA-13. Rest von F-16. | LH-FA-13, LH-FA-15, LH-QA-08 | „Auditierung werden je Schutzprofil behandelt“ (Z. 399); „bei vollem Nachweispuffer entstehen keine neuen Zugriffe“ (Z. 766); „Für nachweispflichtige Zugriffe“ (Z. 443) | nein | Fehlerverhalten nicht eindeutig |
| R2-13 | MEDIUM | Die Zusage betrifft jedes vorausgesetzte Werkzeug, die Messmethode erkennt aber nur Abweichungen bei deklarierten. Am Repo geprüft: Die Gate-Skripte rufen `awk`, `sed` und `grep` auf, das Inventar führt sie nicht, und `make gates` ist grün. Szenario: Ein Rechner mit abweichendem `awk` liefert ein falsches Grün, das nach LH-QA-09 als bestanden gilt. | LH-QA-09; `harness/sensors/environment-check.md` §Grenze Nr. 2 | „Jedes Werkzeug, das ein Prüflauf des Projekts voraussetzt, ist mit seinem Soll deklariert“ (Z. 773) | ja — Textvergleich Skripte gegen Inventar; kein vorhandenes Gate | Messmethode deckt Zusage nicht |
| R2-14 | LOW | Für das Tokenprofil ist nicht gesagt, wann die „Gültigkeit der Freigabe“ endet; LH-FA-20 verlangt das Ende einer gestreamten Antwort spätestens dann, LH-QA-03 lässt 5 s mehr zu. | LH-FA-20, LH-QA-03 | „Ablauf des Tokens zuzüglich 5 s“ (Z. 730) | nein | Fristende doppelt bestimmt |
| R2-15 | LOW | Eine Komposition ist als lauffähiges Programm definiert, die eingebettete Integration ist aber Teil der geschützten Anwendung. Was als dritte Referenzkomposition zu liefern ist, folgt aus der Definition nicht. | LH-FA-16; Glossar | „Auswahl und Verbindung von Adaptern mit dem Kern zu einem lauffähigen Programm“ (Z. 858) | nein | Glossar deckt Begriffe nicht |
| R2-16 | LOW | Das Negative-Kriterium des Proxys verweigert bei fehlendem Nachweis die ganze Variante, das allgemeine Negative nur das betroffene Schutzprofil. Der Kriterienblock „Betrieb ohne Kubernetes“ hat kein Boundary. | LH-FA-16; `v7.2.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium | „ist das nicht nachweisbar, wird die Variante nicht freigegeben“ (Z. 495); „sie wird für das betroffene Schutzprofil nicht freigegeben“ (Z. 486) | nein | Kriterium weiter als Beschreibung |
| R2-17 | LOW | „sofort“ ist kein Messwert, und das Messende hängt davon ab, wann der nächste Zugriff kommt. Eine Obergrenze für die Dauer der BLF-Eröffnung fehlt; die 2 s gelten nur für die Entscheidungsanfrage. | LH-QA-03, LH-FA-07 | „Entzug im BLF-Profil, neue Zugriffe“ (Z. 731); „Absenden der Entscheidungsanfrage“ (Z. 727) | nein | Messgröße ohne Grenzwert und Zuständigkeit |
| R2-18 | INFO | Hinweise an die nachrangigen Straten, nicht Gegenstand: Die Architektur sperrt bei fehlender Nachweisablage nur nachweispflichtige Zugriffe, LH-QA-08 bei vollem Puffer alle. 1000 parallele Zugriffe mit je 10 MiB Body passen nicht in 512 MiB, falls der Body gepuffert wird; ob er das wird, legt keines der Dokumente fest. | LH-QA-08, LH-QA-02 | `spec/architecture.md` · „keine neuen nachweispflichtigen Zugriffe“; `spec/specification.md` · `SPEC-016`, `SPEC-017` | nein | Nachrangiges Stratum weicht ab |

### Stand der Findings F-1 bis F-30

Zeilen beziehen sich auf den heutigen Text. „Rest“ nennt, wo der verbliebene Teil gezählt wird.

| ID | Kategorie | Stand | Fundstelle und Begründung |
|---|---|---|---|
| F-1 | MEDIUM | behoben | Z. 241 und 243 nennen das BLF-Profil als Bedingung; Glossar Z. 853 „Nur im BLF-Profil“ |
| F-2 | MEDIUM | behoben | Z. 853 „kein wiederholbarer Prüfschritt“; Z. 225 bindet die Eröffnung an Entscheidung, Zugriff und Prüfwert; deckt sich mit Open IAM SPEC-652 Nr. 2 und 3 a |
| F-3 | MEDIUM | behoben | Z. 584 „nach dem Wiederanlauf ist die Sperre mit Nachweis übernommen“; deckt sich mit `PEP-CT-08` |
| F-4 | MEDIUM | teilweise | Z. 805 und 811 unverändert unbedingt; dass das gewollt ist, ist diesem Lauf nur mittelbar bekannt und im Text nicht erkennbar. Offen: Z. 812 verlangt eine Matrix „der unterstützten Laufzeitversionen“, die niemand festlegt; ebenso fehlt eine Kubernetes-Version in LH-RB-03 (Z. 798) |
| F-5 | MEDIUM | offen | Kein Treffer für das ordentliche Ende eines Zugriffs, auch nicht in LH-FA-15 (Z. 448) oder der Tabelle ab Z. 575. Folge nach Open IAM SPEC-653 Nr. 4 und 5 c: Ein nicht geschlossener Zugriff löst bei Ablauf eine Beendigung aus und sperrt neue Erlaubnisse für dasselbe Paar aus Subjekt und Ressource. Den unklaren Ausgang der Eröffnung klärt nur die Spezifikation (LH-FA-07.a) |
| F-6 | MEDIUM | offen | Z. 369 „monotonen Sequenz“, Z. 536 „Epoche, Restore-Sperre“, Z. 543 „atomare Auditierung“; neu dazu Z. 732 mit 60 s, dem heutigen Wert aus Open IAM SPEC-666 |
| F-7 | MEDIUM | offen | „Schutzprofil“ fehlt im Glossar (Z. 844 bis 863), trägt aber Abnahme (Z. 721) und Freigabe (Z. 486); Z. 34 führt „Pflichtprofile“ im Plural, benannt ist eines (Z. 89) |
| F-8 | MEDIUM | offen | „Zugriff“ fehlt im Glossar; Z. 225 „vor jeder tatsächlichen Zugriffseröffnung“. Mit HTTP/2 als Pflicht (Z. 615) stehen viele Anfragen auf einer Verbindung, die Frage wird dringlicher |
| F-9 | MEDIUM | offen | Z. 482, 491, 500 „anwendbaren Pflichtfälle“, Z. 705 „alle Pflichtfälle“; benannt sind nur die BLF-Fälle (Z. 575) und die HTTP-Fälle (Z. 609). Wer „anwendbar“ bestimmt, fehlt |
| F-10 | MEDIUM | teilweise | Werte stehen in LH-QA-02 (Z. 710), LH-QA-03 (Z. 725), LH-QA-04 (Z. 737) und LH-QA-08 (Z. 764). Rest: R2-1 |
| F-11 | MEDIUM | teilweise | Entzug im Tokenprofil jetzt messbar (Z. 730). Rest: R2-11 |
| F-12 | MEDIUM | behoben | Z. 40 „Open PEP ist auch ohne das BLF-Profil abnahmefähig“. Folgefragen: R2-10, R2-11 |
| F-13 | MEDIUM | behoben | Kriterien für den Proxy ab Z. 488, für den Betrieb ohne Kubernetes ab Z. 497. LH-QA-05 (Z. 747) nennt den Proxy weiter nicht, LH-QA-01 deckt ihn ab |
| F-14 | MEDIUM | offen | Zusagen Z. 682, 444 und 292 ohne Kriterium; das Negative in Z. 692 prüft nur fremde Mandanten |
| F-15 | MEDIUM | offen | Z. 346 und 326 unverändert: geprüft wird das Verhalten des Backends |
| F-16 | MEDIUM | teilweise | LH-QA-08 regelt den vollen Puffer (Z. 766). Rest: R2-12 |
| F-17 | MEDIUM | behoben | Tabelle ab Z. 613 mit Pflicht, Optional und Verweigert. Neue Unschärfe: R2-7 |
| F-18 | LOW | offen | Je 16 Kriterien mit den beiden Standard-Vorbedingungen, per Textsuche gezählt; dazu ein neues Negative in Z. 629 |
| F-19 | LOW | offen | Z. 367 „Er muss die lokale Durchsetzung spätestens an dieser Grenze beenden“ |
| F-20 | LOW | offen | Z. 199 „keine Zugriffsschlüssel kollidieren lassen“ |
| F-21 | LOW | offen | Z. 328 und 411 |
| F-22 | LOW | offen | Z. 74 |
| F-23 | LOW | offen | Z. 420 gegen Z. 430 |
| F-24 | LOW | offen | Z. 848, 850 und 862 unverändert; „Subjekt“ und „BLF-Orakel“ (Z. 579) fehlen weiter |
| F-25 | LOW | offen | Z. 7 „Projektentwurf (ChatGPT)“; Stakeholder-Tabelle ohne Auftraggeber; Z. 868 verweist auf eine Konvention zum Versions-Bump, die `harness/conventions.md` nicht enthält |
| F-26 | LOW | offen | Z. 50 „ausfallsichere Integration“; weiter keine Verfügbarkeitszusage |
| F-27 | LOW | offen | Z. 587 „als Schnittstellenregressionen relevant“ |
| F-28 | INFO | gegenstandslos | Verlagerung ist regelkonform, Version und Fundstelle stehen in `SPEC-013`; keine Aktion erwartet |
| F-29 | INFO | offen | Doppelungen bestehen, etwa Z. 89 und 782; die zu Audit und Puffer ist inzwischen ein Widerspruch (R2-12) |
| F-30 | INFO | offen | Z. 578 und 579 unverändert |

Behoben: F-1, F-2, F-3, F-12, F-13, F-17. Teilweise: F-4, F-10, F-11, F-16. Gegenstandslos: F-28. Offen: die übrigen 19.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ID-Schema, Eindeutigkeit und Lückenlosigkeit (23 FA, 9 QA, 6 RB) | geprüft, ohne Befund |
| Vollständigkeit der Pfade je LH-FA | geprüft, ohne Befund auf Ebene der Anforderung; Teilblock siehe R2-16 |
| Gliederung gegen die Vorlage, Kopf, Historie | geprüft, ohne Befund außer F-25 |
| Decken-Regel: Verweise auf ADR, Slice, Welle, Spezifikation, Architektur | geprüft, ohne Befund; die Wörter stehen nur im Verbot in §7 |
| Make-Targets in LH-QA-09 | geprüft, ohne Befund: Das Regelwerk sieht den Sensor als Messmethode vor (`v7.2.0` · `regelwerk/modul-14-docker-harness.md`) |
| Fail-open, Zugriff ohne Eröffnung, Rechte aus ungeprüfter Quelle | geprüft, kein Satz verlangt oder erlaubt es ausdrücklich; Lücken R2-6, R2-8, R2-12 |
| LH-FA-03, LH-FA-04, LH-FA-17, LH-FA-21, LH-FA-22 | geprüft, ohne eigenen Befund außer F-18 |
| LH-QA-01, LH-QA-05, LH-QA-06, LH-QA-07, LH-RB-01, LH-RB-04 | geprüft, ohne eigenen Befund |
| Fristen des Tokenprofils: 15 min Lebensdauer, 5 s Abweichung, Entzug | geprüft, untereinander verträglich; Randfrage R2-14 |
| 5 s Uhrabweichung gegen den BLF | geprüft, verträglich: Der BLF zieht seine Abweichung schon von der Gültigkeit ab (SPEC-651 Nr. 1, SPEC-664) |
| Acht Vertragsfälle in LH-FA-19 gegen `PEP-CT-01` bis `PEP-CT-08` | geprüft, vollständig und ohne sachlichen Widerspruch; Ungenauigkeiten F-30 |
| BLF-Aussagen zu Auflagenphasen, Beendigungsfähigkeit, Invalidierung vor Zustellung, Restore-Sperre | geprüft gegen SPEC-650, SPEC-652, SPEC-653, SPEC-655, ohne Widerspruch; Lücke F-5 |
| Framework-Zuschnitt gegen Open NET und Open PAM | geprüft, gleiche Grundlinie (Ports, Testkit, unabhängiger Nutzer, Adapter keine Sandbox); dort trägt je eine LH-QA den Nachweis mit Testkit, hier nicht (R2-9) |
| `spec/specification.md` gegen das Lastenheft | als Vergleich gelesen; Standardwerte decken LH-QA-08, kein Widerspruch; Hinweis R2-18 |
| `spec/architecture.md` gegen das Lastenheft | als Vergleich gelesen; Schichten decken LH-RB-06; Abweichungen R2-6 und R2-18 |
| `docs/plan/adr/` | leer, nicht prüfbar |

## Summary

| Kategorie | Neu | Fortbestehend | Anzahl |
|---|---|---|---|
| HIGH | 0 | 0 | 0 |
| MEDIUM | 13 | 8 | 21 |
| LOW | 4 | 10 | 14 |
| INFO | 1 | 2 | 3 |

Fortbestehend zählen F-4 bis F-9, F-14 und F-15 (MEDIUM), F-18 bis F-27 (LOW), F-29 und F-30 (INFO). Die Reste von F-10,
F-11 und F-16 zählen unter R2-1, R2-11 und R2-12.

**Finding-Klassen dieses Laufs:** Messgröße ohne Grenzwert und Zuständigkeit · Grenzwert nicht verfehlbar ·
Messverfahren nicht eindeutig · Kriterium außerhalb der Systemgrenze · Pflichtvariante kann Pflichtfall nicht erfüllen ·
Architekturvorgabe widerspricht Anforderung · Mindestumfang nicht überschneidungsfrei · Auslegungsregel schließt
Pflichtfall aus · Zusage ohne Akzeptanzkriterium · Lieferumfang nicht entschieden · Fehlerverhalten nicht eindeutig ·
Messmethode deckt Zusage nicht · Fristende doppelt bestimmt · Glossar deckt Begriffe nicht · Kriterium weiter als
Beschreibung · Nachrangiges Stratum weicht ab; dazu die Klassen der fortbestehenden Findings im Vorgänger-Report

## Verdikt

**Merge-blockierend:** ja für den Wechsel auf `Accepted`, nein für das Weiterführen als `Draft`. Vor `Accepted` ist das
Lastenheft frei änderbar und verspricht noch nichts (`v7.2.0` · `regelwerk/grundlagen-source-precedence.md`
§Spec-Stratifizierung); danach braucht jede der folgenden Klärungen einen Change Request.

Das Lastenheft ist nicht reif für `Accepted`. Sechs Findings des Vorgängers sind behoben, Abnahmeumfang, HTTP-Umfang und
die meisten Grenzwerte stehen. Entgegen stehen drei Gruppen:

1. **Grundbegriffe und Prüfmenge:** „Zugriff“, „Schutzprofil“ und „anwendbare Pflichtfälle“ sind weiter unbestimmt (F-7,
   F-8, F-9). Freigabe, Fristen und Abnahme hängen an ihnen.
2. **Folgen des Framework-Zuschnitts:** Auslegungssatz, Ort der Pflichtprüfungen, eingebettete Variante, Testkit und
   Lieferumfang passen noch nicht zusammen (R2-5, R2-6, R2-8, R2-9, R2-10).
3. **Neue Grenzwerte und Abnahme ohne BLF:** Einzelne Werte sind nicht eindeutig messbar oder nicht verfehlbar, und dem
   Tokenprofil fehlen Kriterien (R2-1 bis R2-4, R2-11, R2-12).

Ein HIGH liegt nicht vor: Kein Satz verlangt oder erlaubt ausdrücklich einen Zugriff ohne gültige Freigabe.

**Übergabe:** Findings gehen an den Autor des Lastenhefts. Eine Entscheidung des Auftraggebers brauchen R2-1 bis R2-5,
R2-9, R2-10, R2-12, F-4 (Laufzeitversionen), F-6, F-7, F-8, F-9, F-25 und F-26. Ohne Sachentscheidung am Text behebbar
sind R2-6 bis R2-8, R2-11, R2-13 bis R2-17, F-5, F-14, F-15, F-18 bis F-24, F-27, F-29 und F-30. Eine Slice-Closure gibt
es nicht, die Finding-Klassen bleiben vorerst nur hier. Dieser Report ist ein **Lauf-Beleg** (Audit: dieser Stand,
dieser Skill, dieses Modell, dieses Verdikt). Er ersetzt keine Verifikation; DoD- und Spec-Konformität prüft der
Verifier separat (Modul 11).
