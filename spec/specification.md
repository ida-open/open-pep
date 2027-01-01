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
   nicht weitergeleitet wurde. Wird der Bericht abgewiesen, gilt LH-FA-15.a.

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
   als die zuletzt verarbeitete bleibt wirkungslos.
2. `TERMINATE` beendet, `RESTRICT` schränkt ein, je nach nachgewiesener Fähigkeit. `DURABLE` übernimmt der
   `RevocationHandler` des BLF.
3. Mit Erreichen von `validUntil` endet die vom PEP kontrollierte Nutzung auch ohne Mitteilung.
4. `TERMINATION_CONFIRMED` meldet die Bestätigung. `TERMINATION_VERIFIED` meldet, dass die Nutzung über Open PEP
   nachweislich beendet ist, auch über Replikate und Zwischenstationen; der Bericht verweist immer auf den Nachweis.
   Bleibt die Verifikation bis zur vertraglichen Frist aus, gilt `EFFECT_UNKNOWN`; nach `TERMINATED_VERIFIED` führt
   allein die Verifikation.
5. Zu jeder verifizierten Beendigung meldet Open PEP getrennt, ob beim Ziel noch ein ausgelöster Vorgang laufen kann.
   Keine verbleibende Exposition meldet es nur, wenn das Ende aller Vorgänge belegt ist; ist das unbekannt, meldet es
   sie als möglich. Liegt der Beleg später vor, folgt ein weiterer Bericht, der die Exposition schließt.

### LH-FA-15.a — Durchsetzungsberichte

Verfeinert [LH-FA-15](lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis).

Jeder Bericht über `EnforcementPort.report` trägt `accessId`, `decisionId`, `bindingDigest`, `basedOnSequence` und
`observedAt`. Die Antwort ist `ACCEPTED` oder `REFUSED`, je mit dem aktuellen Stand des Zugriffs; maßgeblich ist dieser
Stand, nicht die Annahme. Bei `ENFORCEMENT_REPORT_STALE` braucht ein neuer Bericht eine neue Beobachtung; das Ersetzen
von `basedOnSequence` im alten Bericht genügt nicht.

**Abgewiesener Bericht `CLOSED`:** Die Abweisung öffnet die Nutzung nicht wieder und gilt nie als gemeldetes Ende.

| Antwort | Reaktion von Open PEP |
|---|---|
| `ENFORCEMENT_REPORT_STALE` | gelieferten Stand übernehmen, Ende der Nutzung erneut feststellen und neu berichten: `CLOSED`, solange der Stand es zulässt, sonst wie in der nächsten Zeile |
| `DECISION_EXPIRED`, `DECISION_INVALIDATED` | `CLOSED` nicht wiederholen, sondern mit dem Nachweis des Endes sofort `TERMINATION_VERIFIED` berichten; den Nachweis aufbewahren, bis der gelieferte Stand `TERMINATED_VERIFIED` ist, und nach einer Anforderung der Beendigung sonst erneut berichten; ohne Nachweis bleibt der Zugriff als offene Exposition ausgewiesen |
| Ausnahme `DECISION_BINDING_MISMATCH` oder `ENFORCEMENT_POINT_UNKNOWN` | nicht unverändert wiederholen; als Nachweislücke ausweisen |
| keine Antwort | Stand über `status` lesen; steht der Zugriff nicht in `CLOSED`, nach diesem Stand neu berichten |

### LH-FA-18.a — Bestandsabgleich und Epoche

Verfeinert [LH-FA-18](lastenheft.md#lh-fa-18--betriebsbereitschaft-und-wiederanlauf).

Auf `requestInventory` meldet der PEP jeden laufenden Zugriff mit einem Bericht der Art `INVENTORY`. Zugriffe, die dem
BLF unbekannt sind oder aus einer älteren `epoch` stammen, werden nach dessen Anweisung eingeschränkt oder beendet.
Solange `EXTERNAL_RELEASE_LOCKED` gilt, entstehen keine neuen Freigaben; Mitteilungen, Maßnahmen und Berichte werden
weiter verarbeitet.

### LH-FA-19.a — Zuordnung der Vertragsfälle

Verfeinert [LH-FA-19](lastenheft.md#lh-fa-19--protokoll--und-adapterkonformität).

| Vertragsfall im Lastenheft | Open IAM | Erwartetes Ergebnis |
|---|---|---|
| Eröffnung | `PEP-CT-01` | ohne erfolgreiches `open` kein Zugriff |
| Reihenfolge der Mitteilungen | `PEP-CT-02` | Zugriff beendet; ältere `sequence` ohne Wirkung |
| Veralteter Bericht | `PEP-CT-03` | `REFUSED` mit `ENFORCEMENT_REPORT_STALE`, Zustand unverändert |
| Bindung | `PEP-CT-04` | Ausnahme `DECISION_BINDING_MISMATCH`, keine Weiterleitung |
| Wirkungsnachweis | `PEP-CT-05` | nach Frist `EFFECT_UNKNOWN`; mit Verifikation `TERMINATED_VERIFIED` |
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
| `sequence` | `open`, `status` oder Mitteilung des BLF | `basedOnSequence` in `report`, Ordnung der Mitteilungen |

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
| `SPEC-008` | `INVALIDATED` | keine Eröffnung oder Fortsetzung auf Grundlage der alten Entscheidung |
| `SPEC-009` | `TERMINATION_REQUESTED` | Beendigung ausführen und melden |
| `SPEC-010` | `EFFECT_UNKNOWN` | als offene Exposition ausweisen |
| `SPEC-011` | `TERMINATED_VERIFIED` | verifizierte Beendigung der Nutzung ausweisen, verbleibende Exposition getrennt |
| `SPEC-012` | `EXPIRED` | kontrollierte Nutzung beenden |

## 5. Metriken und Tracing-Felder

Regeln dieser Sektion: verbindliche OTel-Felder pro Span
(Baseline-Regelwerk `modul-15-observability.md`).

## 6. Externe Verträge

| ID | System | Version | Vertrag-Datei |
|---|---|---|---|
| `SPEC-013` | BLF (Open IAM) | Commit `91ac5b9d5` | [Open IAM – Spezifikation](https://github.com/ida-open/open-iam/blob/91ac5b9d5f01e3fc01ce8ba394fcfc765813c0ae/spec/specification.md) |

Maßgeblich sind dort Open IAM SPEC-646 bis SPEC-656 (Schnittstellen, Entscheidung, Auflagen, Gültigkeit, Invalidierung,
Wiederanlauf) und SPEC-659 (Vertragsfälle). Die zugehörigen Anforderungen sind LH-FA-58 bis LH-FA-61 im Lastenheft von
Open IAM, nicht in diesem Repo.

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
