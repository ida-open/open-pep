# Review-Report: Lastenheft Open PEP 0.1.0 (Draft) — 2026-12-31

**Review-Art:** Plan — geprüft wird das Vertrags-Stratum selbst, vor jeder Umsetzung. Es gibt keinen Slice und keine
ADR; Maßstab sind deshalb Regelwerk, Vorlage, innere Widerspruchsfreiheit und der externe BLF-Vertrag.

**Gegenstand:** `spec/lastenheft.md`, Version 0.1.0, Status `Draft`, ganzes Dokument, Arbeitsbaum über Commit `dc5d8a6`
(nicht committet).

- SHA-256 der geprüften Datei: `d3a4e39e46c30d8dffa9f49b3518714529f0b3725f0441d313143820cd81625a`
- SHA-256 der Auftraggeber-Fassung (Vergleichsstand, außerhalb des Repos):
  `ef0186087dc04799f17597343f27e05cfa8cc48dccbb0a188081d7f2646f9f85`

**Skill:** `.harness/skills/reviewer.md` @ `dc5d8a6` ·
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
  `regelwerk/grundlagen-source-precedence.md`; auszugsweise `regelwerk/grundlagen-referenz-richtung.md` und
  `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang
- `v7.2.0` · `templates/spec/lastenheft.template.md`
- `AGENTS.md` (Hard Rules)
- `spec/specification.md` im Arbeitsbaum, nur zur Straten-Abgrenzung
- BLF-Vertrag: Open IAM `spec/specification.md` @ `a28437292`, SPEC-647, SPEC-648, SPEC-650 bis SPEC-656 und SPEC-659
- Slice-Plan und aktive ADRs: keine vorhanden
- Berührte Kennungen: LH-FA-01 bis LH-FA-23, LH-QA-01 bis LH-QA-08, LH-RB-01 bis LH-RB-05

**Einschränkungen des Laufs:**

- Der Skill trägt im geprüften Stand Platzhalter: beide repo-spezifischen HIGH-Regeln, das Beispiel zum „kritischen
  Pfad“, Repo-Name, Bezug und Geltung. Repo-eigene HIGH-Anker lagen damit nicht vor; eingestuft ist nach den
  allgemeinen Ankern des Skills und den Kategorien aus Modul 10.
- `spec/architecture.md` ist die unausgefüllte Vorlage. Die Prüfung auf Vertrauensgrenzen (`ARC-*`) hatte keinen
  Gegenstand.

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.2.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

Der Pfad ist in jeder Zeile `spec/lastenheft.md`, sofern nichts anderes steht. „M3“ steht für
`v7.2.0` · `regelwerk/modul-03-spec.md`. „Überarbeitung“ bezeichnet den Unterschied zur Auftraggeber-Fassung.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Überarbeitung ersetzt „ein PERMIT“ und „open“ durch allgemeine Wörter, ohne das BLF-Profil als Bedingung zu nennen; das Glossar macht die Prüfung durch den BLF zur Voraussetzung jedes Zugriffs. Szenario: Ein reines Tokenprofil ohne BLF erfüllt LH-FA-04, scheitert aber nach Wortlaut von Boundary und Glossar an der fehlenden Eröffnungsprüfung. | LH-FA-07, LH-FA-04 | `spec/lastenheft.md` · „Gegeben: eine Erlaubnis. Wenn: die Eröffnungsprüfung nicht erreichbar ist“ (Z. 230); „ohne ihren Erfolg kein Zugriff“ (Z. 789) | nein — kein Gate liest Bedeutung | Profilbedingung beim Umformulieren verloren |
| F-2 | MEDIUM | Das `open` des BLF ist die Eröffnung selbst: Es setzt den Zugriff von `ISSUED` auf `OPENED` und gelingt nur aus `ISSUED` (Open IAM SPEC-652 Nr. 2 und Nr. 3 a). Die Überarbeitung nennt es „Prüfung … vor der Zugriffseröffnung“, dazu neu „unmittelbar“ ohne Maß. Szenario: Ein Adapter prüft vorab oder wiederholt nach einem Timeout; der Zugriff gilt beim BLF schon als eröffnet, die zweite Prüfung wird abgelehnt. | LH-FA-07; Open IAM SPEC-652 | `spec/lastenheft.md` · „Prüfung durch den BLF unmittelbar vor der Zugriffseröffnung“ (Z. 789) | nein — Vertragsfall `PEP-CT-01` deckt den Fall nicht | Zustandsändernde Operation als Prüfung benannt |
| F-3 | MEDIUM | Die Überarbeitung lässt beim Vertragsfall Vertrauensankersperre das Ergebnis „Wiederherstellung mit PROTECTIVE_OPERATION und TRUST_ARCHIVE_RECOVERED“ weg; übrig sind nur zwei Verbote. Szenario: Nach Abbruch und Wiederanlauf geht die Sperre verloren; der Fall besteht nach Wortlaut trotzdem, obwohl der BLF die Übernahme der Sperre verlangt. | LH-FA-19; Open IAM SPEC-659 `PEP-CT-08` | `spec/lastenheft.md` · „keine Sperre ohne Nachweis, keine zweite Sperre“ (Z. 566) | nein — nur Textvergleich | Erwartetes Ergebnis beim Umformulieren verloren |
| F-4 | MEDIUM | Aus „Für diesen Entwurf gelten“ wurde eine unbedingte Vorgabe, und der Satz „Konkrete Laufzeitversionen und Adaptertechnologien werden erst nach Freigabe festgelegt“ entfiel ersatzlos. Szenario: Mit `Accepted` ist Kotlin/JVM ohne bestätigte Entscheidung nur noch per Change Request änderbar, und dem Nachweis „Kompatibilitätsmatrix“ fehlt die Angabe, wann und wo die zu prüfenden Versionen festgelegt werden. | LH-RB-04, LH-RB-05 | `spec/lastenheft.md` · „Der wiederverwendbare Kern ist in Anlehnung an die IDA-Projekte in Kotlin/JVM umgesetzt.“ (Z. 763); „Es gilt die MIT-Lizenz in Anlehnung an die IDA-Projekte.“ (Z. 757) | nein | Vorläufige Vorgabe zur festen verschärft |
| F-5 | MEDIUM | Weder das ordentliche Ende eines Zugriffs noch der Abgleich nach unklarem Ausgang der Eröffnung ist als Pflicht genannt. Szenario: Ein beendeter Request oder eine verlorene `open`-Antwort bleibt beim BLF eröffnet; bei `validUntil` fordert der BLF die Beendigung an und verweigert bis zu deren Nachweis neue Erlaubnisse für dasselbe Paar aus Subjekt und Ressource. | LH-FA-07, LH-FA-15; Open IAM SPEC-652 Nr. 2, SPEC-653 Nr. 4 und Nr. 5 c | `spec/lastenheft.md` · „Ausgang oder Nichterreichbarkeit verhindern die Weiterleitung“ (Z. 214); „tatsächliche Beobachtungen mit gebundener Entscheidung, Zugriff und zugrunde liegender Sequenz“ (Z. 446) | nein — kein Vertragsfall in LH-FA-19 deckt es | Vertragspflicht des Lebenszyklus fehlt |
| F-6 | MEDIUM | Die BLF-Absätze in LH-FA-05 bis LH-FA-19 schreiben Mechanik des fremden Vertrags fest (Bindungsprüfwert, monotone Sequenz, Epoche, atomare Auditierung), obwohl der jeweils kompatible BLF-Vertrag maßgeblich sein soll. Szenario: Der BLF ändert seine Ordnung der Mitteilungen; das Lastenheft verlangt weiter die alte und die Anbindung kann nicht beides erfüllen, bis ein Change Request vorliegt. | M3 §Ziel-Form: Spezifikation; LH-FA-06, LH-FA-12 | `spec/lastenheft.md` · „anhand ihrer Kennung und monotonen Sequenz idempotent und geordnet zu verarbeiten“ (Z. 364); „Epoche, Restore-Sperre und autoritativer Zugriffszustand“ (Z. 517) | nein | Technische Festlegung im Vertrags-Stratum |
| F-7 | MEDIUM | „Schutzprofil“ trägt Fristen, Bereitschaft, Eskalation und Freigabe, ist aber nicht definiert; daneben stehen unerklärt Entscheidungsprofil, Protokollprofil, Prüfprofil, Nachweisprofil und Pflichtprofil. Szenario: Zwei Parteien zählen bei der Abnahme verschiedene Profile, und für eines fehlt die Entzugsfrist, ohne dass die Sperre aus LH-QA-03 greift. | LH-QA-03, LH-FA-09, LH-FA-18; Glossar | `spec/lastenheft.md` · „Messende je Schutzprofil nicht verbindlich festgelegt sind“ (Z. 692); „Für jedes unterstützte Protokollprofil“ (Z. 724) | nein | Tragender Begriff ohne Definition |
| F-8 | MEDIUM | Die Einheit „Zugriff“ ist nicht bestimmt; „Aufruf“, „Request“, „Anfrage“ und „Zugriff“ stehen nebeneinander. Szenario: Ein Adapter behandelt eine Sitzung oder Keep-Alive-Verbindung als einen Zugriff und leitet nach einer Eröffnung viele Requests weiter, ein anderer eröffnet je Request; beide berufen sich auf denselben Satz. | LH-FA-07, LH-FA-12 | `spec/lastenheft.md` · „vor jeder tatsächlichen Zugriffseröffnung eine erfolgreiche Eröffnungsprüfung“ (Z. 212) | nein | Tragender Begriff ohne Definition |
| F-9 | MEDIUM | Freigabe und Abnahme hängen an „Pflichtfällen“, „Pflichtvertragsfällen“, „Schutzvertragsfällen“ und „Pflichtfähigkeiten“, die nur für den BLF und teils für HTTP benannt sind. Szenario: Für das Tokenprofil oder einen PDP-Wechsel legt der Implementer die Fälle selbst fest und besteht mit einer beliebig kleinen Menge. | LH-FA-05, LH-FA-16, LH-FA-19, LH-QA-01 | `spec/lastenheft.md` · „anwendbaren Pflichtfälle bestehen“ (Z. 479); „Die unabhängigen Schutzprofile werden gegen ihre eigenen Verträge geprüft.“ (Z. 573) | nein | Prüfmenge nicht bestimmt |
| F-10 | MEDIUM | LH-QA-02, LH-QA-03, LH-QA-04 und LH-QA-08 nennen keine Werte, sondern verschieben sie auf eine spätere Freigabe; wer freigibt und wo der Wert verbindlich steht, fehlt, und LH-QA-02 mischt „Release“ und „Abnahme“. Szenario: Der Lieferant gibt sich eine p99-Grenze von mehreren Sekunden selbst frei und erfüllt die Anforderung. | LH-QA-02, LH-QA-03, LH-QA-04, LH-QA-08; `v7.2.0` · `templates/spec/lastenheft.template.md` §4 | `spec/lastenheft.md` · „innerhalb eines vor Release freigegebenen Lastprofils liegen“ (Z. 683) | nein | Messgröße ohne Grenzwert und Zuständigkeit |
| F-11 | MEDIUM | Zentrale Kriterien sind nur am BLF-Profil prüfbar: Der Happy Path von LH-FA-07 verlangt die Eröffnungsprüfung, LH-FA-12 hat kein Kriterium für Restgültigkeit von Offline-Tokens. Szenario: Das BLF-Profil ist mangels Vertrag gesperrt; für das Token-Pflichtprofil gibt es dann keinen ausführbaren Positivfall der Durchsetzung und keinen Fall zum Entzug. | LH-FA-07, LH-FA-12, LH-RB-01; M3 §Ziel-Form: Akzeptanzkriterium | `spec/lastenheft.md` · „erfolgreiche Eröffnungsprüfung im BLF-Profil. Wenn: der unveränderte Request“ (Z. 227); „Für Offline-Token-Profile ist die maximale Restgültigkeit“ (Z. 351) | nein | Zusage ohne Akzeptanzkriterium |
| F-12 | MEDIUM | Offen ist, ob das Produkt ohne BLF-Profil abnahmefähig ist: LH-FA-06 ist eine Muss-Anforderung, zugleich sperren fehlende BLF-Funktionen nur dieses Profil. Szenario: Bei der Abnahme liegt kein kompatibler BLF vor; der Auftraggeber sieht LH-FA-06 als nicht erfüllt, der Lieferant das Produkt als abnahmefähig. | LH-FA-06, LH-FA-19, LH-RB-02 | `spec/lastenheft.md` · „sperren das BLF-Profil, nicht unabhängige Tokenprofile“ (Z. 176); „tokenbasierte Variante bleibt unabhängig davon nutzbar“ (Z. 744) | nein | Abnahmeumfang nicht entschieden |
| F-13 | MEDIUM | Von drei Pflichtvarianten decken die Kriterien nur Sidecar und eingebettete Integration ab; der eigenständige HTTP-Proxy und der Betrieb außerhalb von Kubernetes haben keines, auch LH-QA-05 nennt sie nicht. Szenario: Der Proxy wird nicht geliefert, und alle drei Kriterien bestehen. | LH-FA-16, LH-QA-05 | `spec/lastenheft.md` · „Pflichtvarianten sind Sidecar, eigenständiger HTTP-Proxy und eingebettete Integration“ (Z. 473) | nein | Zusage ohne Akzeptanzkriterium |
| F-14 | MEDIUM | Weitere tragende Zusagen haben kein Kriterium: Trennung gemeinsamer Antwortspeicher nach Berechtigungskontext (LH-FA-23 prüft nur fremde Mandanten), Absturz zwischen Weiterleitung und Ergebnis (LH-FA-15), Verlust des Nachweises im Betrieb (LH-FA-09). Szenario: Zwei Benutzer desselben Mandanten teilen sich eine zwischengespeicherte Antwort; alle Kriterien von LH-FA-23 bestehen. | LH-FA-23, LH-FA-15, LH-FA-09 | `spec/lastenheft.md` · „keine Daten zwischen unterschiedlichen Berechtigungskontexten offenlegen“ (Z. 655); „Ein Absturz zwischen Weiterleitung und Ergebnis“ (Z. 441); „Ein Verlust des Nachweises ist auch im Betrieb zu erkennen“ (Z. 286) | nein | Zusage ohne Akzeptanzkriterium |
| F-15 | MEDIUM | Happy Path und Negative von LH-FA-11 prüfen das Verhalten des Backends, nicht das von Open PEP; ähnlich das Negative von LH-FA-10. Szenario: Ein fehlerhaftes Backend ändert trotz eigener Verweigerung seinen Zustand, und Open PEP fällt durch die Abnahme, obwohl die fachliche Verantwortung laut Geltungsbereich bei der Anwendung liegt. | LH-FA-11, LH-FA-10; §1 | `spec/lastenheft.md` · „Wenn: das Backend den Zugriff verweigert. Dann: keine geschützte Zustandsänderung erfolgt“ (Z. 340); „Dann: das Backend akzeptiert ihn nicht“ (Z. 320) | nein | Kriterium außerhalb der Systemgrenze |
| F-16 | MEDIUM | LH-FA-13 stellt den Ausfall der Auditierung ins Ermessen des Profils, LH-FA-15 verlangt Erfassung allgemein und einen dauerhaften Beginn nur für „nachweispflichtige“ Zugriffe, ohne diese zu bestimmen. Szenario: Ein Profil lässt bei Audit-Ausfall weiter durch und erklärt seine Zugriffe für nicht nachweispflichtig; der Zugriff bleibt ohne Spur, ohne dass ein Kriterium anschlägt. | LH-FA-13, LH-FA-15 | `spec/lastenheft.md` · „Ausfall der Auditierung werden je Schutzprofil behandelt“ (Z. 395); „Für nachweispflichtige Zugriffe“ (Z. 440) | nein | Fehlerverhalten nicht eindeutig |
| F-17 | MEDIUM | Es fehlt ein Mindestumfang des HTTP-Zugriffs: keine Version und keine Aufrufart (etwa Streaming, WebSocket) ist als Pflicht oder als ausgeschlossen genannt. Szenario: Eine Lieferung, die nur HTTP/1.1 ohne Streaming zulässt und alles andere verweigert, erfüllt jedes Kriterium, der Betreiber erwartet aber HTTP/2. | LH-FA-19, LH-FA-20; M3 §Regeln gegen typische Fehlannahmen | `spec/lastenheft.md` · „Nicht unterstützte Upgrades, Tunnel und Streaming-Formen werden verweigert“ (Z. 593); „Unterstützung beliebiger Protokolle in der ersten Version“ (Z. 584) | nein | Mindestumfang nicht bestimmt |
| F-18 | LOW | 16 Boundary-Kriterien beginnen mit „ein aktives Schutzprofil“, 16 Negative-Kriterien mit „die betreffende Schutzkonfiguration“. Die Vorbedingung nennt keinen Randfall und keine ungültige Eingabe; der eigentliche Zustand steht im Wenn-Teil. | `v7.2.0` · `templates/spec/lastenheft.template.md` §3 | `spec/lastenheft.md` · z. B. „Gegeben: ein aktives Schutzprofil. Wenn: ein unbekannter Pfad eingeht“ (Z. 60) | ja — Textsuche | Vorbedingung ohne Aussage |
| F-19 | LOW | Nach Wortlaut endet an der Gültigkeitsgrenze die „Durchsetzung“, also der Schutz; gemeint ist nach dem Boundary-Kriterium derselben Anforderung die Nutzung. | LH-FA-12; M3 §Kernidee | `spec/lastenheft.md` · „Er muss die lokale Durchsetzung spätestens an dieser Grenze beenden“ (Z. 361) | nein | Wortlaut widerspricht Kriterium |
| F-20 | LOW | „Zugriffsschlüssel“ liest sich als Zugangsdatum; im BLF-Vertrag ist die je Enforcement Point eindeutige Zugriffskennung (`accessId`) kollisionsfrei zu halten. | LH-FA-06; Open IAM SPEC-652 Nr. 2 | `spec/lastenheft.md` · „dürfen keine Zugriffsschlüssel kollidieren lassen“ (Z. 186) | nein | Mehrdeutiger Begriff |
| F-21 | LOW | Zwei Out-of-Scope-Angaben beschreiben Verbotenes statt nicht Gefordertes; „nicht gefordert“ ist schwächer als das Verbot in der Beschreibung. | LH-FA-10, LH-FA-13; M3 §Regeln gegen typische Fehlannahmen | `spec/lastenheft.md` · „Fail-open als Verfügbarkeitsstrategie“ (Z. 408); „Vertrauen in ungesicherte Header allein“ (Z. 322) | nein | Verbot als Out-of-Scope geführt |
| F-22 | LOW | Das Boundary-Kriterium lässt einen „unbekannten“ Pfad durch, wenn die Route ausdrücklich öffentlich ist. Eine ausdrücklich festgelegte Route ist nicht unbekannt; ob ein öffentlicher Platzhalter genügt, bleibt offen. | LH-FA-01 | `spec/lastenheft.md` · „außer bei ausdrücklich öffentlicher Route“ (Z. 61) | nein | Kriterium in sich widersprüchlich |
| F-23 | LOW | Die Beschreibung sperrt jede nicht abgestimmte Instanz, das Boundary-Kriterium nur Freigaben mit älterem Stand nach einem Entzug. Neue Schutzregeln ohne Entzug sind damit nicht geprüft. | LH-FA-14 | `spec/lastenheft.md` · „Nicht abgestimmte Instanzen dürfen betroffene Zugriffe nicht freigeben“ (Z. 417); „nach wirksamem Entzug mit einem älteren Stand freigeben“ (Z. 427) | nein | Kriterium enger als Beschreibung |
| F-24 | LOW | Das Glossar deckt den Sprachgebrauch nicht: „Principal“ ist als Aufrufer definiert, LH-FA-03 führt auch den PEP als Principal; „Subjekt“ und „BLF-Orakel“ fehlen; „Auflage“ ist stets verpflichtend, der BLF kennt auch nicht verpflichtende (`mandatory`); „Fail Closed“ wird im Text nicht verwendet. | LH-FA-03, LH-FA-08; Open IAM SPEC-650 Nr. 1 | `spec/lastenheft.md` · „Durch Aussteller und Kennung eindeutig gebundener Aufrufer“ (Z. 784); „Verpflichtende Bedingung oder Maßnahme einer Zugriffsentscheidung“ (Z. 786) | nein | Glossar deckt Begriffe nicht |
| F-25 | LOW | Als Autor steht ein Werkzeug, und kein Stakeholder ist als Auftraggeber benannt; wer `Accepted` erklärt, ist nicht erkennbar. Auch die für den Versions-Bump in Bezug genommene Konvention ist in `harness/conventions.md` nicht deklariert. | `v7.2.0` · `regelwerk/grundlagen-source-precedence.md` §Spec-Stratifizierung | `spec/lastenheft.md` · „Projektentwurf (ChatGPT)“ (Z. 7); „Versions-Bump gemäß den Repository-Konventionen“ (Z. 797) | nein | Abnahmezuständigkeit nicht benannt |
| F-26 | LOW | Der Plattformbetreiber erwartet eine ausfallsichere Integration; keine Anforderung sagt Verfügbarkeit zu, LH-FA-13 regelt nur die Verweigerung bei Fehlern. | LH-FA-13; `v7.2.0` · `templates/spec/lastenheft.template.md` §4 | `spec/lastenheft.md` · „Reproduzierbare, ausfallsichere Integration in Kubernetes und andere Umgebungen“ (Z. 36) | nein | Erwartung ohne Anforderung |
| F-27 | LOW | Die Entscheidungsfälle des BLF sind als Regressionen „relevant“; ob sie zur Abnahme bestanden sein müssen, sagt der Satz nicht. | LH-FA-19 | `spec/lastenheft.md` · „zusätzlich als Schnittstellenregressionen relevant“ (Z. 569) | nein | Verbindlichkeit unklar |
| F-28 | INFO | Die Überarbeitung nimmt Kennungen, Port- und Code-Namen sowie den Link auf Open IAM aus dem Lastenheft. Das folgt der Straten-Trennung; die Angaben stehen samt gepinntem Commit in `spec/specification.md` (`SPEC-013`, LH-FA-19.a). Im Vertrag selbst ist der Umfang des BLF-Vertrags seither nur noch umschrieben. | M3 §Regeln gegen typische Fehlannahmen | `spec/lastenheft.md` · „Maßgeblich ist der von Open IAM veröffentlichte Vertrag des BLF“ (Z. 26) | nein | Externe Referenz ins Technik-Stratum verlagert |
| F-29 | INFO | Doppelungen, derzeit ohne Widerspruch: JWT-Pflichtprofil in LH-FA-02 und LH-RB-01, Fehlerverhalten in LH-FA-13 und LH-QA-03, Grenzen in LH-FA-20 und LH-QA-08. | Maintainability | `spec/lastenheft.md` · „Pflichtprofil umfasst signierte JWT-Access-Tokens“ (Z. 75) | nein | Zusage doppelt geführt |
| F-30 | INFO | Zwei Vertragsfälle sind ungenauer als das BLF-Orakel: Ein veralteter Bericht wird dort gespeichert und als veraltet gekennzeichnet, nicht schlicht abgewiesen; eine aktuelle Invalidierung „wirkt“ hier, dort ist der Zugriff beendet. | LH-FA-19; Open IAM SPEC-652 Nr. 3 b, SPEC-659 | `spec/lastenheft.md` · „Veralteter Bericht wird abgewiesen; Zustand unverändert“ (Z. 561); „Aktuelle Invalidierung wirkt; ältere Mitteilung bleibt wirkungslos“ (Z. 560) | nein | Fremdvertrag ungenau wiedergegeben |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Gliederung gegen die Vorlage (§1 bis §7, Kopf, Historie) | geprüft, ohne Befund außer F-25 |
| ID-Schema, Eindeutigkeit und Lückenlosigkeit der `LH-*` | geprüft, ohne Befund |
| Vollständigkeit der Pfade: 23 Anforderungen mit Happy Path, Boundary, Negative und Out-of-Scope | geprüft, ohne Befund (Form); Inhalt siehe F-11 bis F-23 |
| Decken-Regel: Verweise auf ADR, Slice, Welle, Spezifikation, Architektur | geprüft, ohne Befund |
| LH-FA-02, LH-FA-17, LH-FA-21, LH-FA-22 | geprüft, ohne eigenen Befund; LH-FA-02 nur Doppelung F-29, alle vier mit F-18 |
| LH-QA-06, LH-QA-07, LH-RB-03 | geprüft, ohne Befund |
| Art der Randbedingungen (technisch, rechtlich) und Nachweisfeld | geprüft, ohne Befund |
| Globales Out-of-Scope (§5) gegen Anforderungen und Geltungsbereich | geprüft, ohne Befund |
| BLF-Aussagen zu Auflagenphasen, Beendigungsfähigkeit, Gültigkeit, Invalidierung, Restore-Sperre und Epoche | geprüft gegen SPEC-650 bis SPEC-655, ohne sachlichen Widerspruch; Lücken siehe F-2 und F-5 |
| Wortweiser Vergleich mit der Auftraggeber-Fassung | vollständig geprüft; Bedeutungsänderungen nur F-1 bis F-4, Verlagerung F-28 |
| `spec/specification.md` | nur zur Straten-Abgrenzung gelesen, nicht Gegenstand |
| `spec/architecture.md`, `docs/plan/adr/` | nicht prüfbar: Vorlage bzw. leer |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 17 |
| LOW | 10 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Profilbedingung beim Umformulieren verloren · Zustandsändernde Operation als Prüfung
benannt · Erwartetes Ergebnis beim Umformulieren verloren · Vorläufige Vorgabe zur festen verschärft · Vertragspflicht
des Lebenszyklus fehlt · Technische Festlegung im Vertrags-Stratum · Tragender Begriff ohne Definition · Prüfmenge nicht
bestimmt · Messgröße ohne Grenzwert und Zuständigkeit · Zusage ohne Akzeptanzkriterium · Abnahmeumfang nicht entschieden
· Kriterium außerhalb der Systemgrenze · Fehlerverhalten nicht eindeutig · Mindestumfang nicht bestimmt · Vorbedingung
ohne Aussage · Wortlaut widerspricht Kriterium · Mehrdeutiger Begriff · Verbot als Out-of-Scope geführt · Kriterium in
sich widersprüchlich · Kriterium enger als Beschreibung · Glossar deckt Begriffe nicht · Abnahmezuständigkeit nicht
benannt · Erwartung ohne Anforderung · Verbindlichkeit unklar · Externe Referenz ins Technik-Stratum verlagert · Zusage
doppelt geführt · Fremdvertrag ungenau wiedergegeben

## Verdikt

**Merge-blockierend:** ja für den Wechsel auf `Accepted`, nein für das Weiterführen als `Draft`. Die Abweichung für
`Draft` ist begründet: Vor `Accepted` ist das Lastenheft frei änderbar und verspricht noch nichts
(`v7.2.0` · `regelwerk/grundlagen-source-precedence.md` §Spec-Stratifizierung).

Als Vertrags-Stratum trägt das Dokument in Form, Kennungen und Referenz-Richtung. Als Abnahmegrundlage trägt es noch
nicht: Der Abnahmeumfang (F-12, F-13, F-17), die Prüfmengen und Grenzwerte (F-9, F-10) und die Grundbegriffe „Zugriff“
und „Schutzprofil“ (F-7, F-8) sind offen. F-1 bis F-4 stammen aus der redaktionellen Überarbeitung und weichen von der
Fassung des Auftraggebers ab. Ein HIGH liegt nicht vor: Kein Befund verlangt oder erlaubt ausdrücklich einen Zugriff
ohne gültige Freigabe.

**Übergabe:** Findings gehen an den Autor des Lastenhefts; F-4, F-10, F-12, F-13 und F-17 brauchen eine Entscheidung des
Auftraggebers. Eine Slice-Closure gibt es nicht, die Finding-Klassen bleiben deshalb vorerst nur hier. Dieser Report ist
ein **Lauf-Beleg** (Audit: dieser Stand, dieser Skill, dieses Modell, dieses Verdikt). Er ersetzt keine Verifikation;
DoD- und Spec-Konformität prüft der Verifier separat (Modul 11).
