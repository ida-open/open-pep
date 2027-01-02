# Review-Report: Spezifikation, Nachtrag zum BLF-Vertrag — 2027-01-01

**Review-Art:** Design — geprüft wird das Technik-Stratum gegen das Lastenheft und gegen den externen Vertrag des BLF.

**Gegenstand:** die nicht committete Änderung an `spec/specification.md` auf Basis von `930c3f9`, dazu die Änderungen
aus `0efe7a3` an `spec/specification.md` und `spec/architecture.md`, soweit sie noch gelten.

| Datei | Stand (SHA-256, gekürzt) |
|---|---|
| `spec/specification.md` | `1a94ee31a945…4a04a5a` |
| `spec/architecture.md` | `ec9fa042668c…6f0b39` |
| `spec/lastenheft.md` | `25b60630b928…69883c5` |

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

**Eingangs-Kontext:**

- `AGENTS.md` §3, `spec/lastenheft.md` (LH-FA-06, LH-FA-07, LH-FA-12, LH-FA-15, LH-FA-18, LH-FA-19, LH-QA-03)
- `spec/specification.md` ganz, `spec/architecture.md` §3 bis §6
- `slice-001` (Fernzugriff auf den BLF); einen Slice-Plan zur Änderung selbst gibt es nicht
- Open IAM, `spec/specification.md` im Commit `6c10d2f2c`: SPEC-646, SPEC-647, SPEC-650 bis SPEC-653, SPEC-655 bis
  SPEC-659, SPEC-664 bis SPEC-670; dort auch LH-FA-61 a) bis i)

Kennungen mit dem Zusatz „IAM“ stammen aus Open IAM, alle anderen aus diesem Repo.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills. Der Pfad ist `spec/specification.md`, sofern nichts anderes steht.
Verifizierbar ist keines durch einen heutigen Gate-Lauf; die Vertragsfälle zum BLF gibt es hier noch nicht.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Nach einer abgewiesenen oder wirkungslosen `RESTRICTION_VERIFIED` lässt Nr. 2 b) den Zugriff in jedem Zustand außer `EXTENDED` eingeschränkt weiterlaufen, auch wenn der gelieferte Stand eine neuere Beendigung zeigt. Szenario: `RESTRICT` mit `sequence` n; danach neue Invalidierung und Maßnahme `TERMINATE` mit n+2, deren Mitteilung noch nicht zugestellt ist. Der Bericht kommt als `ENFORCEMENT_REPORT_STALE` mit `TERMINATION_REQUESTED` und n+2 zurück. Nach Nr. 2 b) und `SPEC-009` („Maßnahme der Mitteilung“, bekannt ist `RESTRICT`) läuft der Zugriff weiter, längstens bis `validUntil`. Ebenso verlangt `SPEC-010` kein Ende, wenn der PEP die Mitteilung nie erhielt und erst `EFFECT_UNKNOWN` liest. | LH-FA-12, LH-FA-07; SPEC-652 Nr. 2, Nr. 3 b) und Nr. 6 f) IAM, LH-FA-61 h) IAM | „Zugriff danach nicht in `EXTENDED`, bleibt er eingeschränkt“ (Z. 122); „ist keine bekannt, beenden“ (`SPEC-009`); „als offene Exposition ausweisen“ (`SPEC-010`) | nein | Fail-open bei bekanntem neuerem Stand |
| F-2 | HIGH | Die Reaktion nach `EXTENDED` erzeugt ein Ende, das sich beim BLF nicht mehr melden lässt: Jeder Bericht braucht den `bindingDigest` der neuen Entscheidung. Szenario: Ein neuer Modellstand invalidiert alle Entscheidungen des Mandanten, die Neubewertung führt nach `EXTENDED`, und Open PEP beendet. Der BLF führt den Zugriff weiter, fordert ab `validUntil` `TERMINATE` an, erhält keinen gültigen Nachweis und verweigert danach jede neue Erlaubnis für dasselbe Paar aus Subjekt und Ressource (`DECISION_MEASURE_PENDING`); auch `DISMISS` hebt das nicht auf. Auch jede erfolgreich nachgewiesene Einschränkung endet so. Der Vertrag bietet mit einem neuen `decide` zu derselben `accessId` einen Weg, den die Festlegung nicht berücksichtigt (siehe Antwort 3). | LH-FA-07, LH-FA-12, LH-FA-15; SPEC-647 Nr. 4 IAM, SPEC-652 Nr. 2 IAM, SPEC-653 Nr. 2 a), Nr. 4 und Nr. 5 c) bis e) IAM | „Ohne deren `bindingDigest` beendet Open PEP den“ (Z. 125); „unter der neuen Entscheidung weiterführen“ (`SPEC-030`) | nein | Ende ohne meldbaren Nachweis |
| F-3 | MEDIUM | Die Mitteilungsart `INVALIDATE` kommt nicht vor; geregelt sind nur `TERMINATE` und `RESTRICT`. Der Vertrag schreibt die Mitteilung schon mit der Invalidierung, also vor der Maßnahme. Nach `SPEC-008` darf der Zugriff dann nicht fortgesetzt werden; damit wäre der Ablauf nach `RESTRICT` nie erreichbar. Wer stattdessen auf die Maßnahme wartet, lässt den Zugriff bis dahin unverändert laufen und verfehlt den Beginn der Beendigung binnen 1 s. | LH-FA-12, LH-QA-03; SPEC-646 Nr. 4 IAM, SPEC-653 Nr. 2 und Nr. 5 IAM, `PEP-CT-02` | „`TERMINATE` beendet, `RESTRICT` schränkt ein“ (Z. 117); „keine Eröffnung oder Fortsetzung“ (`SPEC-008`) | nein | Ablauf in sich widersprüchlich |
| F-4 | MEDIUM | Reaktionen auf Ausnahmen von `report` stehen nur für `CLOSED` und nur für zwei Codes. LH-FA-06.b verweist aber für jeden abgewiesenen Bericht dorthin. Szenario: `TERMINATION_VERIFIED` oder `RESTRICTION_VERIFIED` trifft auf `PERSISTENCE_UNAVAILABLE`. Der BLF hat nichts gespeichert, und ob Open PEP wiederholt und den Nachweis aufbewahrt, ist offen; geht er verloren, bleibt das Paar gesperrt. | LH-FA-15, LH-FA-12; SPEC-647 Nr. 6 IAM, SPEC-652 Nr. 5 IAM, SPEC-657 Nr. 2 a) IAM | „für einen damit abgewiesenen Bericht gilt LH-FA-15.a“ (Z. 58); „**Abgewiesener Bericht `CLOSED`:**“ | nein | Bericht ohne Behandlung von Wiederholung |
| F-5 | MEDIUM | Zu einem wieder aufgetauchten Zugriff fehlt die verbleibende Exposition. Szenario: Ein Zugriff ist mit `NONE` verifiziert beendet, läuft auf einem Replikat aber weiter und löst beim Ziel einen Vorgang aus. Open PEP beendet ihn innerhalb der Toleranz; `INVENTORY` ändert beim BLF nichts, und mangels weiterem Lauf folgt keine zweite Meldung. Der BLF behält `NONE`, obwohl der Vertrag ein späteres `POSSIBLE` annimmt und die Exposition damit wieder öffnet. Zudem bleibt offen, dass `observedAt` eine Beobachtung vor der Beendigung sein muss; `INVENTORY` meldet einen laufenden Zugriff. | LH-FA-12, LH-FA-15, LH-FA-18; SPEC-652 Nr. 3 c) und Nr. 6 d) IAM | „beendet Open PEP ihn sofort, weist den falschen Nachweis aus“ (Z. 163) | nein | Falscher Nachweis bleibt beim BLF bestehen |
| F-6 | LOW | Der Vertrag verlangt bei fehlendem Nachweis den Bericht `EFFECT_UNKNOWN`. Die Spezifikation nennt die Art nur als zulässig und spricht sonst von eigener Ausweisung; der BLF erfährt es dann erst mit Ablauf seiner Frist. Was `TERMINATION_FAILED` auslöst, steht nirgends. | LH-FA-12; SPEC-652 Nr. 6 a) IAM | „Bleibt die Verifikation bis zur vertraglichen Frist aus“ (Z. 130); „ohne Nachweis bleibt der Zugriff als offene Exposition ausgewiesen“ | nein | Vertragspflicht nicht übernommen |
| F-7 | LOW | Die Feldliste der Berichte nennt weder `kind` noch `evidenceRef`, `residualExposure` und `obligationId`. „Meldet getrennt“ lässt einen eigenen Bericht zu; im Vertrag ist `residualExposure` Pflichtfeld desselben Berichts `TERMINATION_VERIFIED`, ohne das er sich nicht bilden lässt. | LH-FA-15; SPEC-652 Nr. 3 und Nr. 6 b) IAM | „Jeder Bericht über `EnforcementPort.report` trägt“; „meldet Open PEP getrennt, ob beim Ziel“ | nein | Vertragsfeld nicht benannt |
| F-8 | LOW | Die Regel zum früheren `validUntil` gilt nur für Einschränkungen. Auch der Weg von `INVALIDATED` nach `EXTENDED` mit gleichen oder schwächeren Auflagen darf die alte Frist nicht verlängern. Welche Auflagen danach gelten, ist ebenfalls offen: Der Stand nennt sie nicht. Der BLF begrenzt die Frist selbst; es fehlt die Festlegung auf Seiten des PEP. | LH-FA-12; SPEC-653 Nr. 5 IAM, SPEC-652 Nr. 3 IAM (`AccessStatus`) | „Keine Einschränkung verlängert die Gültigkeit“ (Z. 124); „gilt die neue Entscheidung, die der Stand nennt“ | nein | Gültigkeit nicht für jeden Übergang festgelegt |
| F-9 | LOW | Nach `ENFORCEMENT_POINT_UNKNOWN` soll sofort `TERMINATION_VERIFIED` folgen. Die Sperre hat die `sequence` aber erhöht, und die Ausnahme liefert keinen Stand; ohne vorheriges `status` ist der Bericht veraltet und wird mit `REFUSED` beantwortet. Die Zeile regelt danach nur „erneute Ausnahme“. | LH-FA-15; SPEC-652 Nr. 3 b) und Nr. 5 d) IAM, SPEC-653 Nr. 2 h) IAM | „was auch bei gesperrter Registrierung zulässig ist“ (Z. 154) | nein | Fehlerverhalten nicht eindeutig |
| F-10 | INFO | Als maßgeblich gelten SPEC-646 bis SPEC-656, SPEC-659 und SPEC-664 IAM. Verwendet werden auch die Codes aus SPEC-658 IAM und die „vertragliche Frist“, die in SPEC-666 IAM mit 60 s steht. | LH-RB-02 | „Maßgeblich sind dort Open IAM SPEC-646 bis SPEC-656“ | nein | Fundstelle unvollständig |
| F-11 | INFO | `INVENTORY` ist im Vertrag die Antwort auf eine Anfrage. Die Meldung eines wieder aufgetauchten Zugriffs ohne Anfrage weist der Vertrag nicht ab, sieht sie aber auch nicht ausdrücklich vor. | SPEC-652 Nr. 3 c) IAM | „meldet ihn mit `INVENTORY`“ (Z. 164) | nein | Vertragsauslegung nicht bestätigt |

## Antworten auf die Leitfragen

**1. Übereinstimmung mit dem Vertrag.** Die einzelnen Aussagen über den BLF stimmen; die Mängel liegen in Auslassungen
und in der Reaktion von Open PEP.

| Aussage | Ergebnis |
|---|---|
| zulässige Berichte bei Sperre (LH-FA-06.b) | stimmt wörtlich mit SPEC-652 Nr. 5 d) IAM überein |
| Ergebnisse von `open` und `report`, `REFUSED` gegen Ausnahme | stimmt (SPEC-652 Nr. 5 IAM); Lücke bei weiteren Ausnahmen: F-4 |
| `RESTRICTION_VERIFIED`, Pflichtnachweis, keine Verlängerung | stimmt (SPEC-652 Nr. 6 f) IAM) |
| Uhrabweichung: Default 5 s, Höchstwert 60 s, Abstand „mehr als“ | stimmt (SPEC-664, SPEC-652 Nr. 3 c) und 6 d) IAM); 60 s bei unbekanntem Wert ist die sichere Seite |
| `INVENTORY` innerhalb der Toleranz ohne Wirkung | stimmt (SPEC-652 Nr. 3 c) IAM) |
| `sequence` mit 64 Bit, Sprünge, reiner Größenvergleich | stimmt (SPEC-652 Nr. 3 b) IAM) |
| `PEP-CT-02`, `PEP-CT-05` | stimmen mit SPEC-659 Nr. 3 IAM überein |

**2. Fail-open, falscher Nachweis, längere Gültigkeit.** Fail-open: F-1, begrenzt durch `validUntil`. Falscher Nachweis:
F-5. Eine tatsächlich verlängerte Gültigkeit wurde nicht gefunden; F-8 ist eine Lücke in der Festlegung. Widersprüche:
LH-FA-12.a Nr. 2 gegen `SPEC-008` (F-3) und gegen `SPEC-009` (F-1).

**3. `bindingDigest` nach `EXTENDED`.** Die Behauptung trifft nur für die Entscheidung zu, die der BLF bei der
Neubewertung selbst erzeugt. Als Begründung für die Reaktion trägt sie nicht.

| Weg | Ergebnis |
|---|---|
| `AccessStatus`, `EnforcementNotice` | nennen `decisionId`, nicht den Prüfwert; bestätigt (SPEC-652 Nr. 3, SPEC-646 Nr. 4 IAM) |
| `AccessDecisionPort.get` | `DecisionView` nennt den Prüfwert nicht, aber `epoch`, `validUntil`, Subjekt, Ressource und Aktion; verlangt `decision.explain` (SPEC-657 Nr. 1 IAM), also ein Zusatzrecht; bestätigt |
| selbst bilden | `epoch` ist nicht geliefert. SPEC-652 Nr. 3 b) IAM sagt nur eine Untergrenze der `sequence` zu; ein Rückschluss daraus ist nicht zugesagt. Zudem reicht der PEP den Wert nach `SPEC-001` unverändert weiter; im Ergebnis bestätigt |
| `decide` mit der ursprünglichen `requestId` | liefert nach SPEC-647 Nr. 1 a) IAM die alte Entscheidung; kein Weg |
| **`decide` mit neuer `requestId` und derselben `accessId`** | **Weg ohne Zusatzrecht.** SPEC-652 Nr. 2 IAM führt `EXTENDED` mit „neue `PERMIT` für denselben Zugriff“ wieder nach `EXTENDED`; die Antwort `Decision` trägt `binding.bindingDigest`. Es ist eine weitere, vollständig geprüfte Entscheidung, die LH-FA-12 „nach dem BLF-Vertrag“ zulässt |

Grenzen dieses Wegs: Er geht erst in `EXTENDED`; vorher verweigert der BLF wegen der offenen Maßnahme. Bei `DENY`,
`CONDITIONAL`, Sperre nach Restore oder Ausfall bleibt es beim Beenden. Was `DENY` am Zustand des bestehenden Zugriffs
ändert, sagt der Vertrag nicht; das und die Absicht hinter der Tabellenzeile sollte Open IAM bestätigen.

Die festgelegte Reaktion ist sicher, weil sie beendet. Angemessen ist sie nicht: Das Ende lässt sich nicht melden, und
nach `validUntil` bleibt das Paar gesperrt (F-2). Vor dem Übergang nach `EXTENDED` ist ein Ende dagegen noch mit dem
alten Prüfwert meldbar, weil der Zugriff bis dahin unter der alten Entscheidung läuft (SPEC-652 Nr. 6 f) IAM).

**4. Was fehlt.** Die Behandlung von `INVALIDATE` (F-3), der Vorrang eines neueren Stands vor der letzten Mitteilung
(F-1), weitere Ausnahmen und deren Wiederholung (F-4), die Meldung `POSSIBLE` nach einem wieder aufgetauchten Zugriff
(F-5), der Bericht `EFFECT_UNKNOWN` bei fehlendem Nachweis (F-6) und die Pflichtfelder der Berichte (F-7).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| LH-FA-07.a und §4 aus `0efe7a3` (`SPEC-002`, `SPEC-027` bis `SPEC-029`) | geprüft, ohne Befund |
| LH-FA-15.a aus `0efe7a3`, Zeilen zu `ENFORCEMENT_REPORT_STALE`, `DECISION_EXPIRED`, `DECISION_INVALIDATED` und „keine Antwort“ | geprüft, ohne Befund |
| LH-FA-12.a Nr. 5, Abstand der schließenden Meldung | nachgerechnet gegen SPEC-652 Nr. 6 d) IAM, ohne Befund |
| `spec/architecture.md` §4 aus `0efe7a3` | geprüft, ohne Befund |
| LH-FA-19.a, `SPEC-001`, `SPEC-031` | geprüft, ohne Befund |
| Decken-Regel und Zielbild | geprüft, ohne Befund; keine ADR-, Slice- oder Wellen-Bezüge und keine Statusnotizen |
| Erweiterung des Lastenhefts | geprüft, ohne Befund |

**Nicht geprüft:** Code und Tests (einen BLF-Adapter gibt es nicht), die Umsetzung in Open IAM, spätere Fassungen des
Vertrags, der Entwurf der Fernverbindung, die übrigen nicht committeten Dateien und die DoD. `make gates` lief nicht.
Die Szenarien sind am Text hergeleitet.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Fail-open bei bekanntem neuerem Stand · Ende ohne meldbaren Nachweis · Ablauf in sich
widersprüchlich · Bericht ohne Behandlung von Wiederholung · Falscher Nachweis bleibt beim BLF bestehen ·
Vertragspflicht nicht übernommen · Vertragsfeld nicht benannt · Gültigkeit nicht für jeden Übergang festgelegt ·
Fehlerverhalten nicht eindeutig · Fundstelle unvollständig · Vertragsauslegung nicht bestätigt

## Verdikt

**Merge-blockierend:** ja, wegen F-1 bis F-5. F-2 ist kein Weg zu Fail-open; HIGH folgt aus der Liste des Skills
(Korrektheitsfehler bei Beendigung und Durchsetzungsnachweis).

F-1, F-3 und F-5 lassen sich in diesem Repo klären. Bei F-2 steht der Weg über `decide` im Vertrag; seine Auslegung
braucht eine Bestätigung von Open IAM.

**Übergabe:** Findings gehen an den Implementer, die Finding-Klassen in die nächste Closure. Dieser Report ist ein
**Lauf-Beleg** und ersetzt keine Verifikation (Modul 11).

---

## Nachprüfung

**Gegenstand:** die überarbeitete, nicht committete Fassung von `spec/specification.md`, SHA-256 `ffd2f4c936d4…6ebc36`,
auf Basis von `930c3f9`. Lastenheft, Architektur, Skill und Vertragsfassung sind unverändert. Der Text oberhalb
beschreibt den ersten Stand; die Nachprüfung steht auf Auftrag in derselben Datei statt in einer eigenen.

### Stand je Finding

| ID | Stand | Beleg |
|---|---|---|
| F-1 | behoben | LH-FA-12.a Nr. 2 c) und d): weiter nur in `OPENED`, `CONTINUING`, `EXTENDED`; `SPEC-009` bindet die Maßnahme an die `sequence`; `SPEC-010` beendet |
| F-2 | teilweise | Nr. 2 e) holt den Prüfwert für einen laufenden Zugriff. Für einen schon beendeten Zugriff bleibt das Ende unmeldbar: N-1, N-2 |
| F-3 | teilweise | Nr. 2 a) regelt `INVALIDATE`. Rest bei Frist und Ablauf: N-4, N-6 |
| F-4 | behoben | LH-FA-15.a, „Ausnahme oder keine Antwort“; Rest beim Prüfwert: N-1 |
| F-5 | behoben | LH-FA-18.a, drei Schritte; Zeitpunkt der Beobachtung und `POSSIBLE` zuerst. Grenze im Vertrag: N-8 |
| F-6 | behoben | LH-FA-12.a Nr. 4, `EFFECT_UNKNOWN` und `TERMINATION_FAILED` |
| F-7 | behoben | LH-FA-15.a nennt `kind`, `evidenceRef`, `residualExposure` und `obligationId`; LH-FA-12.a Nr. 5 denselben Bericht |
| F-8 | behoben | LH-FA-12.a Nr. 2 e) und f) |
| F-9 | behoben | LH-FA-15.a, Zeile `ENFORCEMENT_POINT_UNKNOWN`: zuerst `status` |
| F-10 | behoben | §6 nennt SPEC-658 und SPEC-666 IAM |
| F-11 | offen | Frage an Open IAM; blockiert nicht |

### Neue Findings

Der Pfad ist `spec/specification.md`. Verifizierbar durch einen heutigen Gate-Lauf ist keines.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | Endet die Nutzung, bevor Open PEP von `EXTENDED` weiß, ist das Ende weiter unmeldbar. Szenario: `INVALIDATE`, nach 1 s beendet Open PEP; die Neubewertung schließt kurz danach mit `EXTENDED` ab. `TERMINATION_VERIFIED` nennt die alte Entscheidung und ergibt `DECISION_BINDING_MISMATCH`. LH-FA-15.a verbietet die Wiederholung, und Nr. 2 e) gilt nur für die Fortsetzung. Dasselbe trifft `CLOSED` nach einem ordentlichen Ende. Ab `validUntil` folgt die Sperre des Paars wie in F-2. Dieser Fall ist naheliegend, wenn ein neuer Modellstand viele Zugriffe zugleich invalidiert. | LH-FA-07, LH-FA-12, LH-FA-15; SPEC-647 Nr. 4 IAM, SPEC-652 Nr. 2 IAM, SPEC-653 Nr. 4 und Nr. 5 c) IAM | „wiederholt es nicht, sondern weist die Nachweislücke aus“ | nein | Ende ohne meldbaren Nachweis |
| N-2 | MEDIUM | Für ein Ende im Zustand `EXTENDED` ist die Art des Berichts nicht festgelegt. Das tritt regelmäßig ein, weil Nr. 2 f) früher beendet als die Frist des BLF. `TERMINATION_VERIFIED` ist in `EXTENDED` `ACCEPTED`, löst aber keinen Übergang aus; nur `CLOSED` tut das. Szenario: Open PEP meldet `TERMINATION_VERIFIED`, wertet die Annahme als Abschluss („bis der BLF annimmt“) und verwirft den Nachweis. Der BLF fordert ab `validUntil` die Beendigung an und sperrt das Paar. Der Absatz widerspricht auch „maßgeblich ist dieser Stand, nicht die Annahme“. | LH-FA-07, LH-FA-15; SPEC-652 Nr. 2 und Nr. 5 b) IAM | „mit wachsendem Abstand, bis der BLF annimmt“; „dauerhaft das früheste `validUntil`“ | nein | Annahme als Wirkung gewertet |
| N-3 | MEDIUM | Nach dem neuen `decide` läuft der Zugriff allein auf `PERMIT` weiter, ohne den Stand erneut zu lesen. Szenario: Zwischen `status` und `decide` wird erneut invalidiert, die Mitteilung fehlt noch. Aus `INVALIDATED` führt nur die Neubewertung nach `EXTENDED`; das `PERMIT` bindet den Zugriff dann nicht, Open PEP leitet dennoch weiter. Außerdem trägt `Decision` keine `sequence`; der nächste Bericht beruht auf einem alten Wert und wird als veraltet abgewiesen. | LH-FA-07, LH-FA-12; SPEC-652 Nr. 2 IAM, SPEC-647 Nr. 1 IAM | „Mit `PERMIT` läuft der Zugriff unter dieser weiter“ | nein | Fortsetzung ohne bestätigten Stand |
| N-4 | MEDIUM | Die Wartezeit nach `INVALIDATE` ist gleich dem Grenzwert für das Auslösen der Beendigung. Wer die Frist ausschöpft und dann beendet, löst immer nach dem Grenzwert aus. Ob schon das Anhalten als Auslösen zählt, sagt der Text nicht; eine Messung nach LH-QA-03 fiele je nach Lesart durch. | LH-QA-03 | „Erhält es nicht innerhalb der Frist“ | nein | Grenzwert ohne Abstand ausgeschöpft |
| N-5 | MEDIUM | Nach `EXTENDED` gelten die Auflagen der neuen Entscheidung „daneben“ mit denen einer früheren `RESTRICT`. Szenario: Beide nennen denselben Auflagentyp mit verschiedenen Werten. Welcher strenger ist, steht in `combine` des Modells, das Open PEP nicht kennt; es müsste die Kombination selbst treffen. Ein Ausgang für den Konflikt fehlt. | LH-FA-06, LH-FA-08; SPEC-650 Nr. 1 und Nr. 2 IAM | „daneben die einer früheren Mitteilung `RESTRICT`“ | nein | BLF-Logik nachgebaut |
| N-6 | LOW | `EXTENDED` wird nicht mitgeteilt; Nr. 2 a) sagt nicht, dass Open PEP dafür `status` liest. Liest es und sieht `TERMINATION_REQUESTED`, bevor `RESTRICT` zugestellt ist, beendet es nach `SPEC-009`. Bei `INVALIDATED` aus einem Stand verlangt Nr. 2 d) das Ende, `SPEC-008` über Nr. 2 a) das Warten. Alle Lesarten sind sicher, das Ergebnis hängt aber vom Zeitpunkt ab. | LH-FA-12; SPEC-646 Nr. 4 IAM | „oder den Stand `EXTENDED`, beendet es ihn“; „Nur in `OPENED`, `CONTINUING` und `EXTENDED`“ | nein | Fehlerverhalten nicht eindeutig |
| N-7 | LOW | Das neue `decide` nennt nur `requestId` und `accessId`. Dass Subjekt, Ressource, Aktion und entscheidungsrelevanter Kontext die des laufenden Zugriffs sind, steht nicht da, ebenso wenig, dass kein weiteres `open` folgt, obwohl LH-FA-07.a es nach `decide` vorsieht. | LH-FA-07; SPEC-652 Nr. 5 a) (3) IAM | „mit neuer `requestId` und derselben `accessId`“ | nein | Technische Festlegung fehlt |
| N-8 | INFO | War das erste Ende mit `CLOSED` gemeldet und liegt die neue Beobachtung in der Toleranz, ändern weder `INVENTORY` noch `TERMINATION_VERIFIED` mit `POSSIBLE` etwas: Die verbleibende Exposition führt der Vertrag nur in `TERMINATED_VERIFIED`. Lokal weist Open PEP den Fall aus. | SPEC-652 Nr. 3 c), Nr. 4 und Nr. 6 d) IAM | „immer zuerst mit `POSSIBLE`“ | nein | Grenze des Vertrags |

### Entscheidungen des Autors

| Entscheidung | Urteil |
|---|---|
| `INVALIDATE` hält sofort an, Ende nach der Frist | sicher und mit `PEP-CT-02` vereinbar; Frist siehe N-4, Folge nach spätem `EXTENDED` siehe N-1 |
| nach `RESTRICT` führt jeder Stand außer `EXTENDED` zum Ende | vertretbar; `PEP-CT-02` lässt das Ende ausdrücklich zu, und `TERMINATION_VERIFIED` verifiziert auch die Maßnahme `RESTRICT` und hebt ihre Sperre des Paars auf. Folge: Eine vom Modell gewollte Einschränkung nach `DENY` oder `onFailure` wirkt bei Open PEP immer als Beendigung |
| Prüfwert über ein neues `decide` | nach dem Wortlaut des Vertrags möglich; Lücken: N-1, N-3, N-7 |
| frühestes `validUntil` bleibt | richtig, keine Verlängerung; Meldung des früheren Endes: N-2 |
| F-11 als Frage an Open IAM | angemessen |

**Schleifen:** Wiederholte Invalidierung mit jeweils neuem `decide` ist durch Nr. 2 f) begrenzt. Die Wiederholung von
Berichten hat keine Höchstzahl, aber wachsenden Abstand; sie gibt nichts frei. Ein Weg, auf dem die Gültigkeit länger
wird, wurde nicht gefunden.

### Offene Fragen an Open IAM

1. Bindet ein `PERMIT` auf ein `decide` mit derselben `accessId` in `EXTENDED` den Zugriff an die neue Entscheidung, und
   gelten danach deren `decisionId` und `bindingDigest` für Berichte? Was geschieht, wenn der Zugriff inzwischen
   `INVALIDATED` ist?
2. Wie meldet ein Enforcement Point das Ende eines Zugriffs in `EXTENDED`, dessen Prüfwert er nicht hat, wenn `decide`
   nicht `PERMIT` liefert? Der Vertrag bietet dafür ohne Zusatzrecht keinen Weg; die Sperre des Paars bliebe bestehen.
3. Darf `INVENTORY` ohne Anfrage gesendet werden (F-11), und wie wird ein nach `CLOSED` in der Toleranz wieder
   aufgetauchter Zugriff sichtbar (N-8)?

Keine Frage an Open IAM sind das Ende nach `RESTRICT` mit `DENY` und der Bericht `CLOSED` in `EXTENDED`; beides regelt
der Vertrag.

### Summary und Verdikt der Nachprüfung

| Kategorie | neu |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen:** Ende ohne meldbaren Nachweis · Annahme als Wirkung gewertet · Fortsetzung ohne bestätigten Stand ·
Grenzwert ohne Abstand ausgeschöpft · BLF-Logik nachgebaut · Fehlerverhalten nicht eindeutig · Technische Festlegung
fehlt · Grenze des Vertrags

**Merge-blockierend:** ja, wegen N-1 bis N-5. Von F-1 bis F-10 sind acht behoben und zwei teilweise (F-2, F-3). N-1 bis
N-5 lassen sich im Text dieses Repos klären; der Rest von F-2, in dem `decide` nicht `PERMIT` liefert, hängt an Frage 2
und muss bis dahin als bekannte Grenze stehen.

Nicht geprüft sind dieselben Bereiche wie im ersten Lauf; `make gates` lief nicht.

---

## Zweite Nachprüfung

**Gegenstand:** `spec/specification.md`, nicht committet, SHA-256 `49be2fb57859…561b2ea`, auf Basis von `930c3f9`.
Lastenheft, Architektur, Skill und Vertragsfassung sind unverändert.

### Stand je Finding

| ID | Stand | Beleg |
|---|---|---|
| F-2 | behoben bis auf die bekannte Grenze | LH-FA-15.a beschafft den Prüfwert auch nach einem schon eingetretenen Ende; ohne ihn steht die Nachweislücke da |
| F-3 | behoben | LH-FA-12.a Nr. 2 a) |
| F-11 | offen | Frage 3 an Open IAM; blockiert nicht |
| N-1 | behoben | LH-FA-15.a: Prüfwert „auch für den Bericht über ein schon eingetretenes Ende“; nach `DECISION_BINDING_MISMATCH` erneut, wenn der Stand eine andere Entscheidung nennt |
| N-2 | behoben | Tabelle „Bericht über das Ende“: `CLOSED` in `EXTENDED`; gemeldet erst mit dem gelieferten Stand |
| N-3 | behoben | LH-FA-12.a Nr. 2 e): weiter erst, wenn der erneut gelesene Stand `EXTENDED` mit der `decisionId` des `PERMIT` zeigt |
| N-4 | behoben | Nr. 2 a): Beendigung ist innerhalb der Frist ausgelöst, das Anhalten zählt nicht, weitere Invalidierungen verlängern nicht |
| N-5 | behoben | Nr. 2 e): „Dann gelten allein ihre Auflagen“; Open PEP kombiniert nichts |
| N-6 | behoben | Nr. 2 a) liest `status`; Nr. 2 d) ordnet `INVALIDATED` dem Warten zu |
| N-7 | behoben | Nr. 2 e): „sonst gleichen Angaben“, kein weiteres `open` |
| N-8 | bleibt INFO | Grenze des Vertrags, Frage 3 |

F-1 und F-4 bis F-10 bleiben behoben.

### Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| Z-1 | MEDIUM | Ein später eintreffender Nachweis löst keinen Bericht aus; erneut berichtet wird nur nach einer Änderung des Stands und nach einer Ausnahme. Szenario: Ein Replikat fällt aus, Open PEP meldet ohne Nachweis `EFFECT_UNKNOWN`, der Stand ist `EFFECT_UNKNOWN`. Minuten später bestätigt die Plattform das Ende der Instanz. Der Stand ändert sich nicht mehr von selbst, also folgt nach dem Text kein `TERMINATION_VERIFIED`, obwohl der Vertrag ihn annimmt; das Paar aus Subjekt und Ressource bleibt gesperrt. | LH-FA-12, LH-FA-15; SPEC-652 Nr. 2 IAM, SPEC-653 Nr. 5 c) und e) IAM | `spec/specification.md` · „nach jeder Änderung des Stands nach dieser Tabelle erneut“ | nein | Ende ohne meldbaren Nachweis |
| Z-2 | LOW | Für einen nie eröffneten Zugriff ist das Ziel der Tabelle unerreichbar. Szenario: `open` erreicht den BLF nicht, bis zur nächsten Antwort ist `validUntil` vorbei, `status` zeigt `EXPIRED`. `TERMINATION_VERIFIED` wird angenommen, ändert ohne eröffneten Zugriff aber nichts, denn `EXPIRED` ist dort schon Endzustand. Open PEP weist den nie genutzten Zugriff dauerhaft als offene Exposition aus; am Stand ist nicht erkennbar, ob `open` gelang. | LH-FA-15; SPEC-652 Nr. 2 IAM | `spec/specification.md` · „erst, wenn der gelieferte Stand `CLOSED` oder `TERMINATED_VERIFIED` ist“ | nein | Endzustand nicht berücksichtigt |
| Z-3 | INFO | Wer nach `INVALIDATE` den Stand liest, kann `TERMINATION_REQUESTED` sehen, bevor die Mitteilung `RESTRICT` eintrifft, und beendet dann nach Nr. 2 d). Das ist sicher und nach `PEP-CT-02` zulässig; die Fortsetzung mit Einschränkung hängt damit aber vom Zeitpunkt ab. | LH-FA-12 | `spec/specification.md` · „in jedem anderen Zustand beendet Open PEP ihn“ | nein | Fehlerverhalten nicht eindeutig |
| Z-4 | INFO | `CLOSED` trägt keine verbleibende Exposition. Beendet Open PEP in `EXTENDED` vorzeitig, während beim Ziel ein Vorgang läuft, erfährt der BLF davon nichts; der Nachweis bleibt lokal. | SPEC-652 Nr. 6 b) IAM | `spec/specification.md` · Tabelle „Bericht über das Ende“ | nein | Grenze des Vertrags |

### Antworten auf die Prüffragen

**Verlorene Zusagen der alten Tabelle:** keine. Jede Zeile wurde einzeln verglichen.

| Alte Zeile | Heute |
|---|---|
| `ENFORCEMENT_REPORT_STALE` | Absatz „Abgewiesener Bericht `CLOSED`“ und Tabelle |
| `DECISION_EXPIRED`, `DECISION_INVALIDATED` | derselbe Absatz; Aufbewahrung und offene Exposition unter der Tabelle |
| `ENFORCEMENT_POINT_UNKNOWN` | Absatz „Ausnahme oder keine Antwort“ |
| keine Antwort | derselbe Absatz; `CLOSED` gilt als gemeldet |

**Unzulässige Weiterleitung:** nicht gefunden. Geprüft ist jeder Zustand aus SPEC-652 Nr. 2 IAM, je mit zugestellter und
fehlender Mitteilung, mit Invalidierung zwischen `status` und `decide` und mit verspätetem `INVALIDATE` nach `EXTENDED`.
Es bleibt die Laufzeit zwischen Prüfung und Wirkung, die der Vertrag als Exposition nennt.

**Unmeldbares Ende trotz vertraglichem Weg:** nur Z-1. Ohne vertraglichen Weg bleibt die bekannte Grenze. Sie reicht
etwas weiter als „`decide` liefert nicht `PERMIT`“: Wird ein Zugriff nach `EXTENDED` erneut invalidiert, bevor Open PEP
den Prüfwert hat, bindet auch ein `PERMIT` ihn nicht. Der Text deckt das mit „Ist der Prüfwert nicht zu erhalten“ ab;
Frage 2 an Open IAM sollte den Fall nennen.

### Summary und Verdikt der zweiten Nachprüfung

| Kategorie | neu |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen:** Ende ohne meldbaren Nachweis · Endzustand nicht berücksichtigt · Fehlerverhalten nicht eindeutig ·
Grenze des Vertrags

**Merge-blockierend:** ja, allein wegen Z-1. Es ist eine Textkorrektur an einer Stelle; ein weiterer voller Lauf ist
nicht nötig, es genügt, diese Stelle gegen Z-1 zu lesen. Z-2 ist im selben Zug sinnvoll, hält aber nicht auf. Die
offenen Fragen an Open IAM halten die Änderung nicht auf.

Nicht geprüft sind dieselben Bereiche wie im ersten Lauf; `make gates` lief nicht.

---

## Dritte Nachprüfung

**Gegenstand:** allein die zwei Absätze nach der Tabelle „Bericht über das Ende“ in LH-FA-15.a;
`spec/specification.md`, nicht committet, SHA-256 `51058d898f7a…d6d370`. Der übrige Text wurde nicht erneut gelesen.

| ID | Stand | Beleg |
|---|---|---|
| Z-1 | behoben | „sobald sich der Stand ändert oder ein Nachweis des Endes eintrifft“; der späte Nachweis führt aus `EFFECT_UNKNOWN` nach `TERMINATED_VERIFIED` (SPEC-652 Nr. 2 IAM) |
| Z-2 | behoben | Absatz „Hat Open PEP für den Zugriff nichts weitergeleitet“ |

**Verdeckt der neue Absatz ein offenes Ende?** Nein. Nach dem Vertrag führt ein angenommenes `TERMINATION_VERIFIED`
einen eröffneten Zugriff aus `EXPIRED` und `INVALIDATED` immer nach `TERMINATED_VERIFIED`. Bleibt der Stand, war er
nicht eröffnet, und ein verspätetes `open` weist der BLF in beiden Zuständen ab (SPEC-652 Nr. 5 a) IAM). Der Absatz
verlangt zusätzlich, dass Open PEP nichts weitergeleitet hat. Wurde doch weitergeleitet oder ist das nach einem Absturz
unbekannt, greift er nicht, und der Zugriff bleibt als offene Exposition ausgewiesen.

**Neue Findings:** keine.

**Merge-blockierend:** nein. Kein HIGH- oder MEDIUM-Finding ist offen. F-11, N-8 und die bekannte Grenze beim Prüfwert
bleiben Fragen an Open IAM; Z-3 und Z-4 sind Hinweise. `make gates` lief in diesem Review nicht.
