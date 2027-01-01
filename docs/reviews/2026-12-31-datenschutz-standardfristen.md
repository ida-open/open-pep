# Datenschutzprüfung — Standardfristen für Nachweise und Betriebslogs

**Datum:** 2026-12-31. **Gegenstand:** `spec/lastenheft.md`, LH-QA-04 und LH-FA-15, Arbeitsstand nach `f64ce80`.

**Prüfer:** Claude (KI-Agent), derselbe Lauf, der die geprüften Texte bearbeitet hat; keine unabhängige Prüfung.

**Rolle:** Fachliche Vorprüfung der Standardwerte, keine Rechtsberatung. Sie ersetzt weder die Entscheidung des
Auftraggebers noch die Prüfung durch den Betreiber und dessen Datenschutzbeauftragte. Verantwortlich im Sinne der DSGVO
ist der Betreiber, nicht das Projekt.

## Ergebnis

| Standardwert | Urteil | Empfehlung |
|---|---|---|
| Betriebslogs 30 Tage | vertretbar | beibehalten |
| Durchsetzungsnachweise 400 Tage | als Standard **nicht ausreichend begründet** | auf 180 Tage senken; länger nur durch ausdrückliche Einstellung mit dokumentiertem Zweck |
| Löschung binnen 7 Tagen nach Ablauf | vertretbar | beibehalten |

400 Tage sind nicht generell unzulässig. Ein Betreiber kann sie mit einem konkreten Zweck begründen, etwa einem
jährlichen Prüfzyklus. Das Framework kennt diesen Zweck nicht und kann ihn deshalb nicht im Standardwert vorwegnehmen.

## Welche Daten betroffen sind

Durchsetzungsnachweise enthalten Kennungen, Zustände und Prüfwerte, keine Tokens, Zugangsdaten oder Kontextwerte
(LH-FA-15). Personenbezogen sind sie trotzdem: Sie zeigen, wer wann auf welche Ressource zugegriffen hat. Weil jeder
geschützte Zugriff nachweispflichtig ist, solange die Konfiguration ihn nicht ausnimmt, entsteht je Person ein
lückenloses Nutzungsprotokoll. Bei Beschäftigten eignet es sich zur Verhaltens- und Leistungskontrolle.

Betriebslogs können Personenbezug haben, etwa über Netzadressen. Das Lastenheft schließt nur Tokens und Secrets aus.

## Maßstäbe

| Quelle | Aussage | Folge |
|---|---|---|
| DSGVO Art. 5 Abs. 1 lit. c und e, Art. 25 Abs. 2 | Datenminimierung, Speicherbegrenzung, datenschutzfreundliche Voreinstellung auch bei der Speicherfrist | Der Standardwert darf nur so lang sein, wie der Zweck es verlangt |
| [CNIL, Empfehlung zur Protokollierung](https://www.cnil.fr/sites/cnil/files/atoms/files/recommandation_-_journalisation.pdf), Nr. 8 | sechs Monate bis ein Jahr genügen in den meisten Fällen | 400 Tage liegen darüber |
| ebenda, Nr. 16 bis 19 | länger als ein Jahr, meist höchstens drei Jahre, bei nachgewiesenem Risiko und dokumentiertem Prüfverfahren | Begründung kann nur der Betreiber liefern |
| ebenda, Nr. 22 | werden die Quelldaten kürzer als sechs Monate gespeichert, sollen Protokolle keine Personendaten daraus behalten oder nur Pseudonyme | kürzere Fristen müssen einstellbar sein |
| [SDM-Baustein 43 „Protokollieren“ V2.0](https://www.datenschutz-mv.de/static/DS/Dateien/Datenschutzmodell/Bausteine/SDM-V3.1_Protokollieren_V2.0.pdf), M43.21.09 | Löschfristen sind festzulegen; die fachlich begründete Frist ist maßgebend | keine feste Zahl, der Zweck entscheidet |
| [BSI-Mindeststandard Protokollierung und Detektion 2.1](https://www.bsi.bund.de/SharedDocs/Downloads/DE/BSI/Mindeststandards/MST_BSI_PD_Version_2_1.pdf?__blob=publicationFile&v=6), PD.2.1.04 | Speicherdauer soll je nach eigener Prüfung auf „bspw. 90 Tage“ festgelegt werden; danach ist zu löschen | gilt für die Bundesverwaltung, sonst Orientierung; für Angriffserkennung können 30 Tage zu kurz sein |

CNIL, SDM und BSI sind in den verlinkten Fassungen gelesen. Die CNIL ist die französische Aufsicht; ihre Empfehlung ist
in Deutschland nicht bindend. Die DSGVO-Artikel sind aus Fachkenntnis angeführt, nicht am Gesetzestext nachgeschlagen.

## Warum 400 Tage hier nicht tragen

- Der Wert entspricht `DECISION_RECORD_RETENTION` von Open IAM (SPEC-672). Dort gilt er für Entscheidungssätze; eine
  Begründung der Höhe ist an der gelesenen Stelle (SPEC-656 Nr. 2) nicht angegeben.
- Im BLF-Profil führt der BLF den maßgeblichen Entscheidungssatz ohnehin so lange. Eine gleich lange zweite Ablage
  bei Open PEP ist damit nicht begründet.
- 180 Tage entsprechen ungefähr dem unteren Ende der CNIL-Spanne. Wer jährlich prüft, stellt eine längere Frist ein.

**Alternative:** 365 Tage. Das deckt einen jährlichen Prüfzyklus ab und bleibt etwa im Rahmen der CNIL, ist als
Voreinstellung für alle Betreiber aber schwerer zu begründen.

## Weitere Befunde

| ID | Befund | Vorschlag |
|---|---|---|
| DS-1 | Der Standard von 400 Tagen ist nicht begründet (siehe oben). | 180 Tage; eine längere Frist verlangt einen dokumentierten Zweck in der Schutzkonfiguration |
| DS-2 | LH-FA-15 verlangt, dass fehlende Einträge erkannt werden; LH-QA-04 verlangt Löschung. Ohne Regel meldet die Prüfung jede fristgerechte Löschung als Manipulation. | Fristgerechte Löschung hinterlässt einen prüfbaren Vermerk ohne Personenbezug und ist von einer Manipulation unterscheidbar |
| DS-3 | Es fehlt eine Regel, wie einzelne Nachweise bei einem Vorfall oder Rechtsstreit über die Frist hinaus bleiben. Ohne sie verlängert ein Betreiber die Frist für alle. | Befristete, begründete Ausnahme von der Löschung für benannte Nachweise |
| DS-4 | Zugriffe auf die Nachweise selbst werden nicht festgehalten; der SDM-Baustein 43 empfiehlt das. | Lesezugriff nur für berechtigte Rollen; jeder Zugriff wird protokolliert |
| DS-5 | Für Betriebslogs ist nur ausgeschlossen, dass sie Tokens oder Secrets enthalten. | Personenkennungen und Netzadressen nur, soweit für den Betrieb erforderlich, sonst gekürzt oder pseudonymisiert |
| DS-6 | Fristen gelten je Ablage; ob sie je Mandant einstellbar sind, ist offen. | Einstellung je Mandant, da dessen Verantwortlicher sie bestimmt |

## Was beim Betreiber bleibt

- Zweck, Rechtsgrundlage und Frist für seinen Einsatz festlegen und dokumentieren
- Betroffene informieren; bei Beschäftigtendaten die Mitbestimmung klären
- prüfen, ob eine Datenschutz-Folgenabschätzung nötig ist
- Fristen auch in Sicherungen und in nachgelagerten Ablagen durchsetzen

## Entscheidung

Der Auftraggeber (`pt9912`) hat am 2027-01-01 DS-1 bis DS-6 angenommen, DS-1 mit 180 Tagen. Eingetragen sind sie im
Lastenheft in LH-FA-15 (DS-2, DS-4) und LH-QA-04 (DS-1, DS-3, DS-5, DS-6). Ergebnis und Befunde oben beschreiben den
Stand vor dieser Änderung.

Nach dem Review r4 hat der Auftraggeber am selben Tag ergänzend entschieden:

- Diese Prüfung genügt für die Standardwerte, obwohl sie nicht unabhängig ist; ihre Grenzen stehen unter „Rolle“. Die
  Bedingung, dass eine Datenschutzprüfung vorliegt, ist erfüllt und aus LH-QA-04 gestrichen.
- Die Mindestfrist für Nachweise beträgt 30 Tage, und eine Verkürzung gilt nur für neue Nachweise.
- Das Projekt liefert eine einfache selbst verwaltete Nachweisablage.
