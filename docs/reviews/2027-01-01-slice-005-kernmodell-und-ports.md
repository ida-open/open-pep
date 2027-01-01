# Review-Report: slice-005-kernmodell-und-ports — 2027-01-01

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen, Hard Rules und Konventionen.

**Gegenstand:** uncommitteter Arbeitsstand über `ff45ce0`, einschließlich unversionierter Dateien. Stand nach
`tools/harness/working-tree-hash.sh`: `fb98d1dc87f0…28062205ecd`, berechnet vor dem Anlegen dieses Reports.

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

**Eingangs-Kontext:** Plan von `slice-005`, [ADR-0001](../plan/adr/0001-framework-in-hexagonaler-architektur.md),
[LH-FA-01](../../spec/lastenheft.md#lh-fa-01--schutzumfang-und-ressourcenbindung),
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--austauschbare-entscheidungsinstanzen),
[LH-FA-07](../../spec/lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen),
[LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung),
[LH-FA-15](../../spec/lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis),
[LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur), `spec/architecture.md` §1 bis §6,
`AGENTS.md` §3, der Review zu `slice-004` und die Beobachtung `BEO-ALL/waechter-sagt-mehr-zu-als-er-prueft`.

**Vorgaben des Auftraggebers, nicht beanstandet:** blockierende Ports, ein Zielport mit laufendem Zugriff und ein
gelieferter Zugriffsport, der alles verweigert.

**Einschränkungen des Laufs:** Alle Proben liefen in einer Kopie des Arbeitsstands mit Testadaptern; Zeit und
Threads steuerten die Proben. Die DoD prüft der Verifier.

---

## Findings

Form nach §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | `Call` nimmt das Segment `..;` an, obwohl der KDoc zusagt, kein Segment lasse sich als anderer Pfad lesen; ebenso `..;x=1`, `.. ` mit Leerzeichen und `．．` in voller Breite. Szenario: Eine Route mit `subtree` auf `files` gibt `files/..;/admin` frei; ein Ziel, das Pfadparameter ab `;` abtrennt (verbreitet bei Servlet-Containern), liest `/admin`. Entschieden wurde über die Ressource von `files`. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--schutzumfang-und-ressourcenbindung), Negative | `open-pep-domain/…/Call.kt` · „kein Segment lässt sich als anderer Pfad lesen“, `fun isUnambiguous` | ja — `make test` mit diesem Segment | Zusage im KDoc geht über die Prüfung hinaus |
| F-2 | HIGH | Wird die Uhr während eines laufenden Zugriffs zurückgestellt, verlängert sich die Freigabe um denselben Betrag; die Restzeit wird jede Sekunde neu aus der Uhr berechnet. In der Probe floss ein Strom mit 60 s Gültigkeit nach einem Sprung um 1 h zurück insgesamt 3660 s. Der Kommentar sagt, die Sekunde begrenze die Wirkung einer verstellten Uhr; das gilt nur für Sprünge nach vorn. | [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung) | `open-pep-core/…/AccessRun.kt` · „begrenzt die Wirkung einer verstellten Uhr“, `Duration.between(service.time.now(), release.validity.until)` | ja — `make test` mit gestellter Uhr | Freigabe läuft über ihr Ende hinaus |
| F-3 | MEDIUM | Liefert ein Zeitadapter in Java `null`, wirft `access` eine `NullPointerException`, statt zu verweigern: Zwei Prüfungen der Gültigkeit liegen außerhalb von `orDeny`. Weitergeleitet wird nichts. Bei `null` im ersten Aufruf fehlt jeder Nachweis, bei `null` im vierten bleibt `Started` ohne Ergebnis stehen und liest sich wie ein unklarer Ausgang. Der Port sagt zu, jeden Ausgang als `AccessResult` zu melden, auch Fehler. | [LH-FA-13](../../spec/lastenheft.md#lh-fa-13--fehlerverhalten-und-verfügbarkeit), [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis) | `open-pep-core/…/AccessRun.kt` · `if (!context.validity.covers(now()))`, `if (!release.validity.covers(now()))`; `open-pep-api/…/AccessPort.kt` · „meldet jeden Ausgang“ | ja — `make test` mit Java-Adapter | null aus Java nicht behandelt |
| F-4 | MEDIUM | Die Sperre schließt und der Aufrufer wird abgebrochen erst, nachdem `awaitEnd` und `terminate` des Zieladapters zurückgekehrt sind. Hält `awaitEnd` seine Frist nicht ein, gab es 600 s nach Ablauf weder `terminate` noch `abort`, und ein vor Ablauf begonnenes `send` blieb offen. Blockiert `terminate`, lief nach Zurückstellen der Uhr wieder ein Abschnitt durch, obwohl der Ablauf schon festgestellt war. `ExchangeGate` sagt Unabhängigkeit davon zu, ob der Zieladapter reagiert. | [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung) | `open-pep-core/…/AccessRun.kt` · `gate.close()` in `forward`, `running.terminate()` in `supervise`; `ExchangeGate.kt` · „unabhängig davon, ob der Zieladapter reagiert“ | ja — `make test` mit blockierendem Adapter | Beendigung hängt vom Zieladapter ab |
| F-5 | MEDIUM | Bei `COMPLETED` bleibt ein Thread des Zieladapters in `exchange.receive()` hängen: `access` kehrt zurück, `abort` unterbleibt, und kein Vertrag sagt, wer den Leser löst. Szenario: Das Ziel antwortet vor dem Ende der Anfrage, bei gRPC und HTTP zulässig. Je Zugriff bleibt ein Thread stehen, oder er liest weiter, während der Driving Adapter die Verbindung schon für die nächste Anfrage nutzt. | [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen), [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--begrenzter-ressourcenverbrauch) | `open-pep-core/…/AccessRun.kt` · `if (end != AccessEnd.COMPLETED) attempt { exchange.abort() }`; `open-pep-api/…/Exchange.kt` · „löst wartende Aufrufe“ | ja — `make test` mit Leser in eigenem Thread | Nutzung des Datenwegs nach dem Ende des Zugriffs |
| F-6 | MEDIUM | `ExchangeGate` wertet die Antwort als vollständig, sobald `complete` gelingt, ohne Rücksicht auf den Verlauf davor. Scheitert `send` am Aufrufer und ruft der Adapter trotzdem `complete`, stehen Ergebnis und Nachweis auf `COMPLETED`; ebenso ohne jedes `respond`. `AccessEnd.COMPLETED` sagt zu, das Ziel habe geantwortet und die Antwort sei vollständig übergeben. | [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis) | `open-pep-core/…/ExchangeGate.kt` · `completed = true`; `open-pep-domain/…/AccessEnd.kt` · „die Antwort ist vollständig übergeben“ | ja — `make test` mit solchem Adapter | Nachweis sagt mehr als beobachtet wurde |
| F-7 | MEDIUM | `Exchange.receive` nennt `null` als Ende der Anfrage, aber nicht, was bei einem Abbruch durch den Aufrufer gilt. Szenario: Die Verbindung reißt mitten im Body ab, ein Driving Adapter meldet `null`, und das Ziel verarbeitet die gekürzte Anfrage als vollständige. Der KDoc beider Schnittstellen nennt als Ausnahme nur das Ende der Freigabe. | [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen) | `open-pep-api/…/Exchange.kt` und `open-pep-adapter-api/…/ReleasedExchange.kt` · „Nächster Abschnitt der Anfrage, null an ihrem Ende“ | nein | Fehlerfall im Portvertrag nicht benannt |
| F-8 | MEDIUM | HTTP-Aufrufe lassen sich nicht ohne Verlust darstellen. `/orders/` scheitert am leeren Segment, das der KDoc unter den abgewiesenen Formen nicht nennt; `?flag` und `?flag=` fallen zusammen. Szenario: Ein Driving Adapter verweigert alle Pfade mit Schrägstrich am Ende oder lässt ihn weg, und das Ziel erhält einen anderen Aufruf als den empfangenen. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur), [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen) | `open-pep-domain/…/Call.kt` · `segment.isNotEmpty()`, „genau er wird weitergeleitet“; `Attribute.kt` · `public val value: String` | ja — `make test` mit leerem Segment | Aufruf nicht verlustfrei abbildbar |
| F-9 | MEDIUM | Zusagen zu `null` und Nebenläufigkeit sind ungetestet. Alle Tests bleiben grün, wenn `authorize` aus dem schützenden Block genommen wird, obwohl der Kommentar dort den Java-Adapter mit `null` nennt, und wenn zugleich alle drei `@Volatile` fehlen. Jeder Testadapter überträgt im Thread des Aufrufs, entgegen dem Vertrag von `forward`. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur), Maintainability | `open-pep-core/…/AccessTest.kt` · `private fun answer`; `AccessRun.kt` · „Ein Java-Adapter kann null liefern“; `TargetPort.kt` · „in einem eigenen“ | ja — `make test` mit diesen Änderungen bleibt grün | Negativtest fehlt für eine Zusage |
| F-10 | LOW | Aus Java sind die `internal`-Konstruktoren erreichbar. Eine Java-Klasse in einem fremden Paket übersetzt `new Release(anfrage, gueltigkeit)` und `new AccessService(…)` mit eigener Authentisierung. Der KDoc sagt zu, `Release` entstehe allein in `authorize`. Das braucht Absicht; vor absichtlichem Code im selben Prozess schützt das Hexagon nach `spec/architecture.md` §2 nicht. | `AGENTS.md` §3.7 | `open-pep-domain/…/Release.kt` · „Sie entsteht allein in“; `open-pep-core/…/AccessService.kt` · `internal class AccessService` | ja — Java-Datei in den Testquellen | Zusage im KDoc geht über die Prüfung hinaus |
| F-11 | LOW | Endet die Freigabe zwischen vollständiger Antwort und nächster Abfrage, meldet `access` `TERMINATION_REQUESTED` und ruft `abort` nach `complete`. Der KDoc von `Forwarded` sagt dann, die Antwort sei abgebrochen; der Aufrufer hat sie aber ganz. Die Abweichung geht zur vorsichtigen Seite. | `AGENTS.md` §3.7 | `open-pep-api/…/AccessResult.kt` · „Außer bei [AccessEnd.COMPLETED] ist die Antwort abgebrochen“ | ja — `make test` mit gestellter Uhr | Zusage im KDoc geht über die Prüfung hinaus |
| F-12 | LOW | §1 verschiebt die Zeitgrenze der Entscheidung (LH-QA-03) und die Fähigkeiten eines Driving Adapters (LH-RB-06) nach wave-002. Die Zeile dieser Welle in der Roadmap nennt beide nicht; LH-QA-03 steht dort erst bei wave-007. | `v7.2.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Plan von `slice-005` §1 · „sie ergänzen Modell und Port in wave-002“ | nein | Verschobener Umfang ohne Ziel in der Roadmap |
| F-13 | INFO | WebSocket passt nur als Strom roher Frames: Abschnitte tragen keine Bedeutung, Nachrichtengrenzen und Art (Text, binär) muss ein Adapter also selbst in die Bytes kodieren. Das betrifft vor allem Filter in einer Anwendung, deren Server nur fertige Nachrichten liefert. | [LH-RB-06](../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur) | `open-pep-api/…/Exchange.kt` · „deren Abschnitte keine“ | nein | Grenze des Ports für Ströme |
| F-14 | INFO | `Evidence.Denied` nennt nur Kennung, Zeit und Grund. Nach einem Verbot ist aus den Nachweisen nicht ersichtlich, wem was verweigert wurde, und ohne Mandant lässt sich die Aufbewahrungsfrist je Mandant nicht zuordnen. Zuständig ist der Planner für die Welle der Nachweise. | [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis), [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--datenschutz) | `open-pep-domain/…/Evidence.kt` · `public data class Denied` | nein | Nachweis ohne Bezug zum Gegenstand |

F-2 steht auf HIGH, weil der Skill Korrektheitsfehler in der Beendigung dort einordnet und `ExchangeGate` die
zurückgestellte Uhr selbst als Fall nennt. Auslöser ist ein Sprung der Uhr des Hosts, nicht der Aufrufer.

## Belegte Gegenproben

| Eingriff | Ergebnis |
|---|---|
| keiner | `gradle.sh test` in der Kopie grün |
| Segmente aus F-1 über eine Route mit `subtree` | viermal `Forwarded`, das Ziel sah den Pfad unverändert |
| Uhr nach 50 s um 1 h zurück | Ende nach 3660 s |
| Uhr liefert `null` ab dem 1., 2., 3., 4. Aufruf | Ausnahme, `DECISION_UNAVAILABLE`, `EVIDENCE_UNAVAILABLE`, Ausnahme; nie eine Weiterleitung |
| `send` prüft vor Ablauf die Uhr und läuft nach der Rückkehr von `access` weiter | abgewiesen; `pass` liest den Zustand nach der Uhr erneut |
| `awaitEnd` blockiert, `terminate` blockiert | siehe F-4 |
| `send` scheitert, danach `complete`; `complete` ohne `respond` | jeweils `COMPLETED`, siehe F-6 |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `open-pep-domain/src/main` | geprüft; Befunde F-1, F-8, F-10, F-14. Ohne Befund: Bindung in `authorize`, Kopien der Listen, Ausgaben von `toString`, eindeutige Zuordnung über Bereiche hinweg |
| `open-pep-api/src/main` | geprüft; Befunde F-7, F-11, F-13. Keine Begriffe eines Protokolls in den Signaturen |
| `open-pep-adapter-api/src/main` | geprüft; Befund F-7. Keine Möglichkeit, eine Prüfung abzuwählen |
| `open-pep-core/src/main` | geprüft; Befunde F-2 bis F-6. Ohne Befund: Reihenfolge der Prüfungen, Fehler und Unterbrechung eines Ports vor der Weiterleitung, `null` aus Entscheidung und Zielport (am Code) |
| gelieferter Zugriffsport `OpenPep.accessPort` | geprüft, ohne Befund; er verweigert jeden Zugriff, aus Kotlin gibt es keinen Ersatz |
| `open-pep-domain/src/test`, `open-pep-core/src/test` | geprüft; Befund F-9 |
| Plan von `slice-005` | geprüft; Befund F-12 |
| Suppression, Gate-Lockerung, Geheimnisse, Zeilenlänge | geprüft, ohne Befund |

## Nicht geprüft

- Echte Adapter für HTTP, gRPC oder WebSocket; das Verhalten eines Ziels zu F-1 ist nicht an einem Server belegt.
- Die Wirkung fehlender `@Volatile` zur Laufzeit; belegt ist nur, dass kein Test sie bemerkt.
- Die DoD; sie prüft der Verifier.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 7 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zusage im KDoc geht über die Prüfung hinaus (3×) · Freigabe läuft über ihr Ende
hinaus · null aus Java nicht behandelt · Beendigung hängt vom Zieladapter ab · Nutzung des Datenwegs nach dem Ende des
Zugriffs · Nachweis sagt mehr als beobachtet wurde · Fehlerfall im Portvertrag nicht benannt · Aufruf nicht
verlustfrei abbildbar · Negativtest fehlt für eine Zusage · Verschobener Umfang ohne Ziel in der Roadmap · Grenze des
Ports für Ströme · Nachweis ohne Bezug zum Gegenstand

## Verdikt

**Merge-blockierend:** ja, wegen F-1 bis F-9.

**Übergabe:** Findings an den Implementer, F-12 an den Planner, die Finding-Klassen in die Closure-Notiz von
`slice-005` §7. Der Report ersetzt keine Verifikation der DoD.

## Nachprüfung

**Gegenstand:** Arbeitsstand mit dem Hash `d59250b767a6…7a541ce97c0`, weiter über `ff45ce0`, berechnet vor diesem
Abschnitt. Die Befunde oben stehen im Wortlaut der Erstprüfung; Zitate daraus können im korrigierten Stand fehlen. Alle
Proben liefen in einer Kopie mit JDK 21 auf stark belasteter Maschine.

| ID | Ergebnis | Beleg am korrigierten Stand |
|---|---|---|
| F-1 | behoben | `..;`, `..;x=1`, `.. ` mit Leerzeichen und `．．` werden abgewiesen. Einige Unicode-Formen fehlen noch, siehe F-15 |
| F-2 | behoben | `AccessClock` nimmt das Spätere aus Uhr und verstrichener Zeit. Rechnet sie in der Kopie nur mit der Uhr, werden zwei Tests rot |
| F-3 | behoben | Alle Blicke auf die Uhr vor der Weiterleitung liegen in `orDeny`; der Test mit `null` aus Zeitport und Entscheidung ist grün |
| F-4 | behoben | Sperre und Trennung warten nicht mehr auf den Zieladapter, der Nachweis höchstens 2 s. Das gilt nicht, wenn viele Adapter zugleich hängen, siehe F-17 |
| F-5 | behoben | `Exchange.close` folgt auf jede Weiterleitung und löst wartende Leser, auch nach `COMPLETED`. Rest siehe F-19 |
| F-6 | behoben | `send` und `complete` ohne `respond` und `complete` nach gescheiterter Übergabe werfen und ergeben nicht `COMPLETED` |
| F-7 | behoben | Beide Schnittstellen nennen den Abbruch als Ausnahme und `null` als vollständige Anfrage |
| F-8 | behoben | Abschließendes Trennzeichen und Name ohne Wert sind darstellbar und unterscheidbar; eine genaue Route trennt `/orders` von `/orders/` |
| F-9 | behoben | `authorize` außerhalb des schützenden Blocks ist jetzt rot; beide Richtungen laufen in einem Test in eigenen Threads |
| F-10 | dokumentiert | Die Grenze steht im KDoc von `Release` und trifft zu |
| F-11 | behoben | Eine vollständige Antwort bleibt nach Ablauf `COMPLETED`; der KDoc spricht von unvollständig statt abgebrochen |
| F-12 | behoben | Die Zeile von wave-002 nennt beides, das Drift-Log die Umplanung |
| F-13 | offen | unverändert; INFO ohne erwartete Aktion |
| F-14 | behoben | `Denied` trägt Bereich, Ressource, Aktion und Ziel, nach der Authentisierung auch Principal und Mandant |

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-15 | MEDIUM | `LOOKALIKES` ist unvollständig, obwohl Kommentar und KDoc die verwechselbaren Formen zusagen. Ein Abgleich aller Unicode-Zeichen fand acht angenommene: `U+FE30` wird bei Normalisierung (NFKC) zu `..`, `U+037E` schon bei NFC zu `;`, dazu `U+FE14`, `U+FE19`, `U+2100`, `U+2101`, `U+2105`, `U+2106`. Szenario: `files/︰/admin` geht über die Route auf `files` durch, und ein normalisierendes Ziel liest `/admin`. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--schutzumfang-und-ressourcenbindung) | `open-pep-domain/…/CallRules.kt` · `private const val LOOKALIKES`; `Call.kt` · „deren verwechselbare“ | ja — `make test` mit diesen Zeichen | Zusage im KDoc geht über die Prüfung hinaus |
| F-16 | MEDIUM | Wird der Thread des Aufrufers unterbrochen, während `end` auf `close` oder `terminate` wartet, wirft `access` eine `InterruptedException`. Der Nachweis des Endes fehlt, es gibt kein `AccessResult`, und die Unterbrechung ist am Thread nicht mehr sichtbar. Szenario: Ein Server fährt herunter und unterbricht seine Threads, während ein Adapter zum Trennen 500 ms braucht. Zugesagt ist, `onEnd` laufe genau einmal. | [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis), [LH-FA-13](../../spec/lastenheft.md#lh-fa-13--fehlerverhalten-und-verfügbarkeit) | `open-pep-core/…/ForwardedAccess.kt` · `disconnect.join(ADAPTER_LIMIT)`, `}.join(ADAPTER_LIMIT)` | ja — `make test` mit Unterbrechung in `close` | Unterbrechung geht verloren |
| F-17 | MEDIUM | Wächter und Aufrufe von `terminate` und `close` teilen sich die Trägerthreads der virtuellen Threads. Unter JDK 21 hält ein Adapter, der in `synchronized` blockiert, seinen Träger fest. Probe: 20 hängende `terminate` bei 20 Prozessoren; ein unbeteiligter Zugriff war 8 s nach Ablauf weder getrennt noch beendet oder nachgewiesen. Neue Abschnitte sperrt `ExchangeGate` weiter, der laufende Strom zum Ziel bleibt aber offen. | [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung), [LH-RB-05](../../spec/lastenheft.md#lh-rb-05--plattform) | `open-pep-core/…/ForwardedAccess.kt` · „hängen nicht davon ab, dass ein Adapter“, `Thread.startVirtualThread` | ja — `make test` mit so vielen Adaptern wie Prozessoren | Beendigung hängt vom Zieladapter ab |
| F-18 | MEDIUM | Ist die Antwort vollständig und läuft die Freigabe danach ab, ruft der Wächter `terminate` nicht auf. Ein `awaitEnd`, das noch wartet, etwa auf den Rest eines Uploads zum Ziel, kehrt dann nicht zurück. In der Probe stand `Ended(COMPLETED)` im Nachweis, während `access` nach 5 s noch hing und keine Beendigung angefordert war. Der Port sagt, `awaitEnd` kehre nach `terminate` zurück; der vorhandene Test lässt den Adapter von selbst enden. | [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung) | `open-pep-core/…/ForwardedAccess.kt` · `!completed && terminate()` | ja — `make test` mit solchem Adapter | Freigabe endet ohne Beendigung am Ziel |
| F-19 | LOW | `Forwarded` sagt zu, der `Exchange` sei geschlossen. Hängt `close` oder scheitert es, kehrt `access` nach 1 s trotzdem so zurück, ohne Hinweis im Ergebnis. Was Aufrufe nach `close` tun, sagt `Exchange` nicht; ein Thread, der die Sperre eben passiert hat, kann noch einen auslösen. | `AGENTS.md` §3.7 | `open-pep-api/…/AccessResult.kt` · „und der [Exchange] ist geschlossen“; `Exchange.kt` · „löst wartende Aufrufe mit einer Ausnahme“ | ja — `make test` mit hängendem `close` | Zusage im KDoc geht über die Prüfung hinaus |
| F-20 | LOW | `terminate` kann für einen Zugriff zweimal kommen, aus Wächter und Aufruferthread zugleich. In einer Probe, in der `forward` beim Trennen zurückkehrt, geschah das bei 203 von 3000 Zugriffen. Der KDoc nennt den späten Aufruf, nicht den doppelten. | [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung) | `open-pep-core/…/ForwardedAccess.kt` · `if (isEnding()) terminate()`; `open-pep-adapter-api/…/TargetPort.kt` · „auch wenn der Zugriff schon beendet ist“ | ja — `make test` in Schleife | Wiederholung im Portvertrag nicht benannt |
| F-21 | LOW | Der KDoc von `forward` sagt, eine Ausnahme gelte als unklarer Ausgang. Wirft der Adapter nach `complete`, melden Ergebnis und Nachweis `COMPLETED`. Das passt zu `awaitEnd`, wonach allein `complete` zählt, aber nicht zu diesem Satz. | `AGENTS.md` §3.7 | `open-pep-adapter-api/…/TargetPort.kt` · „Eine Ausnahme gilt als unklarer Ausgang“ | ja — `make test` mit Ausnahme nach `complete` | Zusage im KDoc geht über die Prüfung hinaus |
| F-22 | INFO | Überträgt ein Adapter schon in `forward`, was der Port erlaubt, kennt das Hexagon noch keinen laufenden Zugriff und kann am Ende der Freigabe nur den Aufrufer trennen. Der Ausgang ist dann zutreffend `UNKNOWN`; der KDoc nennt den Nachteil nicht. Am Code geprüft. | [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung) | `open-pep-adapter-api/…/TargetPort.kt` · „die Übertragung darf in beiden laufen“ | nein | Fehlerfall im Portvertrag nicht benannt |

**Ohne neuen Befund:** In keiner Probe erreichte ein Aufruf das Ziel ohne gültige Entscheidung. `onEnd` lief nie
doppelt: Im Wettlauf zwischen Wächter und Aufruferthread gewinnt genau einer. Die Zustände in `ExchangeGate` und die
Übergabe von `clock` und `facts` an den Wächter sind am Code unauffällig, ebenso `Route`, `Attribute` und
`Evidence.Facts`. Roadmap, Eintrag in wave-001 und der Plan von `slice-006` entsprechen dem Regelwerk: zwei
Liefer-Punkte, begründete Ausschlüsse, beobachtbarer Trigger, Umplanungen im Drift-Log.

**Nicht geprüft:** echte Adapter, andere JDK-Versionen, die DoD und die Befunde V-1 bis V-6 als solche; sie prüft der
Verifier.

| Kategorie | neu |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 3 |
| INFO | 1 |

**Merge-blockierend nach der Nachprüfung:** ja, wegen F-15 bis F-18. F-1 bis F-9 sind behoben.

## Zweite Nachprüfung

**Gegenstand:** Arbeitsstand mit dem Hash `00e80f8bdd20…525e408a73`, weiter über `ff45ce0`, berechnet vor diesem
Abschnitt. Geprüft sind allein F-15 bis F-22 und die neue Fassung von `ForwardedAccess.kt`. Die Proben der ersten
Nachprüfung liefen in einer Kopie erneut.

| ID | Ergebnis | Beleg am korrigierten Stand |
|---|---|---|
| F-15 | behoben | Alle acht Zeichen stehen in `LOOKALIKES`; ein Test gleicht jeden Codepunkt mit NFC und NFKC des JDK ab und ist grün |
| F-16 | behoben | Fünf Unterbrechungen während `close` und während `terminate`: jeweils Ergebnis, Nachweis und sichtbare Unterbrechung |
| F-17 | behoben | 20 in `synchronized` hängende `terminate` bei 20 Prozessoren: der unbeteiligte Zugriff endet, auch die 20 Zugriffe sind nachgewiesen. Der Wechsel zu Plattform-Threads bringt F-23 |
| F-18 | behoben | `terminate` kommt nach Ablauf auch bei vollständiger Antwort; `access` kehrt zurück, Nachweis `COMPLETED` |
| F-19 | als Vertrag geklärt, reicht | `Forwarded` sagt nur noch zu, dass `close` aufgerufen ist. `Exchange` verlangt, dass spätere Aufrufe werfen und `close` nicht wartet; damit liegt die Pflicht beim Driving Adapter |
| F-20 | behoben | 3000 Zugriffe im Wettlauf: je genau ein `terminate` und zwei Nachweise |
| F-21 | behoben | Der KDoc begrenzt den Satz auf Ausnahmen vor `complete`; ein Test belegt den anderen Fall |
| F-22 | als Grenze dokumentiert, reicht | `forward` nennt die Grenze und die Folge, in `awaitEnd` zu übertragen. Der Ausgang ist `UNKNOWN`, es wird also nichts Falsches nachgewiesen |

### Neuer Befund

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-23 | MEDIUM | Kann das System keinen Thread mehr anlegen, scheitert `detached` mit `OutOfMemoryError`, und niemand fängt ihn. Jeder Zugriff braucht einen Wächter und am Ende bis zu zwei neue Helfer. Proben mit begrenzter Threadzahl: (a) am Ende eines vollständigen Zugriffs wirft `access`, ohne `close`, Ergebnis und Nachweis; (b) beim Ablauf stirbt der Wächter, nachdem er das Ende übernommen hat, `terminate` bleibt aus und `access` hing nach 6 s noch; (c) beim Start wirft `access` nach `Started`, ohne Weiterleitung. Szenario: Ein Pod erreicht seine Grenze für Prozesse. Adapter, die in `close` oder `terminate` hängen, halten je einen Thread fest und führen schneller dorthin. Neue Abschnitte sperrt `ExchangeGate` weiter. | [LH-FA-13](../../spec/lastenheft.md#lh-fa-13--fehlerverhalten-und-verfügbarkeit), [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--gültigkeit-entzug-und-neubewertung), [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis) | `open-pep-core/…/ForwardedAccess.kt` · `Thread.ofPlatform().daemon()`, „[onEnd] läuft genau einmal“ | ja — Lauf mit begrenzter Threadzahl | Beendigung scheitert bei erschöpften Ressourcen |

**Ohne Befund in `ForwardedAccess.kt`:** Grenze und Wiederaufnahme in `join`, die Übernahme des Endes durch genau einen
Thread, die Reihenfolge von `running` und `ending` beim späten `forward` und die Fälle von `returned`. Gewinnt der
Aufruferthread das `terminate`, meldet der Wächter `UNKNOWN`; das ist die vorsichtige Seite.

| Kategorie | neu |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Merge-blockierend nach der zweiten Nachprüfung:** ja, allein wegen F-23. F-15 bis F-22 sind erledigt.

## Dritte Nachprüfung

**Gegenstand:** Arbeitsstand mit dem Hash `d2cd99d01ffc…0c50dff71`, weiter über `ff45ce0`, berechnet vor diesem
Abschnitt. Geprüft sind allein F-23 mit seinen Änderungen und der KDoc von `ReleasedExchange.receive` (V-12). Die
Proben liefen in einer Kopie mit echter Grenze für Threads; die Tests dort waren grün.

**F-23: behoben** an allen drei Stellen.

| Stelle | Ergebnis ohne verfügbare Threads |
|---|---|
| Start des Wächters | `Denied(RESOURCES_EXHAUSTED)`, Nachweis `Started` und `Denied`, keine Weiterleitung |
| Ende eines vollständigen Zugriffs | `close`, `COMPLETED` und Nachweis |
| Ablauf der Freigabe | `close`, `terminate`, `TERMINATION_REQUESTED` und Nachweis; `access` kehrt zurück |

Die Grenze im KDoc von `ForwardedAccess` trifft zu und reicht: Blockiert `close` im eigenen Thread, bleiben `terminate`
und Nachweis aus, und `access` hing nach 6 s noch. Dafür müssen ein Adapter seinen Vertrag brechen und zugleich die
Threads fehlen; neue Abschnitte sperrt `ExchangeGate` auch dann.

**V-12:** Der Satz stimmt jetzt mit dem Ablauf überein.

### Neuer Befund

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-24 | MEDIUM | Zwischen der letzten Prüfung der Gültigkeit und `forward` liegt der Start des Wächters, und danach prüft niemand mehr. Endet die Freigabe in dieser Lücke, ruft `run` das Ziel trotzdem auf, auch wenn der Wächter das Ende schon festgestellt und den Aufrufer getrennt hat. In der Probe dauerte der Start 200 ms über den Ablauf hinaus; die Folge war `Started`, `close`, Weiterleitung, `terminate`, `Ended(UNKNOWN)`. Im Normalfall ist die Lücke sehr kurz, auf einem überlasteten Host nicht. Das Kriterium verlangt, dass dann kein Byte das Ziel erreicht. Der Fehler besteht, seit es den Wächter gibt, und fehlte in den beiden vorigen Nachprüfungen. | [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--durchsetzung-von-entscheidungen), Boundary | `open-pep-core/…/AccessRun.kt` · `access.startGuard()`; `ForwardedAccess.kt` · `running = service.targets.forward(release, gate)` | ja — `make test` mit verzögertem `startThread` | Weiterleitung nach Ablauf der Freigabe |

| Kategorie | neu |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

F-24 steht auf MEDIUM statt HIGH: Die Entscheidung war gültig und an den Aufruf gebunden, und die Überschreitung ist auf
die Dauer des Threadstarts begrenzt.

**Merge-blockierend nach der dritten Nachprüfung:** ja, allein wegen F-24.

## Vierte Nachprüfung

**Gegenstand:** Arbeitsstand mit dem Hash `19ef2a84218e…bb24bda63e1`, weiter über `ff45ce0`, berechnet vor diesem
Abschnitt. Geprüft ist allein F-24 mit seinen Änderungen; die Tests in der Kopie waren grün.

**F-24: behoben.** `begin` prüft die Gültigkeit nach dem Start des Wächters, unmittelbar vor `forward`. Stellt der
Wächter den Ablauf früher fest, beendet er nichts, und `begin` verweigert. Dass die Prüfung in `release` entfallen ist,
öffnet keine Lücke: Zwischen ihr und `begin` lag nur der Threadstart.

Probe mit 20000 Zugriffen, deren Freigabe zu wechselnden Zeitpunkten um den Start herum ablief; andere Folgen kamen
nicht vor:

| Zugriffe | Ergebnis | Exchange und Ziel | Nachweise |
|---|---|---|---|
| 3843 | `Denied(EXPIRED)` | beide unberührt | `Started`, `Denied` |
| 16157 | `Forwarded` | je einmal weitergeleitet, `terminate` und `close` | `Started`, `Ended` |

### Neuer Befund

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-25 | LOW | Fällt die Uhr genau bei der Prüfung in `begin` aus, lautet der Grund `EXPIRED` statt `TIME_UNAVAILABLE`; die entfallene Prüfung in `release` unterschied das. Verweigert wird richtig, und das Ziel bleibt unberührt, aber Ergebnis und Nachweis nennen einen Ablauf, den es nicht gab. | [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis) | `open-pep-core/…/ForwardedAccess.kt` · `release.validity.covers(clock.now()) }.getOrDefault(false)`; `AccessRun.kt` · `?: throw Denial(DenialReason.EXPIRED)` | ja — `make test` mit ausfallender Uhr nach dem Festhalten des Beginns | Verweigerung mit falschem Grund |

**Merge-blockierend nach der vierten Nachprüfung:** nein. Alle Befunde HIGH und MEDIUM sind behoben; offen sind F-25
(LOW) und F-13 (INFO).
