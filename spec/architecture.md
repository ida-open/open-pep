# Architektur — Open PEP

**Status:** Aktiv. **Letzte Änderung:** 2027-01-01.

**Rolle:** Sicht-Stratum — *keine* eigenen Anforderungen, derivativ. Regeln:
Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Architektur-Sicht.

**Hard Rule:** Diese Datei enthält *keine* Wellen, Slices, Commit-Hashes
oder Closure-Daten, **keine ADR-Bezüge** — die Sicht steht im
Stabilitäts-Rang über der ADR — und **keine Historie**: `Letzte Änderung`
oben ist ein Frische-Marker, kein Protokoll. Die zeitliche Schicht lebt in
`docs/plan/planning/in-progress/roadmap.md` und den späteren Closure-Notizen.
Baseline-Regelwerk `modul-03-spec.md` §Ziel-Form: Architektur-Sicht.

---

## 1. Komponenten-Übersicht

Regeln dieser Sektion: **Hier werden die `ARC-*` für Komponenten vergeben** —
eine Zeile je Kasten des Diagramms, damit es *eine* Stelle gibt. Die Kennung
ist eine Adresse, damit ein Slice sagen kann, welche Komponente er
berührt; sie ist **keine** Anforderung. Gezählt wird fortlaufend je Datei —
§3 setzt die Reihe fort, statt neu zu beginnen (Baseline-Regelwerk
`grundlagen-source-precedence.md` §ID-Schema als Klammer, §Vergabe).

Open PEP ist ein Framework in hexagonaler Architektur
([LH-RB-06](lastenheft.md#lh-rb-06--hexagonale-architektur)). Kern und Anwendungsschicht bilden das Hexagon. Eine
Komposition verbindet es mit Adaptern und ist lauffähig, als eigenes Programm oder als Teil der geschützten Anwendung.
Pfeile zeigen die Abhängigkeit.

```mermaid
flowchart LR
    Komposition[Komposition]
    Testkit[Testkit]
    Kontextpruefung[Kontextprüfung]
    DrivingAdapter[Driving Adapter]
    DrivenAdapter[Driven Adapter]
    subgraph Hexagon
        DrivingPorts[Driving Ports]
        Anwendung[Anwendungsschicht]
        DrivenPorts[Driven Ports]
        Kern[Kern]
    end

    DrivingAdapter --> DrivingPorts
    DrivenAdapter --> DrivenPorts
    Anwendung --> DrivingPorts
    Anwendung --> DrivenPorts
    Anwendung --> Kern
    DrivingPorts --> Kern
    DrivenPorts --> Kern
    Komposition --> DrivingAdapter
    Komposition --> DrivenAdapter
    Komposition --> Anwendung
    Testkit --> DrivingPorts
    Testkit --> DrivenPorts
    Kontextpruefung --> Kern
```

| ID | Komponente | Rolle |
|---|---|---|
| `ARC-001` | Kern | Modell und Regeln: Schutzbereich, Sicherheitskontext, Zugriff, Entscheidung, Auflage, Gültigkeit, Nachweis; ohne Ein- und Ausgabe |
| `ARC-002` | Anwendungsschicht | setzt die Driving Ports um und führt die Reihenfolge der Pflichtprüfungen; ruft nach außen nur Driven Ports |
| `ARC-003` | Driving Ports | Schnittstellen, über die Aufrufe das Hexagon erreichen |
| `ARC-004` | Driven Ports | Schnittstellen, über die das Hexagon Systeme außerhalb nutzt |
| `ARC-005` | Driving Adapter | übersetzen Protokoll oder Anwendungsframework in einen Aufruf eines Driving Ports |
| `ARC-006` | Driven Adapter | setzen einen Driven Port für ein Produkt oder Protokoll um |
| `ARC-007` | Komposition | wählt Adapter aus, verbindet sie mit dem Hexagon, startet und beendet beides |
| `ARC-008` | Testkit | Vertragsfälle je Port für mitgelieferte und fremde Adapter; simuliertes Ziel und simulierte Entscheidungsinstanz |
| `ARC-021` | Kontextprüfung | Prüfbibliothek für das Backend: prüft Herkunft, Empfänger, Aktion und einmalige Verwendung des weitergegebenen Sicherheitskontexts (LH-FA-10) |

**Referenzkompositionen** ([LH-FA-16](lastenheft.md#lh-fa-16--deployment-und-komposition)) unterscheiden sich nur in den
Adaptern, nicht im Hexagon:

| Referenzkomposition | Eingang | Weg zum Ziel |
|---|---|---|
| Sidecar | HTTP-Server im Pod der Anwendung | HTTP-Client zur Anwendung im selben Pod |
| Eigenständiger HTTP-Proxy | HTTP-Server auf eigenem Host oder in eigenem Pod | HTTP-Client zu einem oder mehreren Zielen |
| Eingebettete Integration | Filter im Aufrufweg der Anwendung | Fortsetzung des Aufrufs in derselben Anwendung |

## 2. Schichten und Constraints

Regeln dieser Sektion: Welche ADR eine Layering-Regel verbindlich macht,
deklariert die ADR aufwärts in ihrem `Schärft:`-Feld — kein ADR-Bezug in dieser
Sicht (Baseline-Regelwerk `grundlagen-referenz-richtung.md` §Referenz-Richtung (SDP)).

Eine Schicht ist eine *Gruppierung* über Komponenten, keine eigene Sache:
Fällt sie mit einer Komponente zusammen, nennt die Zeile deren `ARC-*` aus §1;
umfasst sie mehrere, bleibt die Spalte leer und die Constraint gilt für alle.

| Komponente(n) | Schicht | Verantwortlichkeit | Darf importieren | Darf NICHT importieren |
|---|---|---|---|---|
| `ARC-001` | Kern | Modell und Regeln | — | alles andere |
| `ARC-003` | Driving Ports | Vertrag nach innen | Kern | Anwendungsschicht, Driven Ports, Adapter, Komposition |
| `ARC-004` | Driven Ports | Vertrag nach außen | Kern | Anwendungsschicht, Driving Ports, Adapter, Komposition |
| `ARC-002` | Anwendungsschicht | Ablauf und Pflichtprüfungen | Kern, Driving Ports, Driven Ports | Adapter, Komposition, Produkte, Transportprotokolle |
| `ARC-005` | Driving Adapter | Übersetzung nach innen | Kern, Driving Ports | Anwendungsschicht, Driven Ports, andere Adapter, Komposition |
| `ARC-006` | Driven Adapter | Übersetzung nach außen | Kern, Driven Ports | Anwendungsschicht, Driving Ports, andere Adapter, Komposition |
| `ARC-007` | Komposition | Verbindung und Start | alles außer Testkit | Testkit |
| `ARC-008` | Testkit | Vertragsfälle | Kern, Driving Ports, Driven Ports | Adapter, Komposition |
| `ARC-021` | Kontextprüfung | Prüfung im Backend | Kern | alles andere |

Die Tabelle gilt für ausgelieferten Code. Tests von Adaptern und Kompositionen dürfen zusätzlich das Testkit einbinden,
um die Vertragsfälle nachzuweisen.

Der Modulschnitt folgt den Nutzern: Ein Adapterprojekt braucht nur die Ports und das Testkit, eine Anwendung zusätzlich
den Kern des Frameworks und die gewählten Adapter.

| Modul | Komponenten | Nutzer |
|---|---|---|
| `open-pep-domain` | `ARC-001` | alle übrigen Module |
| `open-pep-api` | `ARC-003` | Anwendung, Driving Adapter |
| `open-pep-adapter-api` | `ARC-004` | Driven Adapter |
| `open-pep-core` | `ARC-002` | Komposition |
| `open-pep-testkit` | `ARC-008` | Adapterprojekt, Betreiber einer eigenen Komposition |
| `open-pep-context-verifier` | `ARC-021` | geschützte Anwendung |
| `open-pep-bom` | — | nennt die zusammengehörigen Versionen |
| ein Modul je Adapter | `ARC-005`, `ARC-006` | Komposition |
| ein Programm je Referenzkomposition | `ARC-007` | Betrieb; bei der eingebetteten Integration ist es die Beispielanwendung |

- Protokollunabhängige Pflichtprüfungen und ihre Reihenfolge liegen allein in `ARC-002`. Protokollgebundene Prüfungen,
  etwa auf widersprüchliche Längenangaben, liegen in `ARC-005`: Der Adapter weist eine solche Nachricht ab und weist die
  Fähigkeit dazu nach. Bei der eingebetteten Integration führt der Server der Anwendung die Prüfungen aus, die vor dem
  Filter liegen; der Nachweis dafür ist Teil der Komposition. Kein Adapter entscheidet über eine Freigabe.
- `ARC-009` ist protokollneutral: Der Port kennt Ressource, Aktion, Nachweise, Kontext und die Fähigkeiten des Adapters,
  keine Begriffe eines Protokolls. Eine Komposition bindet einen oder mehrere Driving Adapter daran.
- Adaptercode ist vertrauenswürdiger Bestandteil der Komposition und wird nicht isoliert. Das Hexagon schützt vor einer
  vergessenen Prüfung, nicht vor bösartigem Code im selben Prozess.
- Kern, Ports und Anwendungsschicht hängen nicht vom BLF ab; seine Schnittstellen kennen nur die Adapter des
  BLF-Profils. Diese verwenden vom BLF allein die veröffentlichten Schnittstellen in `blf-api`. Dessen Umsetzungen,
  darunter `blf-policy` und `blf-decision`, sind in jedem Modul von Open PEP ausgeschlossen; sie laufen beim BLF.
- Fehlt einer Komposition der Adapter für einen Port, den ein Schutzprofil braucht, ist dieses Profil nicht bereit.

## 3. Externe Abhängigkeiten

Regeln dieser Sektion: Auch die Schnittstelle zu einem externen System trägt
eine `ARC-*` — die Kennung benennt den *Berührungspunkt*, nicht das fremde
System (Baseline-Regelwerk `grundlagen-source-precedence.md` §ID-Schema als Klammer).

**Driving Ports** — außen ruft Open PEP:

| ID | Port | System | Rolle | Substituierbarkeit |
|---|---|---|---|---|
| `ARC-009` | Zugriff | Aufrufer der geschützten Anwendung | Zugriff prüfen und durchsetzen (LH-FA-01, LH-FA-07) | je Protokoll ein Adapter, mehrere nebeneinander: HTTP/1.1 und HTTP/2, gRPC, Filter in der Anwendung |
| `ARC-010` | Mitteilung | BLF | Invalidierung, Beendigung und Bestandsanfrage annehmen (LH-FA-12, LH-FA-18) | nur im BLF-Profil |
| `ARC-011` | Verwaltung | Betreiber | Schutzkonfiguration übernehmen und zurücknehmen, gemeldete Umgehungswege annehmen (LH-FA-09, LH-FA-14, LH-FA-21) | je Komposition |
| `ARC-012` | Betriebszustand | Plattform, Betreiber | Schutzbereitschaft je Profil und Diagnose (LH-FA-18, LH-FA-21) | je Komposition |
| `ARC-023` | Entzugssignal | externe Entscheidungsinstanz, übrige Replikate | Entzug annehmen, auch von einem anderen Replikat verteilt (LH-FA-12) | optional; nur im Profil mit externer Entscheidung |
| `ARC-024` | Nachweiszugang | Prüfer, Betreiber | Nachweise berechtigt und protokolliert lesen, auf Veränderung prüfen, befristet von der Löschung ausnehmen (LH-FA-15, LH-QA-04) | je Komposition |

**Driven Ports** — Open PEP ruft nach außen:

| ID | Port | System | Rolle | Substituierbarkeit |
|---|---|---|---|---|
| `ARC-013` | Vertrauensanker | Identity Provider | Prüfschlüssel und Ausstellerangaben beziehen (LH-FA-02) | jeder Provider mit signierten Tokens |
| `ARC-014` | Entscheidung | lokale oder externe Entscheidungsinstanz | gebundene Entscheidung einholen (LH-FA-04, LH-FA-05, LH-FA-06) | je Schutzprofil, kein Rückfall |
| `ARC-015` | Zugriffslebenszyklus | BLF | Eröffnung, Stand und Berichte (LH-FA-06, LH-FA-07, LH-FA-15) | nur im BLF-Profil |
| `ARC-016` | Ziel | geschützte Anwendung | freigegebenen Zugriff weiterleiten und beenden (LH-FA-07, LH-FA-10, LH-FA-22) | HTTP-Client oder Fortsetzung in der Anwendung |
| `ARC-017` | Auflage | ausführendes System einer Auflage | Auflage ausführen, Fähigkeit und Ergebnis nachweisen (LH-FA-08) | je Auflagentyp |
| `ARC-018` | Nachweis | Nachweisablage | Beginn, Ergebnis und Lücken dauerhaft festhalten und zur Prüfung und nach Wiederanlauf lesen; in der selbst verwalteten Ablage auch fristgerecht löschen (LH-FA-15, LH-QA-04) | selbst verwaltete oder jede andere dauerhafte Ablage |
| `ARC-019` | Konfiguration und Geheimnisse | Konfigurations- und Secret-Quelle | freigegebene Stände und Schlüsselmaterial lesen (LH-FA-14, LH-FA-16) | Datei oder Dienst der Plattform |
| `ARC-020` | Zeit | Zeitquelle des Hosts | Gültigkeit und Fristen bestimmen (LH-FA-12) | im Testkit steuerbar |
| `ARC-022` | Aufrufwegprüfung | Prüfstelle außerhalb des erlaubten Aufrufwegs | dokumentierte Aufrufwege wiederkehrend prüfen (LH-FA-09) | je Plattform |
| `ARC-025` | Signalverteilung | übrige Replikate | Entzugssignale an alle Replikate verteilen und deren Erreichbarkeit prüfen (LH-FA-12) | je Plattform; nur mit angebundenen Entzugssignalen |

**Schnittstelle der Kontextprüfung** — die Prüfbibliothek (`ARC-021`) ruft sie im Backend auf, nicht das Hexagon:

| ID | Schnittstelle | System | Rolle | Substituierbarkeit |
|---|---|---|---|---|
| `ARC-026` | Verwendete Kontexte | Speicher des Backends | Kennungen angenommener Kontexte unteilbar prüfen und merken (LH-FA-10) | im Prozess bei einer Instanz, gemeinsam bei mehreren |

## 4. Sequenz-Diagramme

### Use-Case: LH-FA-07 — Durchsetzung von Entscheidungen

```mermaid
sequenceDiagram
    participant A as Driving Adapter
    participant H as Anwendungsschicht
    participant V as Vertrauensanker
    participant E as Entscheidung
    participant L as Zugriffslebenszyklus
    participant N as Nachweis
    participant Z as Ziel
    A->>H: Zugriff mit Anfrage und Token
    H->>H: Schutzbereich zuordnen (LH-FA-01)
    H->>V: Prüfschlüssel
    V-->>H: Schlüssel
    H->>H: Token prüfen, Sicherheitskontext bilden (LH-FA-02, LH-FA-03)
    H->>E: gebundene Entscheidungsanfrage (LH-FA-05)
    E-->>H: Erlaubnis
    H->>N: Beginn festhalten (LH-FA-15)
    opt BLF-Profil
        H->>L: Zugriff eröffnen
        L-->>H: eröffnet
    end
    H->>H: Gültigkeit unmittelbar vor Weiterleitung prüfen (LH-FA-12)
    H->>Z: freigegebenen Zugriff weiterleiten
    Z-->>H: Antwort
    H->>N: Ergebnis festhalten
    opt BLF-Profil
        H->>L: ordentliches Ende melden
    end
    H-->>A: Antwort
```

Vorbedingungen einer bedingten Entscheidung werden vor dem Festhalten des Beginns über den Port Auflage erfüllt und
nachgewiesen (LH-FA-08). Jeder andere Ausgang eines Schritts endet ohne Weiterleitung; ist der Zugriff beim BLF schon
eröffnet, wird auch dann sein Ende gemeldet.

### Use-Case: LH-FA-12 — Beendigung eines laufenden Zugriffs im BLF-Profil

```mermaid
sequenceDiagram
    participant A as Driving Adapter
    participant H as Anwendungsschicht
    participant Z as Ziel
    participant L as Zugriffslebenszyklus
    A->>H: Mitteilung zur Beendigung
    H->>H: Wiederholung und Reihenfolge prüfen
    H->>Z: Zugriff beenden
    H->>L: Bestätigung berichten
    H->>H: Ende der Nutzung nachweisen
    H->>L: verifizierte Beendigung und verbleibende Exposition berichten
```

Bleibt der Nachweis aus, berichtet Open PEP keine verifizierte Beendigung. Vorgänge, die das Ziel schon ausführt, belegt
das Ende der Nutzung nicht; sie erscheinen als verbleibende Exposition.

## 5. Fehlermodelle und Resilienz

| Fehlerquelle | Behandlung-Schicht | Logging |
|---|---|---|
| Zugriff keinem Schutzbereich zuordenbar | `ARC-002`: verweigern | Verweigerung mit Grund |
| Nachricht mehrdeutig oder über einer Grenze | `ARC-005`: abweisen, bevor der Kern sie sieht | Abweisung mit Grund |
| Vertrauensanker, Entscheidung oder Eröffnung nicht erreichbar | `ARC-002`: verweigern, kein anderes Profil | Verweigerung mit betroffenem Port |
| Nachweisablage nicht verfügbar | `ARC-002`: keine neuen nachweispflichtigen Zugriffe | Nachweislücke |
| Ziel antwortet nicht | `ARC-002`: Ausgang unklar, keine ungesicherte Wiederholung | unklarer Ausgang |
| Aufrufweg offen oder Prüfergebnis bleibt aus | `ARC-002`: betroffene Freigaben sperren | Umgehungsweg oder fehlendes Prüfergebnis |
| Konfigurationsquelle länger als zulässig nicht erreichbar | `ARC-002`: verweigern | Alter des Stands |
| Replikat von der Signalverteilung getrennt | `ARC-002`: im Profil mit externer Entscheidung nichts neu freigeben, laufende Zugriffe beenden | getrenntes Replikat, offene Exposition |
| Schutzkonfiguration fehlt oder ist ungültig | `ARC-002`: Profil nicht bereit | Bereitschaftsmeldung je Profil |

## 6. Vertrauensgrenzen und Datenflüsse

Regeln dieser Sektion: Eine Vertrauensgrenze liegt dort, wo Daten oder Steuerung
von außen nach innen kreuzen. Sie sitzt an einer Schnittstelle und trägt deren
`ARC-*` aus §1 oder §3 — **keine neuen Kennungen**; ein Datenfluss ohne eigene
Schnittstelle steht bei den `ARC-*` seiner Endpunkte. **Keine Bedrohungen, kein
Minderungsstand**: Ihr Ausgang steht als `LH-*` mit Prüfung, als ADR oder als
Slice in `open/` (Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze,
Ausgang; `modul-03-spec.md` §Ziel-Form: Architektur-Sicht).

| Grenze | Außen | Innen | Was kreuzt |
|---|---|---|---|
| `ARC-009` | beliebiger Aufrufer | Driving Adapter | Anfrage, Token, ungeprüfte Header |
| `ARC-010` | BLF | Driving Adapter | Mitteilung, Bestandsanfrage |
| `ARC-011` | Betreiber | Driving Adapter | Schutzkonfiguration, Aktivierung, Rücknahme, gemeldete Umgehungswege |
| `ARC-012` | Plattform, Betreiber | Driving Adapter | Bereitschaft und Diagnose ohne Geheimnisse |
| `ARC-013` | Identity Provider | Driven Adapter | Prüfschlüssel, Ausstellerangaben |
| `ARC-014` | Entscheidungsinstanz | Driven Adapter | gebundene Anfrage, Entscheidung, Auflagen |
| `ARC-015` | BLF | Driven Adapter | Eröffnung, Zugriffszustand, Berichte |
| `ARC-016` | geschützte Anwendung | Driven Adapter | freigegebene Anfrage, Sicherheitskontext, Antwort |
| `ARC-017` | ausführendes System einer Auflage | Driven Adapter | Auftrag, Ergebnis |
| `ARC-018` | Nachweisablage | Driven Adapter | Kennungen, Zustände, Prüfwerte |
| `ARC-019` | Konfigurations- und Secret-Quelle | Driven Adapter | Konfigurationsstand, Schlüsselmaterial |
| `ARC-022` | Prüfstelle | Driven Adapter | Ergebnis je Aufrufweg |
| `ARC-023` | Entscheidungsinstanz, übrige Replikate | Driving Adapter | Entzugssignal |
| `ARC-024` | Prüfer, Betreiber | Driving Adapter | Abruf, Nachweise, Prüfergebnis, Ausnahme von der Löschung |
| `ARC-025` | übrige Replikate | Driven Adapter | Entzugssignal, Bestätigung, Erreichbarkeit |
| `ARC-026` | Speicher des Backends | Kontextprüfung | Kennung und Gültigkeitsende verwendeter Kontexte |

Bei der eingebetteten Integration liegen `ARC-009` und `ARC-016` im selben Prozess wie die geschützte Anwendung; die
Anwendung gehört dort zum Vertrauensbereich.
