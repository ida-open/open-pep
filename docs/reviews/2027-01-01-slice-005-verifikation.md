# Verifikationsbericht: slice-005-kernmodell-und-ports — 2027-01-01

**Art:** Verifikation gegen DoD, Plan, [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur),
[LH-FA-01](../../spec/lastenheft.md#lh-fa-01--schutzumfang-und-ressourcenbindung),
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--austauschbare-entscheidungsinstanzen),
[LH-FA-07](../../spec/lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen),
[ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md) und `spec/architecture.md` §2 bis §4; kein Review.

**Rolle:** Verifier, Claude (claude-opus-5-6), eigener Kontext. **Datum:** 2027-01-01.

**Regelwerk:** `v7.2.0` · `regelwerk/modul-11-verification.md`.

**Gegenstand:** uncommitteter Arbeitsstand über `ff45ce0`, Stand nach `tools/harness/working-tree-hash.sh`:
`fb98d1dc87f0…28062205ecd`. Bis zum Ende der Proben blieb der Code unverändert; neu kam nur der Review-Report hinzu.
Dessen Findings (F-…) las der Verifier erst nach den eigenen Proben; wo sie dasselbe treffen, steht der Verweis.

## Gesamturteil

**Nicht bestätigt**, wegen des ersten Liefer-Punkts: Mehrdeutige Pfadsegmente lassen sich erzeugen, obwohl das Modell
sie ausschließt (V-1). Der zweite und der dritte Liefer-Punkt sind erfüllt; in keiner Probe erreichte ein Aufruf das
Ziel ohne gültige, gebundene Entscheidung. Nach dem Beheben von V-1 genügt eine Nachprüfung dieses Punkts sowie von V-2
und V-3.

## Liefer-Punkte

| DoD-Punkt | Ergebnis | Eigener Beleg |
|---|---|---|
| Kernmodell; ungültige Zustände nicht erzeugbar, durch Tests belegt | **nicht voll erfüllt** | Schutzbereich, Zugriff, Entscheidung und Gültigkeit sind abgebildet. Leere Namen, leere Bereiche, doppelte Kennungen, `.`, `..`, Trennzeichen, `%` und Steuerzeichen werden abgewiesen. Erzeugbar sind `..;` und weitere Formen, siehe V-1. Vier Zusagen der Unveränderlichkeit belegt kein Test, siehe V-4 |
| LH-RB-06: sechs Ports, protokollneutral, keine Pflichtprüfung auslassbar | erfüllt, Grenzen siehe V-5 und V-6 | siehe „Ports“. Belegt durch `make architecture-check` und Übersetzungsproben; ein Test im Repo belegt nur, dass der gelieferte Port alles verweigert |
| Durchlauf ohne Server und Netz; Ziel nur mit gültiger Entscheidung | erfüllt | siehe „Durchlauf“. Fehlende, abgelaufene und fremde Entscheidung sowie Ausnahmen der Ports verweigern. Ausnahme ohne Weiterleitung: Zeitport liefert `null`, siehe V-3 |

Beleg des Implementers: Der Gate-Nachweis im Repo nennt den Hash oben, `make gates` war also auf diesem Stand grün.
Eigene Läufe in der Kopie: `bash tools/repo/gradle.sh test` mit den vorhandenen Tests und den Proben Exit 0,
`make architecture-check` 0 Befunde. `make gates` selbst lief dort nicht, weil es den Nachweis des Repos überschriebe.

## Proben

### Kernmodell

| Probe | Ergebnis |
|---|---|
| `..;`, `..;x=1`, `.;`, `.. ` und ` ..` mit Leerzeichen, `..` in voller Breite, `..` mit breitenlosem Zeichen | alle erzeugbar; eine Route mit `subtree` auf `public` ordnet `public/..;/admin` der Ressource von `public` zu |
| einzelnes Surrogat `U+D800` | erzeugbar; als UTF-8 wird daraus `?` |
| `Release`, `Authorization.Granted`, `Assignment`, `AccessService`, `Authentication` aus einem fremden Kotlin-Modul | übersetzt nicht |
| eigene Umsetzung von `Decision`, `Authorization`, `Evidence`; `copy` auf `Release` und `Call` | übersetzt nicht |
| Erben von `Call`, `Route`, `Release`, `ProtectionScope`, `DecisionRequest`, `Validity` | nicht möglich, alle `final` |
| `new Release(…)` und `new AccessService(…)` aus Java | übersetzt und läuft, siehe F-10 |
| keine Schutzbereiche | keine Zuordnung, also Verweigerung |

### Ports

| Probe | Ergebnis |
|---|---|
| Importe in Kern, beiden Ports und Anwendungsschicht | nur `java.time`, `java.util.Collections` und `java.util.UUID`; Signaturen ohne Begriff eines Protokolls, HTTP und gRPC kommen nur im KDoc vor |
| `OpenPep.accessPort` ohne einen der Driven Ports, `AccessRequest` ohne Angabe zum Zugangsnachweis | übersetzt nicht; kein Vorgabewert, kein Schalter |
| gelieferter Port mit erlaubender Entscheidung | `UNAUTHENTICATED`, Ziel nicht erreicht |
| Reihenfolge gegen `spec/architecture.md` §4 | stimmt: Zuordnung, Token, Entscheidung, Beginn, Gültigkeit, Weiterleitung, Ergebnis |

### Durchlauf

22 einzelne Abschwächungen des Codes, je mit `gradle.sh test`:

| Abschwächung | Ergebnis |
|---|---|
| Bindung an die Anfrage, Ablauf in `authorize`, früheres der beiden Enden, Ablauf des Kontexts, Prüfung unmittelbar vor der Weiterleitung, Festhalten des Beginns, Eindeutigkeit der Route, leere Namen, Authentisierung des gelieferten Ports | 9 von 9 rot |
| Sperre: Prüfung in `respond`, `complete` und nach `receive`, dauerhaftes Schließen, Schließen am Ende, Abbruch zum Aufrufer, `terminate`, Blick auf die Uhr je Sekunde | 8 von 8 rot |
| Antwort der Entscheidungsinstanz außerhalb des schützenden Blocks auswerten | **grün**, siehe V-4 |
| Kopie der Listen in `ProtectionScope`, `ProtectionScopes`, `Route` und `TrustedKeys` weglassen | **4 von 4 grün**, siehe V-4 |

Mit `null` aus einem Java-Adapter: Entscheidung ergibt `DECISION_UNAVAILABLE`, ein Zielport ohne Ergebnis `UNKNOWN`
mit Abbruch, der Zeitport eine Ausnahme aus `access` (V-3). Das Ziel wurde nur mit gültiger Entscheidung erreicht.

### Ströme am Ende der Freigabe

Mit echter Uhr und eigenen Threads für beide Richtungen:

| Probe | Ergebnis |
|---|---|
| Strom über 1500 ms, Ziel ignoriert `terminate` und sendet weiter | `TERMINATION_REQUESTED` nach 1502 ms, letzter Abschnitt bei 1499 ms, danach keiner |
| Aufrufer nimmt nicht ab, `send` blockiert | nach 800 ms wie vorgesehen beendet, `abort` löst das wartende `send` |
| Uhr springt eine Stunde vor | beendet nach 1 s |
| Uhr springt zurück, während `terminate` noch läuft | ein Abschnitt passiert nach festgestelltem Ablauf, siehe V-2 |
| `forward` überträgt selbst, `awaitEnd` oder `terminate` kehrt nicht zurück | `access` kehrt nicht zurück, `abort` bleibt aus; 6 s beobachtet bei 500 ms Gültigkeit, siehe V-2 |
| Antwort vollständig, Ablauf vor der Rückkehr aus `forward` | `TERMINATION_REQUESTED` und `abort` nach `complete`, siehe F-11; Ablauf während `awaitEnd` ergibt `COMPLETED` |
| Antwort vollständig, `receive` wartet noch | `COMPLETED`, das wartende `receive` bleibt stehen, siehe F-5 |
| `send` vor `respond`, zweimal `complete` | wird durchgereicht und ergibt `COMPLETED`, siehe F-6 |

## Befunde

„Neu“ heißt: nicht im Review-Report.

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | HIGH | Wie F-1, unabhängig gefunden: Das Modell lässt Segmente zu, die ein Ziel als anderen Pfad lesen kann. Das verletzt den ersten Liefer-Punkt und das Negativkriterium von LH-FA-01. Neu ist das einzelne Surrogat: Zwei verschiedene Aufrufe ergeben als UTF-8 dieselben Bytes. Der Test prüft nur Formen, die der Code schon abweist. | `open-pep-domain/…/Call.kt` · `fun isUnambiguous`, „kein Segment lässt sich als anderer Pfad lesen“ |
| V-2 | MEDIUM | Wie F-4: Nach festgestelltem Ablauf schließt die Sperre erst, wenn `terminate` zurückkehrt. Neu: Auch ein `forward`, das selbst überträgt, hält `access` über das Ende hinaus fest; dann beginnt die Überwachung nie. Das bricht den Portvertrag, doch der Testadapter `answer` überträgt genau so. Ohne Rückstellen der Uhr passiert auch hier kein neuer Abschnitt. Die Verlängerung durch eine zurückgestellte Uhr (F-2) ist hier nicht eigens geprüft. | `open-pep-core/…/AccessRun.kt` · `supervise`, `forward`; `open-pep-core/…/AccessTest.kt` · `private fun answer` |
| V-3 | MEDIUM | Wie F-3: Liefert der Zeitport `null`, wirft `access`, statt zu verweigern. Nichts wird weitergeleitet, aber das Ergebnis `Denied` und sein Nachweis fehlen. „Ein Fehler des Ports führt zur Verweigerung“ gilt damit nur der Wirkung nach. | `open-pep-core/…/AccessRun.kt` · `covers(now())` |
| V-4 | LOW | Teils neu: Fünf Zusagen sind ohne Test, belegt durch die grünen Abschwächungen oben. Es sind `null` als Entscheidung (auch F-9) und, neu, die Kopien der Listen in `ProtectionScope`, `ProtectionScopes`, `Route` und `TrustedKeys`. Der Code hält alle fünf ein. | `open-pep-domain/…/ModelTest.kt`; `open-pep-core/…/AccessTest.kt` |
| V-5 | LOW | Neu: Was §1 des Plans ausschließt, steht im KDoc nicht als Grenze, obwohl §8 des Plans das verlangt. `DecisionPort` sagt nicht, dass eine hängende Instanz den Zugriff unbegrenzt aufhält; `AccessPort` nicht, dass kein Nachweis der protokollgebundenen Prüfungen verlangt wird; nirgends steht, dass die Ports bis zum ersten Release nicht stabil sind. „Keine Prüfung ist abwählbar (LH-RB-06)“ liest sich deshalb weiter, als es gilt. | `open-pep-adapter-api/…/DecisionPort.kt`; `open-pep-api/…/AccessPort.kt`; `open-pep-core/…/OpenPep.kt` |
| V-6 | INFO | Neu: `Attribute`, `entry` und `operation` nehmen Zeilenumbrüche an. Die Abwehr liegt bei den Adaptern, das entspricht `spec/architecture.md` §2. Kein KDoc nennt es, und ein Zieladapter könnte den Wert für geprüft halten. | `open-pep-domain/…/Attribute.kt`, `Call.kt` |

## Teile der DoD ohne Test

- Erster Punkt: die Formen aus V-1 und die vier Listen aus V-4.
- Zweiter Punkt: Protokollneutralität hält allein `make architecture-check` über Importe; die Signaturen prüft niemand
  automatisch. Dass keine Prüfung abwählbar ist, belegt kein Test im Repo, nur die Übersetzungsprobe oben.
- Zweiter Punkt: Den Port Vertrauensanker ruft der Code nirgends auf. Seine Tauglichkeit zeigt erst wave-002; die Tests
  ersetzen die Authentisierung im Modul.
- Dritter Punkt: `null` als fehlende Entscheidung und der Zeitport mit `null`. Beide Richtungen in eigenen Threads prüft
  kein Test; die Probe oben war unauffällig.

## Plan gegen Code

- Geplant und nicht geliefert: nichts aus §3; offen sind V-1 und die Closure-Punkte.
- Geliefert und nicht in §3 genannt: nichts, was über das Ziel hinausgeht. Die Sperre und die Beendigung am Ende der
  Freigabe folgen aus dem Zielport mit laufendem Zugriff, den der Auftraggeber vorgab.
- Vorgaben des Auftraggebers eingehalten: blockierende Ports, laufender Zugriff, gelieferter Port verweigert alles.
- Ausschlüsse aus §1: Tokenprüfung, lokale Regeln, öffentliche Routen, Zeitgrenze, Fähigkeiten und die Ports für BLF,
  Auflagen, Verwaltung und Nachweiszugang kommen im Code nicht vor und sind nirgends als vorhanden zugesagt. Beide
  README nennen keine nutzbare Funktion, `OpenPep` nennt die fehlende Tokenprüfung. `spec/architecture.md` beschreibt
  das Zielbild. Was im KDoc als Grenze fehlt, steht in V-5; dass die Roadmap zwei Ausschlüsse nicht nennt, in F-12.
- `spec/architecture.md` §2 und [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md): eingehalten. Die
  Fähigkeiten des Adapters, die `ARC-009` kennt, fehlen planmäßig.

## Hinweise zum Ausgang der Risiken

| Risiko aus §6 | Was die Belege sagen |
|---|---|
| Früh veröffentlichter Port schwer zu ändern | weiter offen: wave-002 ändert den Port, und der Code nennt ihn nicht als instabil (V-5) |
| Ströme zu spät abgebildet | Ströme in beide Richtungen sind abgebildet und enden mit der Freigabe. Offen bleiben V-2, F-5 und die Nachrichtengrenzen aus F-13 |

## Offen vor der Closure

- V-1 beheben und mit Tests belegen; V-2 und V-3 beheben; V-4 bis V-6 beheben oder begründet zuweisen.
- Die übrigen Findings des Review-Reports, danach Nachprüfung.
- DoD-Häkchen, Closure-Notiz mit Lerneintrag, Ausgang beider Risiken, Beobachtungs-Register: V-1, V-4 und V-5 sind
  weitere Belege für `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`.
- Commit auf `main` und `make gates` dort.

## Grenzen und Abweichungen

- Kein echtes Ziel, kein echter Adapter: Dass ein Ziel `..;` als `..` liest, ist bekanntes Verhalten mancher
  Servlet-Container und hier nicht an einem Server nachgestellt.
- Nebenläufigkeit ist an je einem Lauf beobachtet, nicht systematisch geprüft.
- Die Proben liefen in Kopien mit verlinkten Werkzeugen und der Gradle-Ablage des Repos, auf stark belasteter Maschine.

## Nachprüfung

**Gegenstand:** korrigierter Arbeitsstand, weiter über `ff45ce0`, Hash `d59250b767a6…7a541ce97c0`, berechnet vor diesem
Abschnitt. Der Gate-Nachweis im Repo nannte denselben Hash, `make gates` war also auf diesem Stand grün. Der Code blieb
bis zum Ende der Proben gleich. Der Text oben steht im Wortlaut der Erstprüfung; die Ergebnisse zu Strömen dort gelten
für den alten Ablauf und sind hier neu erhoben. Die neuen Findings des Reviews (F-15 bis F-22) las der Verifier erst
nach den eigenen Proben.

**Gesamturteil: noch nicht bestätigt**, wegen eines Rests im ersten Liefer-Punkt: Einige Zeichen, die das Modell
ausdrücklich ausschließt, nimmt es noch an (V-7). Der zweite und der dritte Liefer-Punkt sind erfüllt. Im neuen Ablauf
nach der Freigabe gibt es zwei MEDIUM-Befunde (V-8, V-9); sie verletzen keinen Liefer-Punkt, aber Zusagen des Codes.

### Status der Befunde

| ID | Ergebnis | Eigene Probe am korrigierten Stand |
|---|---|---|
| V-1 | teilweise behoben, Rest siehe V-7 | `..;`, `..;x=1`, `.;`, `...`, `..` mit Leerzeichen, in voller Breite oder mit breitenlosem Zeichen, einzelnes Surrogat: alle abgewiesen; `public/..;/admin` ist nicht mehr darstellbar |
| V-2 | behoben, neue Lücken siehe V-8 und V-9 | siehe „Ablauf nach der Freigabe“: Sperren und Trennen warten nicht mehr auf `forward`, `awaitEnd` oder `terminate` |
| V-3 | behoben | Zeitport mit `null` ab dem ersten Aufruf oder nach der Entscheidung ergibt `TIME_UNAVAILABLE`; belegt durch den neuen Test, alle Blicke auf die Uhr liegen im schützenden Block |
| V-4 | behoben | die fünf Abschwächungen der Erstprüfung sind jetzt alle rot |
| V-5 | behoben bis auf eine Kleinigkeit | `DecisionPort` nennt die fehlende Zeitgrenze, `AccessPort` den fehlenden Fähigkeitsnachweis. „Nicht stabil“ steht nur an `AccessPort`, nicht an den fünf übrigen Ports, für die §1 es ebenso sagt |
| V-6 | behoben | Steuerzeichen in `entry`, `operation` und im Namen eines Attributs werden abgewiesen; für den Wert steht die Grenze im KDoc |
| F-2 | behoben | Uhr eine Stunde zurück, während der Strom läuft: Ende nach 1504 ms bei 1500 ms Gültigkeit, danach kein Abschnitt. Zurück während der Entscheidung: Ende zur ursprünglichen Zeit; dauert die Entscheidung über den Ablauf hinaus, `EXPIRED`, und das Ziel wird nicht erreicht. Zurück während `terminate`: Datenweg bleibt zu |

### Liefer-Punkte

| DoD-Punkt | Ergebnis | Begründung |
|---|---|---|
| Kernmodell; ungültige Zustände nicht erzeugbar, durch Tests belegt | **fast erfüllt** | offen ist allein V-7 |
| LH-RB-06: sechs Ports, protokollneutral, keine Pflichtprüfung auslassbar | erfüllt | Die geänderten Ports enthalten keinen Begriff eines Protokolls und keinen Schalter; der gelieferte Zusammenbau verlangt weiter alle Ports und verweigert alles |
| Durchlauf ohne Server und Netz; Ziel nur mit gültiger Entscheidung | erfüllt | Fehlende, auch `null`, abgelaufene und fremde Entscheidung und Fehler der Ports verweigern. In keiner Probe erreichte ein Aufruf das Ziel ohne gültige Entscheidung |

### Ablauf nach der Freigabe

Mit echter Uhr und eigenen Threads:

| Probe | Ergebnis |
|---|---|
| Strom in zwei Threads, Ziel sendet nach `terminate` weiter | bei 1500 ms Gültigkeit letzter Abschnitt bei 1500 ms, danach keiner, `TERMINATION_REQUESTED` |
| `send` blockiert am Aufrufer | nach 800 ms wie vorgesehen gelöst und beendet |
| `forward` überträgt selbst und blockiert in `receive` | nach 500 ms gelöst, `UNKNOWN` |
| `awaitEnd` kehrt nie zurück | Aufrufer nach 500 ms getrennt, `terminate` gerufen, Ende nachgewiesen; `access` selbst kehrt nicht zurück, wie `ForwardedAccess` es als Grenze nennt |
| `terminate` oder `close` kehrt nicht zurück | Aufrufer bei 500 ms getrennt, Ergebnis nach rund 1500 ms |
| Uhr eine Stunde vor; verstrichene Zeit nicht lesbar | Ende nach 1 s; sofortiges Ende |
| Antwort vollständig, dann Ablauf | `COMPLETED`; `terminate` unterbleibt, siehe F-18 |
| Ziel antwortet früh und bricht seinen wartenden Leser selbst ab | `UNKNOWN`, siehe V-10 |
| `terminate` unterbricht den Thread, in dem `awaitEnd` lief | `access` wirft, siehe V-8 |
| 20 Adapter blockieren in `synchronized` bei 20 Prozessoren | unbeteiligter Zugriff endet nicht, siehe V-9 |

18 einzelne Abschwächungen, darunter die der Uhr, der Sperre, des Wächters, der Bindung und der Listen: 16 rot. Grün
bleiben zwei, siehe V-11.

### Plan und Roadmap

- §1 und §3 des Plans passen zum Code. Die neuen Dateien liegen in den genannten Modulen, und nichts aus den
  Ausschlüssen ist geliefert oder als vorhanden zugesagt.
- Die Zeile von wave-002 in der Roadmap nennt die Zeitgrenze der Entscheidung (LH-QA-03) und den Fähigkeitsnachweis
  (LH-RB-06); das Drift-Log führt die Umplanung. Öffentliche Routen sind dort nur mitgemeint, unter „Ressourcenbindung“
  mit LH-FA-01.
- `slice-006` steht in der Roadmap und in wave-001; er berührt die Liefer-Punkte dieses Slice nicht.

### Neue Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-7 | MEDIUM | Wie F-15, unabhängig gefunden: Der KDoc von `Call` schließt verwechselbare Formen und Formatzeichen aus, angenommen werden noch acht Zeichen, darunter `U+037E` (wird schon bei NFC zu `;`) und `U+FE30` (wird bei NFKC zu `..`). `public/..` mit `U+037E` und `/admin` ordnet die Route auf `public` zu. Neu: Auch 127 Formatzeichen oberhalb von `U+FFFF` gehen durch, etwa `..` mit `U+E0001`, weil die Prüfung einzelne `Char` statt Codepoints betrachtet. Naheliegend: je Codepoint prüfen und das Segment auch in NFKC-Form prüfen statt gegen eine Liste. | `open-pep-domain/…/CallRules.kt` · `LOOKALIKES`, `CharCategory.FORMAT` |
| V-8 | MEDIUM | Wie F-16, mit einem häufigeren Auslöser: Scheitert das Ziel und unterbricht `terminate` den Arbeitsthread des Adapters, eine übliche Art zu beenden, trifft das den Thread des Aufrufers in `join`. `access` wirft dann `InterruptedException`; `AccessResult` und Nachweis des Endes fehlen, obwohl weitergeleitet wurde. `AccessPort` sagt zu, jeden Ausgang als Ergebnis zu melden. Endet der Zugriff durch Ablauf, stimmt das Ergebnis, aber der Thread kehrt unterbrochen zum Driving Adapter zurück. | `open-pep-core/…/ForwardedAccess.kt` · `.join(ADAPTER_LIMIT)`, `end(gate.expired)` |
| V-9 | MEDIUM | Wie F-17: Der Wächter läuft auf virtuellen Threads. Blockieren so viele Adapter in `synchronized`, wie es Prozessoren gibt, endet unter JDK 21 kein anderer Zugriff mehr mit seiner Freigabe. In der Probe war er 5,5 s nach Ablauf weder getrennt noch nachgewiesen. Neu: Dafür muss kein `terminate` hängen; es genügt `awaitEnd`, wenn ein Driving Adapter Zugriffe selbst auf virtuellen Threads ausführt. Neue Abschnitte hält die Sperre weiter auf. | `open-pep-core/…/ForwardedAccess.kt` · `Thread.startVirtualThread` |
| V-10 | LOW | Neu: Antwortet das Ziel vor dem Ende der Anfrage und bricht der Zieladapter sein eigenes wartendes `receive` ab, gilt die Antwort als gescheitert; `complete` wirft, das Ergebnis ist `UNKNOWN`. Der Adapter muss den Leser also bis nach `complete` warten lassen. Kein Vertrag sagt das; „nach einer gescheiterten Übergabe“ liest sich wie die Antwort allein. Die Abweichung geht zur vorsichtigen Seite. | `open-pep-core/…/ExchangeGate.kt` · `handOver` in `receive`; `open-pep-adapter-api/…/ReleasedExchange.kt` |
| V-11 | LOW | Neu: Zwei Zusagen sind ohne Test. Wartet das Ende unbegrenzt auf `close`, bleibt alles grün, ebenso wenn die Uhr des Zugriffs erst nach der Authentisierung beginnt. Der Code hält beide ein. | `open-pep-core/…/AccessTest.kt`; `ForwardedAccess.kt` · `disconnect.join`; `AccessRun.kt` · `AccessClock(service.time)` |

### Offen vor der Closure

- V-7 beheben und mit Tests belegen; damit wäre der erste Liefer-Punkt erfüllt.
- V-8 und V-9 sowie F-18 beheben; V-10, V-11, der Rest von V-5 und F-19 bis F-22 beheben oder begründet zuweisen.
- Die Closure-Punkte wie oben. V-7 ist ein weiterer Beleg für `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`.

### Grenzen der Nachprüfung

- Nicht wiederholt sind die Übersetzungsproben aus fremden Modulen und `make architecture-check`; Sichtbarkeit und
  Zusammenbau sind am Code verglichen, das Gate belegt der Nachweis oben.
- F-18 bis F-22 sind nicht eigens nachgestellt, außer dem fehlenden `terminate` aus F-18. Nebenläufigkeit ist je einmal
  beobachtet, auf stark belasteter Maschine.

## Zweite Nachprüfung

**Gegenstand:** Arbeitsstand über `ff45ce0`, Hash `00e80f8bdd20…25e408a73`, berechnet vor diesem Abschnitt. Der
Gate-Nachweis im Repo nannte denselben Hash. Geprüft sind allein V-7 bis V-11, der Rest von V-5 und die Liefer-Punkte.
F-23 las der Verifier erst nach den eigenen Proben. Der Code blieb bis zu deren Ende gleich.

**Gesamturteil: bestätigt.** Alle drei Liefer-Punkte der DoD sind erfüllt. Zwei Befunde bleiben (V-12, V-13); sie
verletzen keinen Liefer-Punkt. V-13 sollte vor der Closure behoben oder einem Slice zugewiesen werden. Die
Closure-Punkte sind offen und hier nicht bestätigt.

### Status der Punkte

| ID | Ergebnis | Eigene Probe |
|---|---|---|
| V-5, Rest | behoben | alle sechs Ports nennen im KDoc, dass sie bis zum ersten Release nicht stabil sind |
| V-7 | behoben | alle Codepunkte ab `U+0080` in NFC, NFD, NFKC und NFKD: Keiner, der einen Punkt oder Trenner ergibt, wird angenommen; kein Formatzeichen auch oberhalb von `U+FFFF`. Gewöhnliche Segmente, darunter Umlaute, Japanisch, Devanagari und Emoji, bleiben darstellbar |
| V-8 | behoben | `terminate` unterbricht den Arbeitsthread, Unterbrechung während `close` auf Plattform- und virtuellem Thread, Dauerunterbrechung bei hängendem `close`: jeweils Ergebnis und Nachweis, im letzten Fall nach 1 s; die Unterbrechung bleibt am Thread sichtbar |
| V-9 | behoben | 40 Adapter blockieren in `synchronized` bei 20 Prozessoren, in `awaitEnd` und in `terminate`: Ein anderer Zugriff mit 500 ms Gültigkeit wird nach 503 ms getrennt und danach nachgewiesen. Folge der Lösung siehe V-13 |
| V-10 | im Kern behoben, Rest siehe V-12 | Lässt der Adapter `receive` stehen und kehrt `awaitEnd` nach `complete` zurück, ist das Ergebnis sofort `COMPLETED`, und der Leser wird gelöst |
| V-11 | behoben | unbegrenztes Warten auf `close` und Beginn der Uhr erst nach der Authentisierung sind jetzt rot |

Dazu sieben Abschwächungen, darunter die zwei aus V-11, virtuelle statt Plattform-Threads, nicht aufgefangene
Unterbrechung, ein fehlendes Zeichen in der Liste, Formatzeichen nur je `Char` und kein `terminate` nach vollständiger
Antwort (F-18): alle sieben rot.

### Liefer-Punkte

| DoD-Punkt | Ergebnis | Begründung |
|---|---|---|
| Kernmodell; ungültige Zustände nicht erzeugbar, durch Tests belegt | **erfüllt** | V-7 ist behoben; ein Test vergleicht die Liste mit der Normalisierung des JDK. Wie das Ziel die übrigen Segmente liest, nennt der KDoc als Grenze |
| LH-RB-06: sechs Ports, protokollneutral, keine Pflichtprüfung auslassbar | **erfüllt** | an den Signaturen hat sich nichts geändert, nur an Zusagen und Grenzen im KDoc |
| Durchlauf ohne Server und Netz; Ziel nur mit gültiger Entscheidung | **erfüllt** | Der Weg bis zur Freigabe ist unverändert, seine Tests sind grün; auch in V-13 erreicht kein Aufruf das Ziel |

### Neue Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-12 | LOW | Der KDoc von `receive` sagt, das Hexagon löse einen wartenden Aufruf nach `complete`. Tatsächlich löst es ihn erst, wenn `awaitEnd` zurückkehrt oder die Freigabe endet. Wartet ein Adapter in `awaitEnd` nach `complete` noch auf seinen Leser oder liest er dort selbst, blockieren sich beide: In der Probe kam das richtige `COMPLETED` erst nach 3008 ms, am Ende der Gültigkeit von 3000 ms. Bei einem Token mit einer Stunde hinge der Zugriff so lange. Naheliegend: im KDoc verlangen, dass `awaitEnd` nach `complete` ohne den Leser zurückkehrt, oder den `Exchange` schon nach `complete` schließen. | `open-pep-adapter-api/…/ReleasedExchange.kt` · „das Hexagon löst ihn nach [complete]“ |
| V-13 | MEDIUM | Wie F-23: Kann das System keinen Thread mehr anlegen, wirft `access` einen `OutOfMemoryError` statt eines Ergebnisses. Eigene Probe beim Start der Weiterleitung, mit begrenzter Threadzahl: Das Ziel wird nicht erreicht, aber `Started` bleibt ohne Ende im Nachweis. Den Fall am Ende der Freigabe, in dem `close` und `terminate` ausbleiben, hat nur der Review nachgestellt. Die Lösung zu V-9 macht ihn erreichbarer: Jeder Zugriff braucht jetzt eigene Plattform-Threads. | `open-pep-core/…/ForwardedAccess.kt` · `detached`, `guard` |

### Offen vor der Closure

- V-13 beheben oder zuweisen, V-12 im KDoc oder im Ablauf richtigstellen.
- Die Closure-Punkte der DoD, Ausgang beider Risiken, Commit auf `main` und `make gates` dort.

### Grenzen der zweiten Nachprüfung

- Der Abgleich der Zeichen gilt für die Unicode-Fassung von JDK 21; ein Ziel mit anderer Fassung ist nicht geprüft.
- F-19 bis F-22 sind nicht geprüft. `make gates` lief nicht eigens; den Stand belegt der Nachweis oben.

## Dritte Nachprüfung

**Gegenstand:** Arbeitsstand über `ff45ce0`, Hash `19ef2a84218e…24bda63e1`, berechnet vor diesem Abschnitt; der
Gate-Nachweis im Repo nannte denselben Hash. Geprüft sind allein V-12, V-13 und der dritte Liefer-Punkt nach der
Änderung zu F-24. Der Code blieb bis zum Ende der Proben gleich.

**Gesamturteil: bestätigt.** V-12 und V-13 sind behoben, der dritte Liefer-Punkt gilt weiter. Am Kernmodell und an den
Ports ist hier nur der neue Verweigerungsgrund und der KDoc zu V-12 geprüft. Neu sind ein LOW- und ein INFO-Befund,
keiner blockiert. Die Closure-Punkte bleiben offen.

| Gegenstand | Ergebnis | Eigene Probe |
|---|---|---|
| V-12 | behoben | Der KDoc nennt jetzt die Rückkehr von `awaitEnd` als Auslöser und verlangt, dass es nicht auf den Leser wartet. Das entspricht dem Ablauf aus der zweiten Nachprüfung |
| V-13 | behoben | mit echter Grenze für Threads: Start ergibt `RESOURCES_EXHAUSTED` ohne Weiterleitung, mit `Started` und `Denied`; Ende ergibt `COMPLETED` mit `close` und Nachweis; Ablauf ergibt `TERMINATION_REQUESTED` mit `close`, `terminate` und Nachweis |
| Liefer-Punkt 3, Entscheidung und Ports | erfüllt | Verbot, abgelaufene und fremde Entscheidung, Ausnahme der Entscheidungsinstanz und der Ablage: verweigert, Ziel nicht erreicht, `Exchange` unberührt. Die gültige Entscheidung erreicht es genau einmal |
| Liefer-Punkt 3, Ablauf kurz vor dem Ziel | erfüllt | Ablauf beim Festhalten des Beginns, nach dem Start des Wächters oder vom Wächter festgestellt mit danach zurückgestellter Uhr: jeweils `EXPIRED`, Ziel nicht erreicht |
| Wettlauf, zweimal 4000 Zugriffe mit höchstens 0,6 ms Gültigkeit | ohne Widerspruch | Ergebnis, Weiterleitung, `close` und Nachweis passten in jedem Fall zusammen |

Zwischen letzter Prüfung und Aufruf des Ziels bleibt die Zeit, die das System den Thread anhält; im Wettlauf waren es
auf stark belasteter Maschine höchstens 12 ms. Ganz schließen lässt sich das nicht, und über den `ReleasedExchange`
passiert dann nichts mehr. Den Aufruf selbst hat der Zieladapter zu diesem Zeitpunkt schon.

Vier Abschwächungen: Ohne letzte Prüfung, ohne Auffangen beim Start des Wächters und ohne Ersatz für fehlende Helfer
wird der Testlauf rot; die vierte bleibt grün, siehe V-14.

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-14 | LOW | Dass ein vom Wächter schon festgestellter Ablauf die Weiterleitung verhindert, auch wenn die Uhr danach zurückspringt, belegt kein Test: Ohne `&& !ending` bleibt alles grün. Der Code hält es ein. | `open-pep-core/…/ForwardedAccess.kt` · `begun = valid && !ending`; `AccessTest.kt` |
| V-15 | INFO | Fällt die Uhr nach dem Festhalten des Beginns aus, lautet der Grund `EXPIRED` statt `TIME_UNAVAILABLE`. Die Verweigerung stimmt; `evidenceRecorded` steht auf `false`, weil auch der Nachweis eine Zeit braucht. Für die Fehlersuche ist der Grund irreführend. | `open-pep-core/…/ForwardedAccess.kt` · `begin`; `AccessRun.kt` · `Denial(DenialReason.EXPIRED)` |

**Offen vor der Closure:** V-14 und V-15 beheben oder begründet zuweisen, dazu die Closure-Punkte der DoD, der Ausgang
beider Risiken, der Commit auf `main` und `make gates` dort.
