# Spezifikation — Open PEP

**Bezug zum Lastenheft:** Diese Spezifikation präzisiert die in
`spec/lastenheft.md` formulierten Anforderungen (`LH-*`-IDs). Bei
Konflikt gewinnt das Lastenheft — präzisieren ja, erweitern nie.

**Rolle:** Technik-Stratum — fortschreibbar ohne Change Request; eine ADR darf
sie schärfen, das Lastenheft nicht. Regeln: Baseline-Regelwerk
`modul-03-spec.md` §Ziel-Form: Spezifikation.

---

## 1. Algorithmen und Datenflüsse

Regeln dieser Sektion: Tatsächlicher Code gehört in `src/`, nicht hierher.
ID-Schema `<PREFIX>-FA-<NN>.<Buchstabe>` für Verfeinerungen einzelner
Lastenheft-IDs (Baseline-Regelwerk `grundlagen-source-precedence.md`
§ID-Schema als Klammer). Was **keine** einzelne Lastenheft-ID verfeinert,
trägt eine `SPEC-<NNN>` — siehe §2 bis §7.

Die folgenden Verfeinerungen gelten für das BLF-Profil, soweit eine Verfeinerung nichts anderes nennt. Kennungen des
Vertragsgebers sind mit „Open IAM“ gekennzeichnet;
Version und Fundstelle stehen in `SPEC-013`.

### LH-FA-02.a — Prüfung der Token-Signatur

Verfeinert [LH-FA-02](lastenheft.md#lh-fa-02--providerneutrale-authentisierung). Gilt für alle Schutzprofile.

1. Der Algorithmus aus dem Token wird gegen die Liste in `SPEC-024` geprüft, bevor ein Schlüssel gewählt wird.
2. Aussteller und Schlüsselkennung aus dem Token dienen vor der Signaturprüfung nur dazu, einen freigegebenen Aussteller
   und dessen Schlüssel auszuwählen. Ein nicht freigegebener Aussteller löst keinen Abruf aus. Ist die Liste der
   Algorithmen für den gewählten Aussteller eingeschränkt, wird der Algorithmus auch dagegen geprüft.
3. Der Schlüssel stammt aus der Schlüsselquelle dieses Ausstellers und passt zum Algorithmus. Schlüssel oder
   Schlüsseladressen aus dem Token werden nicht verwendet.
4. Die Signatur wird über den empfangenen Inhalt geprüft. Erst danach gilt der Aussteller als bestätigt, und die übrigen
   Claims werden ausgewertet.

**Fehlermodi:** Jeder nicht bestandene Schritt weist das Token ab.

### LH-FA-06.a — Schnittstellen des BLF

Verfeinert [LH-FA-06](lastenheft.md#lh-fa-06--blf-integration).

- `AccessDecisionPort`: Entscheidung anfordern (`decide`) und Vorbedingungen nachweisen (`fulfil`).
- `EnforcementPort`: Zugriff eröffnen (`open`), Stand lesen (`status`), Nachweise und Wirkungen melden (`report`).
- `EnforcementPointNotifier`: nimmt Mitteilungen (`notify`) und Bestandsanfragen (`requestInventory`) des BLF entgegen;
  Open PEP stellt die Gegenseite bereit.
- Registrierung und Freigabe laufen über `EnforcementPointPort` des BLF; Open PEP genehmigt sich keine Fähigkeiten
  selbst.

### LH-FA-06.b — Gesperrter Enforcement Point

Verfeinert [LH-FA-06](lastenheft.md#lh-fa-06--blf-integration).

Sperrt der BLF die Registrierung, eröffnet Open PEP unter ihr keinen Zugriff mehr und beendet die laufenden. Es nimmt
weiter Mitteilungen und Bestandsanfragen an, liest den Stand über `status` und berichtet `TERMINATION_CONFIRMED`,
`TERMINATION_VERIFIED`, `TERMINATION_FAILED`, `EFFECT_UNKNOWN` und `INVENTORY`. Jeden anderen Aufruf beantwortet der BLF
mit `ENFORCEMENT_POINT_UNKNOWN`; für einen damit abgewiesenen Bericht gilt LH-FA-15.a.

### LH-FA-07.a — Ablauf der Zugriffseröffnung

Verfeinert [LH-FA-07](lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen). Jeder Zugriff im Sinne des Lastenhefts
trägt genau eine `accessId`.

**Eingabe:** Anfrage mit `accessId`. **Ausgabe:** Weiterleitung oder Verweigerung. **Schritte:**

1. `decide` aufrufen. Nur `PERMIT` ist eine ausführbare Erlaubnis; bei `CONDITIONAL` folgt zuerst LH-FA-08.a.
2. `open` mit `decisionId`, `accessId` und `bindingDigest` aufrufen. `open` eröffnet den Zugriff beim BLF und dient
   nicht als vorgezogene oder wiederholte Prüfung; nach unklarem Ausgang klärt `status` den Stand.
3. Bei `ALLOWED` gelten die gelieferten Werte `sequence` und `validUntil`; vor der Weiterleitung `validUntil` erneut
   prüfen.
4. Bei `REFUSED`, einer Ausnahme, unklarem Ausgang oder Nichterreichbarkeit nicht weiterleiten.
5. Nach dem ordentlichen Ende einen Bericht der Art `CLOSED` über `report` senden, auch wenn der Zugriff nach `open`
   nicht weitergeleitet wurde. Zeigt der BLF einen anderen Stand, gilt LH-FA-15.a.

**Fehlermodi:** Eine invalidierte, abgelaufene oder noch an Vorbedingungen gebundene Entscheidung ergibt bei `open`
`REFUSED` mit dem Code nach §4, eine Invalidierung auch ohne zugestellte Mitteilung. Eine abweichende Bindung ergibt die
Ausnahme `DECISION_BINDING_MISMATCH`. Jede Ausnahme wirkt wie eine Verweigerung, auch eine unbekannte.
Ergebnisse von `simulate` haben keine `decisionId` und sind nie ausführbar.

### LH-FA-08.a — Auflagen nach Phase

Verfeinert [LH-FA-08](lastenheft.md#lh-fa-08--verpflichtende-auflagen).

| Phase | Bedeutung im Lastenheft | Nachweis | Bei Verletzung |
|---|---|---|---|
| `PRE` | Vorbedingung | `fulfil`, vor `open` | keine Eröffnung |
| `CONTINUOUS` | begleitende Auflage | `report` | vertragliche Maßnahme (`onFailure`) |
| `POST` | nachgelagerte Auflage | `report` innerhalb von `deadline` | `OBLIGATION_VIOLATED` |
| `ON_EVENT` | ereignisbezogene Auflage | `report` | vertragliche Maßnahme |

`CONTINUOUS` und `ON_EVENT` setzen die registrierte Fähigkeit `terminate` voraus. Einträge in `advice` sind Hinweise
ohne Pflichtwirkung.

### LH-FA-10.a — Einmalige Verwendung des Sicherheitskontexts

Verfeinert [LH-FA-10](lastenheft.md#lh-fa-10--weitergabe-des-sicherheitskontexts). Gilt für alle Schutzprofile.

1. Jeder weitergegebene Kontext trägt eine eindeutige Kennung, den Ausstellungszeitpunkt und ein Ende der Gültigkeit
   nach `SPEC-026`.
2. Die Prüfbibliothek merkt sich die Kennung jedes angenommenen Kontexts bis zum Ende seiner Gültigkeit zuzüglich der
   zulässigen Uhrabweichung. Prüfen und Merken sind ein unteilbarer Schritt.
3. Mehrere Instanzen eines Backends teilen sich diesen Speicher; die Anwendung stellt ihn bereit. Ohne ihn gilt ein
   Backend mit mehreren Instanzen nicht als kontextgesichert.

**Fehlermodi:** Ist der Speicher voll oder nicht erreichbar, weist die Bibliothek den Kontext ab. Ging sein Inhalt
verloren, etwa durch einen Neustart, weist sie jeden Kontext ab, der nicht später als die zulässige Uhrabweichung nach
dem Neubeginn ausgestellt wurde.

### LH-FA-12.a — Mitteilungen, Ablauf und Beendigung

Verfeinert [LH-FA-12](lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung).

1. Eine Mitteilung wird über `noticeId` als Wiederholung erkannt und über `sequence` geordnet; eine kleinere `sequence`
   als die zuletzt verarbeitete bleibt wirkungslos. Verglichen wird allein die Größe: Werte dürfen springen, und eine
   Lücke bedeutet keine fehlende Mitteilung.
2. Die Mitteilung nennt die Maßnahme; `DURABLE` übernimmt der `RevocationHandler` des BLF.
   - a) **`INVALIDATE`:** Open PEP leitet für den Zugriff sofort nichts mehr weiter und liest den Stand über `status`,
     denn eine neue Erlaubnis teilt der BLF nicht mit. Eine Mitteilung `RESTRICT` oder der Stand `EXTENDED` erlaubt die
     Fortsetzung nach c) oder e). Bleibt beides aus, beendet Open PEP den Zugriff so früh, dass die Beendigung innerhalb
     der Frist aus LH-QA-03 ausgelöst ist. Das Anhalten allein erfüllt diese Frist nicht, und eine weitere Invalidierung
     während des Wartens verlängert sie nicht.
   - b) **`TERMINATE`** beendet den Zugriff.
   - c) **`RESTRICT`:** Der Zugriff läuft nur mit den Auflagen der Mitteilung weiter, nie unverändert. Die wirksame
     Einschränkung meldet `RESTRICTION_VERIFIED`; der Bericht verweist immer auf den Nachweis. Open PEP beendet den
     Zugriff, wenn es die Auflagen nicht durchsetzen oder ihre Wirkung nicht nachweisen kann, wenn der Stand in der
     Antwort auf den Bericht nicht `EXTENDED` ist, auch bei angenommenem Bericht, oder wenn `EXTENDED` bis zur
     vertraglichen Frist der Verifikation nicht erreicht ist.
   - d) **Neuerer Stand:** Zeigt ein Stand des BLF eine größere `sequence` als die zuletzt verarbeitete Mitteilung, gilt
     der Stand, auch wenn die Mitteilung dazu fehlt. In `OPENED` und `CONTINUING` läuft der Zugriff weiter, in
     `EXTENDED` nach e), in `INVALIDATED` gilt a); in jedem anderen Zustand beendet Open PEP ihn.
   - e) **`EXTENDED`:** Es gilt die Entscheidung, die der Stand nennt. Hat Open PEP deren `bindingDigest` nicht, fordert
     es mit neuer `requestId` und sonst gleichen Angaben, auch gleicher `accessId`, eine Entscheidung an und liest
     danach den Stand erneut; ein weiteres `open` folgt nicht. Der Zugriff läuft erst weiter, wenn die Entscheidung
     `PERMIT` ist und der Stand `EXTENDED` mit ihrer `decisionId` zeigt. Dann gelten allein ihre Auflagen. Gelingt das
     nicht oder kann Open PEP die Auflagen nicht durchsetzen, beendet es den Zugriff.
   - f) Nach einer Invalidierung gilt für den Zugriff dauerhaft das früheste `validUntil`, das Open PEP für ihn erhalten
     hat, auch unter einer neuen Entscheidung.
3. Mit Erreichen von `validUntil` endet die vom PEP kontrollierte Nutzung auch ohne Mitteilung.
4. `TERMINATION_CONFIRMED` meldet die Bestätigung. `TERMINATION_VERIFIED` meldet, dass die Nutzung über Open PEP
   nachweislich beendet ist, auch über Replikate und Zwischenstationen; der Bericht verweist immer auf den Nachweis.
   Steht fest, dass der Nachweis fehlt, meldet Open PEP `EFFECT_UNKNOWN`; läuft der Zugriff nach einem
   Beendigungsversuch nachweislich weiter, meldet es `TERMINATION_FAILED`. Bleibt die Verifikation bis zur vertraglichen
   Frist aus, gilt `EFFECT_UNKNOWN`; nach `TERMINATED_VERIFIED` führt allein die Verifikation.
5. Jeder Bericht `TERMINATION_VERIFIED` sagt in `residualExposure`, ob beim Ziel noch ein ausgelöster Vorgang laufen
   kann. `NONE` meldet Open PEP nur, wenn das Ende aller Vorgänge belegt ist, sonst `POSSIBLE`, auch wenn es das nicht
   weiß. Liegt der Beleg später vor, folgt ein weiterer Bericht mit `NONE`. Dessen `observedAt` liegt um mehr als die
   Uhrabweichung des BLF (`SPEC-031`) nach jeder Meldung `POSSIBLE`; dafür stellt Open PEP das Ende nach dieser Zeit
   erneut fest.

### LH-FA-15.a — Durchsetzungsberichte

Verfeinert [LH-FA-15](lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis).

Jeder Bericht über `EnforcementPort.report` trägt `kind`, `accessId`, `decisionId`, `bindingDigest`, `basedOnSequence`
und `observedAt`. `evidenceRef` ist bei `TERMINATION_VERIFIED` und `RESTRICTION_VERIFIED` Pflicht, `residualExposure`
bei `TERMINATION_VERIFIED`, sonst ist es unzulässig; ein Bericht zu einer Auflage nennt ihre `obligationId`. Die
Antwort ist `ACCEPTED` oder `REFUSED`, je mit dem aktuellen Stand des Zugriffs; maßgeblich ist dieser Stand, nicht die
Annahme. Bei `ENFORCEMENT_REPORT_STALE` braucht ein neuer Bericht eine neue Beobachtung; das Ersetzen von
`basedOnSequence` im alten Bericht genügt nicht.

**Bericht über das Ende:** Seine Art folgt aus dem Stand des BLF, gleich warum die Nutzung endete.

| Stand | Bericht |
|---|---|
| `ISSUED`, `OPENED`, `CONTINUING`, `EXTENDED` | `CLOSED`, wenn das Ende nachgewiesen ist, sonst `EFFECT_UNKNOWN` |
| `INVALIDATED`, `TERMINATION_REQUESTED`, `EFFECT_UNKNOWN`, `EXPIRED` | `TERMINATION_VERIFIED` mit Nachweis, ohne Nachweis `EFFECT_UNKNOWN` |

Gemeldet ist das Ende erst, wenn der gelieferte Stand `CLOSED` oder `TERMINATED_VERIFIED` ist; eine Annahme allein
genügt nicht. Bis dahin bewahrt Open PEP den Nachweis auf, weist den Zugriff als offene Exposition aus und berichtet
nach dieser Tabelle erneut, sobald sich der Stand ändert oder ein Nachweis des Endes eintrifft.

Hat Open PEP für den Zugriff nichts weitergeleitet und bleibt der Stand nach einem angenommenen `TERMINATION_VERIFIED`
bei `EXPIRED` oder `INVALIDATED`, hat der BLF ihn nie als eröffnet geführt. Dann ist nichts weiter zu melden, und es
besteht keine Exposition.

Nennt der Stand `EXTENDED` eine Entscheidung ohne bekannten `bindingDigest`, beschafft Open PEP ihn auch für den Bericht
über ein schon eingetretenes Ende nach LH-FA-12.a Nr. 2 e). Diese Entscheidung dient allein dem Bericht und erlaubt
keine Weiterleitung. Ist der Prüfwert nicht zu erhalten, bleibt das Ende als Nachweislücke ausgewiesen.

**Ausnahme oder keine Antwort:** Der Bericht gilt als nicht angenommen. Open PEP liest den Stand über `status` und
berichtet nach diesem Stand erneut, mit wachsendem Abstand.

- `DECISION_BINDING_MISMATCH`: erneut nur, wenn der Stand eine andere Entscheidung nennt als der Bericht; sonst ist es
  eine Nachweislücke.
- `ENFORCEMENT_POINT_UNKNOWN`: nur noch Berichte nach LH-FA-06.b; ist auch `status` damit abgewiesen, ist es eine
  Nachweislücke.

**Abgewiesener Bericht `CLOSED`:** Die Abweisung öffnet die Nutzung nicht wieder und gilt nie als gemeldetes Ende. Bei
`ENFORCEMENT_REPORT_STALE` stellt Open PEP das Ende erneut fest; bei `DECISION_EXPIRED` und `DECISION_INVALIDATED`
berichtet es mit dem vorhandenen Nachweis sofort nach der Tabelle.

### LH-FA-18.a — Bestandsabgleich und Epoche

Verfeinert [LH-FA-18](lastenheft.md#lh-fa-18--betriebsbereitschaft-und-wiederanlauf).

Auf `requestInventory` meldet der PEP jeden laufenden Zugriff mit einem Bericht der Art `INVENTORY`. Zugriffe, die dem
BLF unbekannt sind oder aus einer älteren `epoch` stammen, werden nach dessen Anweisung eingeschränkt oder beendet.

Läuft ein Zugriff, dessen Ende schon gemeldet war, gilt:

1. Open PEP beendet ihn sofort, weist den falschen Nachweis aus und meldet ihn mit `INVENTORY` und dem Zeitpunkt, zu dem
   es ihn laufen sah.
2. Liegt dieser nicht um mehr als `SPEC-031` nach dem gemeldeten Ende, ändert der Bericht beim BLF nichts; läuft der
   Zugriff danach noch, meldet Open PEP ihn mit neuer Beobachtung erneut.
3. Ist das erneute Ende nachgewiesen, meldet es `TERMINATION_VERIFIED`, immer zuerst mit `POSSIBLE`. `NONE` folgt erst
   nach LH-FA-12.a Nr. 5.

Solange `EXTERNAL_RELEASE_LOCKED` gilt, entstehen keine neuen Freigaben; Mitteilungen, Maßnahmen und Berichte werden
weiter verarbeitet.

### LH-FA-19.a — Zuordnung der Vertragsfälle

Verfeinert [LH-FA-19](lastenheft.md#lh-fa-19--protokoll--und-adapterkonformität).

| Vertragsfall im Lastenheft | Open IAM | Erwartetes Ergebnis |
|---|---|---|
| Eröffnung | `PEP-CT-01` | ohne erfolgreiches `open` kein Zugriff |
| Reihenfolge der Mitteilungen | `PEP-CT-02` | Zugriff beendet; ältere `sequence` ohne Wirkung, auch nach einem Sprung auf 2^32; nach `RESTRICT` `EXTENDED` mit Nachweis oder Zugriff beendet, nie unverändert fortgesetzt |
| Veralteter Bericht | `PEP-CT-03` | `REFUSED` mit `ENFORCEMENT_REPORT_STALE`, Zustand unverändert |
| Bindung | `PEP-CT-04` | Ausnahme `DECISION_BINDING_MISMATCH`, keine Weiterleitung |
| Wirkungsnachweis | `PEP-CT-05` | nach Frist `EFFECT_UNKNOWN`; mit Verifikation `TERMINATED_VERIFIED`, mit `NONE` ohne und mit `POSSIBLE` bei weiterlaufendem Vorgang beim Ziel |
| Fähigkeiten | `PEP-CT-06` | `OBLIGATION_UNSUPPORTED`, keine Freigabe |
| Nicht zugestellte Invalidierung | `PEP-CT-07` | `REFUSED` mit `DECISION_INVALIDATED` |
| Vertrauensankersperre | `PEP-CT-08` | keine Sperre in der Datenhaltung ohne `PROTECTIVE_OPERATION`; nach Wiederanlauf Sperre übernommen mit `PROTECTIVE_OPERATION` und `TRUST_ARCHIVE_RECOVERED`; gleiche `operationId` ohne zweite Sperre |

`PEP-CT-08` umfasst Fehler nach `append` und vor dem Commit, Auditfehler sowie den Wiederanlauf mit und ohne
`RestoreNotice`.

Schnittstellenregressionen sind `DEC-CT-03` (Bindung), `DEC-CT-05` (Simulation), `DEC-CT-08` (Auflagen), `DEC-CT-09`
(Ablauf), `DEC-CT-12` (Nebenläufigkeit) und `DEC-CT-14` (Registrierung). Für die übrigen
`DEC-CT-*` und für `SIG-CT-01` bis `SIG-CT-08` gilt die Abgrenzung in LH-FA-19.

---

## 2. Datenstrukturen und Schemas

Regeln dieser Sektion: Jede Struktur trägt eine `SPEC-<NNN>` — eine Adresse,
keine Anforderung (Baseline-Regelwerk `grundlagen-source-precedence.md`
§ID-Schema als Klammer). Gezählt wird fortlaufend je Datei, nicht je Sektion
(Baseline-Regelwerk `grundlagen-source-precedence.md` §Vergabe).

### SPEC-001 — Bindung eines Durchsetzungsaufrufs

| Feld | Herkunft | Verwendung |
|---|---|---|
| `decisionId` | Entscheidung des BLF | `open`, `report` |
| `accessId` | vom PEP vergeben, je registriertem PEP eindeutig | `decide`, `open`, `status`, `report` |
| `bindingDigest` | Entscheidung des BLF; der PEP reicht ihn unverändert weiter | `open`, `report` |
| `sequence` | `open`, `status`, Antwort auf `report` oder Mitteilung des BLF; ganze Zahl mit 64 Bit, auch beim Speichern | `basedOnSequence` in `report`, Ordnung der Mitteilungen |

### SPEC-023 — Vertrag der externen Entscheidungsinstanz

Der Vertrag gilt im Profil mit externer Entscheidung und ist unabhängig vom Protokoll; der Adapter bildet ihn auf das
Protokoll der Instanz ab.

| Richtung | Feld | Bedeutung |
|---|---|---|
| Anfrage | `requestId` | eindeutig je Zugriff; die Antwort muss sie tragen |
| Anfrage | `tenant`, `subject`, `resource`, `action`, `context` | alle entscheidungsrelevanten Angaben des Zugriffs |
| Antwort | `requestId` | gleich der Anfrage, sonst Verweigerung |
| Antwort | `decision` | nur `PERMIT` erlaubt; jeder andere oder unbekannte Wert verweigert |
| Antwort | `validUntil` | Ende der Gültigkeit; fehlt es oder liegt es später, gilt die Höchstdauer aus LH-QA-03 |
| Antwort | `obligations` | Auflagen; eine unbekannte Pflichtauflage verweigert |
| Entzugssignal, optional | `requestId` | beendet den Zugriff mit dieser Kennung |

Für Entzugssignale gilt:

1. Ein Entzug ist endgültig. Ein wiederholtes Signal hat keine weitere Wirkung, und keine spätere Antwort hebt ihn auf.
2. Jedes Signal erreicht alle Replikate, die den Zugriff führen können; dafür sorgt die Komposition. Die Frist aus
   LH-QA-03 beginnt mit dem Eingang beim ersten Replikat.
3. Ein Replikat merkt sich jedes Signal, auch zu einer unbekannten `requestId`, für die Höchstdauer der Gültigkeit einer
   externen Entscheidung aus LH-QA-03. Trifft die Antwort erst nach dem Signal ein, wird der Zugriff verweigert.
4. Open PEP bestätigt ein Signal erst, wenn alle erreichbaren Replikate es übernommen haben. Ohne Bestätigung wiederholt
   die Entscheidungsinstanz es. Nicht erreichte Replikate weist Open PEP als offene Exposition aus, bis sie das Signal
   übernommen haben oder ihre Zugriffe nachweislich beendet sind.
5. Jedes Replikat prüft fortlaufend, ob es Signale empfangen kann; die Bestätigung sagt auch, dass es alle bis dahin
   eingegangenen Signale übernommen hat. Ohne diese Bestätigung gibt es in diesem Profil nichts neu frei und löst die
   Beendigung seiner laufenden Zugriffe aus, spätestens wenn die letzte Bestätigung so lange zurückliegt wie die Frist
   für Entzugssignale aus LH-QA-03. Neu frei gibt es erst wieder, wenn es die versäumten Signale übernommen hat.
6. Ist der Speicher für Signale voll, gibt das Replikat in diesem Profil nichts neu frei.
7. Ohne nachgewiesene Verteilung nach Nr. 2 gelten Entzugssignale als nicht angebunden. Bleibt ein Signal aus, endet der
   Zugriff mit dem Ende der Gültigkeit.

## 3. Defaults und Konstanten

Regeln dieser Sektion: Die ADR, die einen Wert festlegt, deklariert das
aufwärts in ihrem `Schärft:`-Feld — kein ADR-Rückzeiger hier
(Baseline-Regelwerk `grundlagen-referenz-richtung.md` §Referenz-Richtung (SDP)).
Die `SPEC-<NNN>` ist das, was ihr `Schärft:`-Feld **benennt**; ohne sie kann
eine ADR nur den ganzen Abschnitt nennen. Der Link zeigt weiter auf die
Sektion — Kennungen in Tabellenzellen haben keinen eigenen Anker, und kein
Sensor bemerkt, wenn eine umbenannt wird.

Die Grenzen konkretisieren [LH-QA-08](lastenheft.md#lh-qa-08--begrenzter-ressourcenverbrauch), gelten je Instanz und
sind konfigurierbar.

| ID | Grenze | Default | Bei Erreichen |
|---|---|---|---|
| `SPEC-015` | Größe aller Header einer Nachricht | 32 KiB | Nachricht abweisen |
| `SPEC-016` | Größe des Body einer Anfrage oder nicht gestreamten Antwort | 10 MiB | Nachricht abweisen; nach Beginn der Übertragung abbrechen und mögliche Teilwirkung ausweisen |
| `SPEC-017` | Parallele Zugriffe | 1000 | in die Warteschlange stellen |
| `SPEC-018` | Wartende Zugriffe | 100 | weitere Zugriffe abweisen |
| `SPEC-019` | Zeit bis zum vollständigen Empfang der Header | 10 s | Verbindung schließen |
| `SPEC-020` | Leerlauf einer Verbindung | 60 s | Verbindung schließen |
| `SPEC-021` | Zeit bis zum Beginn der Antwort des Ziels | 30 s | abbrechen; Ausgang der Zieloperation als unklar ausweisen |
| `SPEC-022` | Einträge im Nachweispuffer | 10.000 | keine neuen nachweispflichtigen Zugriffe |
| `SPEC-025` | Zwischengespeicherter Teil des Body je Zugriff und Richtung | 64 KiB | nicht weiterlesen, bis der Empfänger abnimmt |

Der Body wird durchgereicht und nicht vollständig zwischengespeichert. Hängt eine Entscheidung vom Inhalt des Body ab,
muss er in `SPEC-025` passen; sonst wird der Zugriff verweigert.

| ID | Festlegung | Wert |
|---|---|---|
| `SPEC-024` | Zulässige Signaturalgorithmen für Tokens | `RS256`, `PS256`, `ES256`, `EdDSA` mit Ed25519; je Aussteller weiter einschränkbar; `none` und symmetrische Verfahren sind nie zulässig |
| `SPEC-031` | Uhrabweichung des BLF beim Vergleich von Berichten | Wert des BLF, dort Default 5 s und Höchstwert 60 s; ist der eingestellte Wert nicht bekannt, 60 s |
| `SPEC-026` | Gültigkeit eines weitergegebenen Sicherheitskontexts | 30 s ab Ausstellung, konfigurierbar; nie länger als die Freigabe des Zugriffs |

## 4. Fehler-Codes und Logging-Felder

Regeln dieser Sektion: Der Fehler-Code ist ein Laufzeit-Symbol, die
`SPEC-<NNN>` benennt die *Festlegung* darüber — beide stehen nebeneinander,
sonst hätte eine ADR, die die Fehlerbehandlung schärft, kein Ziel
(Baseline-Regelwerk `grundlagen-source-precedence.md` §ID-Schema als Klammer).

Die Codes vergibt der BLF; festgelegt ist hier die Reaktion von Open PEP.

| ID | Code | Bedingung | Aktion |
|---|---|---|---|
| `SPEC-002` | `DECISION_BINDING_MISMATCH` | Bindung weicht vom Zugriff ab (Ausnahme) | nicht weiterleiten |
| `SPEC-003` | `DECISION_INVALIDATED` | Zugriff ist invalidiert | nicht eröffnen |
| `SPEC-004` | `OBLIGATION_UNSUPPORTED` | Fähigkeit für eine Pflichtauflage fehlt | nicht freigeben |
| `SPEC-005` | `OBLIGATION_VIOLATED` | Nachweis einer Auflage bleibt aus oder scheitert | als Verletzung ausweisen, nie als Erfolg |
| `SPEC-006` | `ENFORCEMENT_REPORT_STALE` | `basedOnSequence` ist veraltet | Stand abgleichen nach LH-FA-15.a |
| `SPEC-007` | `EXTERNAL_RELEASE_LOCKED` | Restore-Sperre besteht | keine neue Freigabe; nach LH-FA-18.a |
| `SPEC-027` | `DECISION_EXPIRED` | `validUntil` ist erreicht | nicht eröffnen; nach einem Bericht gilt LH-FA-15.a |
| `SPEC-028` | `DECISION_PRECONDITION_PENDING` | eine Vorbedingung ist offen | nicht eröffnen; nach LH-FA-08.a |
| `SPEC-029` | `ACCESS_ALREADY_OPENED` | der Zugriff wurde schon eröffnet | nicht weiterleiten; Stand über `status` lesen |

| ID | Zugriffszustand des BLF | Reaktion von Open PEP |
|---|---|---|
| `SPEC-008` | `INVALIDATED` | keine Eröffnung oder Fortsetzung auf Grundlage der alten Entscheidung; nach LH-FA-12.a Nr. 2 a) |
| `SPEC-009` | `TERMINATION_REQUESTED` | Maßnahme der Mitteilung mit dieser `sequence` ausführen und melden; ohne sie beenden |
| `SPEC-030` | `EXTENDED` | nach LH-FA-12.a Nr. 2 e) und f) |
| `SPEC-010` | `EFFECT_UNKNOWN` | noch laufende Nutzung beenden; als offene Exposition ausweisen |
| `SPEC-011` | `TERMINATED_VERIFIED` | verifizierte Beendigung der Nutzung ausweisen, verbleibende Exposition getrennt |
| `SPEC-012` | `EXPIRED` | kontrollierte Nutzung beenden |

## 5. Metriken und Tracing-Felder

Regeln dieser Sektion: verbindliche OTel-Felder pro Span
(Baseline-Regelwerk `modul-15-observability.md`).

## 6. Externe Verträge

| ID | System | Version | Vertrag-Datei |
|---|---|---|---|
| `SPEC-013` | BLF (Open IAM) | Commit `6c10d2f2c` | [Open IAM – Spezifikation](https://github.com/ida-open/open-iam/blob/6c10d2f2cedf60c64e2965659fc3aa5db5ae25f5/spec/specification.md) |

Maßgeblich sind dort Open IAM SPEC-646 bis SPEC-656 (Schnittstellen, Entscheidung, Auflagen, Gültigkeit, Invalidierung,
Wiederanlauf), SPEC-658 (Codes), SPEC-659 (Vertragsfälle), SPEC-664 (Uhrabweichung) und SPEC-666 (vertragliche Frist
der Verifikation). Die zugehörigen Anforderungen sind LH-FA-58 bis LH-FA-61 im Lastenheft von Open IAM, nicht in diesem
Repo.

## 7. Festlegungen der Harness-Werkzeuge

Regeln dieser Sektion: was ein Gate, ein Prüfer, ein Hook prüft und wie er an
seinen Randformen entscheidet. Setzt das Werkzeug genau eine Anforderung durch,
steht die Festlegung als deren Verfeinerung in §1, nicht hier. Eine Randform, die nach `Accepted` der Gate-ADR
auftaucht, wird dort fortgeschrieben, wo die Festlegung des Werkzeugs steht; womit das Werkzeug selbst gedeckt ist,
steht nicht hier, sondern bei ihm (Baseline-Regelwerk
`grundlagen-referenz-richtung.md` §Spec-Straten).

| ID | Werkzeug | Festlegung |
|---|---|---|
| `SPEC-014` | `make environment-check` | Vier Prüfformen: Anwesenheit, Mindestversion, Fähigkeit (feste Probe je Werkzeug), exakt. Versionen werden segmentweise und numerisch verglichen, exakt heißt die ganze Versionsnummer. Rot ist jeder Pflicht-Eintrag, der fehlt, abweicht oder keine lesbare Version nennt; Warnung ist allein ein Eintrag mit Pflichtgrad `optional`. Ein unlesbares, leeres oder ungültig geformtes Inventar ergibt kein Grün. |

## 8. Historie

Regeln dieser Sektion: **kein ADR- und kein Slice-Verweis.** Die Decken-Regel
gilt für alle drei Spec-Straten, auch hier — welche ADR eine Festlegung
schärft, deklariert die ADR aufwärts in ihrem `Schärft:`-Feld
(Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Spezifikation).

| Datum | Änderung |
|---|---|
| 2026-12-31 | Initiale Fassung mit den Festlegungen zum BLF-Profil, zu den Grenzen je Instanz und zum Umgebungs-Check |
| 2027-01-01 | Festlegungen zur Token-Signatur, zur einmaligen Verwendung des Sicherheitskontexts, zur externen Entscheidungsinstanz mit Entzugssignalen und zum zwischengespeicherten Body; Meldung des ordentlichen Endes an den BLF |
| 2027-01-01 | Algorithmen je Aussteller geprüft; getrennte Replikate beenden laufende Zugriffe mit externer Entscheidung |
| 2027-01-01 | Verifizierte Beendigung auf die Nutzung bezogen, verbleibende Exposition getrennt gemeldet; Reaktion auf abgewiesene Berichte; neuer Vertragsstand des BLF mit weiteren Codes |
| 2027-01-01 | Anhalten nach einer Invalidierung; Einschränkung mit Nachweis statt unveränderter Fortsetzung; gesperrter Enforcement Point; `sequence` mit 64 Bit und Sprüngen; Ausnahmen bei Berichten; Abstand der Meldung, die eine Exposition schließt; wieder auftauchender Zugriff; neuer Vertragsstand des BLF |
