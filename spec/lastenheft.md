# Lastenheft — Open PEP

**Version:** 1.1.0

**Status:** Draft

**Auftraggeber:** pt9912, **Autor:** Projektentwurf (ChatGPT), **Datum:** 2027-01-01.

---

## 1. Zweck und Geltungsbereich

Open PEP ist ein quelloffenes, einbettbares und fachdomänenunabhängiges Framework der Identity Driven Architecture
(IDA), mit dem Zugriffsentscheidungen für geschützte Anwendungen technisch durchgesetzt werden. Betreiber sollen
bestehende Identity Provider und IAM-/IGA-Systeme nutzen können, ohne in jeder Anwendung eine eigene
Identitätsverwaltung oder generische Zugriffskontrolle entwickeln zu müssen. Das Framework unterstützt tokenbasierte
Autorisierung sowie austauschbare lokale und externe Entscheidungsinstanzen.

Open PEP umfasst die Prüfung von Sicherheitsnachweisen, die Bildung eines vertrauenswürdigen Aufrufkontexts, die
Zuordnung von Zugriffen zu Ressourcen und Aktionen, die Einholung und Durchsetzung von Entscheidungen und Auflagen sowie
den Nachweis der Durchsetzung. Es ist als eigenständig veröffentlichbares Projekt vorgesehen. Der erste
Einsatzschwerpunkt ist HTTP-basierter Zugriff auf Web-Anwendungen und APIs, insbesondere in Kubernetes. Die fachliche
Verantwortung für Geschäftsregeln und transaktionale Invarianten verbleibt bei der geschützten Anwendung. Eine Freigabe
durch Open PEP ersetzt keine dort erforderliche zusätzliche Prüfung.

Das Framework besteht aus Kern, Anwendungsschicht, Ports, Adaptern, einem Testkit und einer Prüfbibliothek für Backends
und wird als Bibliotheken geliefert. Erst eine Komposition, die Adapter auswählt und mit dem Kern verbindet, ist
lauffähig: als eigenes Programm oder, bei der eingebetteten Integration, als Teil der geschützten Anwendung. Die
Referenzkomposition der eingebetteten Integration enthält dafür eine Beispielanwendung. Das Projekt liefert
Referenzkompositionen mit; an ihnen wird die Abnahme nachgewiesen. Soweit dieses Lastenheft Laufzeitverhalten von Open
PEP fordert, ist eine Komposition gemeint; ohne gültige Schutzkonfiguration gibt sie keinen geschützten Zugriff frei.
Wer eine Komposition bildet, wählt ihre Adapter selbst, auch das Protokoll, über das Aufrufe eingehen. Mehrere solcher
Adapter können nebeneinander bestehen. Für eine eigene Komposition weist deren Betreiber die anwendbaren Pflichtfälle
mit dem Testkit nach; die Abnahme der Referenzkompositionen überträgt sich nicht auf sie.

Das Projekt liefert Adapter für HTTP, einen Filter für die eingebettete Integration, je einen Adapter für die lokale und
für eine externe Entscheidungsinstanz sowie die übrigen Adapter, die seine Referenzkompositionen brauchen, etwa für
Schlüsselquelle und Konfiguration. Zum Lieferumfang gehören auch das Testkit, eine Prüfbibliothek, mit der ein Backend
den weitergegebenen Sicherheitskontext prüft, und eine einfache selbst verwaltete Nachweisablage, die jede
Referenzkomposition verwenden kann und an der Aufbewahrung, Löschung und Leseprotokoll abgenommen werden. Eine eigene
Ablage für Betriebslogs gehört nicht dazu. Der Adapter für den BLF ist Bestandteil des BLF-Profils und wird mit dessen
Abnahme geschuldet. Produktspezifische Adapter können in unabhängigen Repositories entstehen; die Veröffentlichung des
Frameworks setzt keinen von ihnen voraus. Unterstützte Produktversionen und reale Integrationsnachweise liegen beim
jeweiligen Adapterprojekt.

Open PEP kennt drei Schutzprofile: das Tokenprofil, das Profil mit externer Entscheidung und das BLF-Profil. Das
Tokenprofil ist Pflichtprofil.

Abgenommen wird je Paar aus Schutzprofil und Referenzkomposition. Ein Paar ist abgenommen, wenn alle darauf anwendbaren
Pflichtfälle bestehen und die Anforderungen LH-QA-* und LH-RB-* erfüllt sind, soweit sie dieses Paar betreffen. Das
Tokenprofil muss in allen drei Referenzkompositionen abgenommen sein, das Profil mit externer Entscheidung und das
BLF-Profil jeweils in mindestens einer, um als Schutzprofil abgenommen zu sein. Nur abgenommene Paare darf das Projekt
als unterstützt ausweisen. Open PEP ist als Ganzes abgenommen, wenn das Tokenprofil abgenommen ist, LH-FA-24 erfüllt ist
und alle Anforderungen LH-QA-* und LH-RB-* erfüllt sind, soweit sie nicht allein ein anderes Schutzprofil betreffen.
Welche Pflichtfälle auf ein Schutzprofil oder eine Referenzkomposition nicht anwendbar sind, gibt der Auftraggeber mit
Begründung frei. Für eine eigene Komposition entscheidet das deren Betreiber und begründet es in seinem Nachweis.

Die BLF-Integration ist ein eigenes Schutzprofil. Maßgeblich ist der von Open IAM veröffentlichte Vertrag des BLF für
Enforcement Points; die Verantwortungsabgrenzung steht in LH-FA-19. Konkrete Signaturen und kompatible Versionen sind
vor der Abnahme dieses Profils verbindlich festzulegen. Open PEP ist auch ohne das BLF-Profil abnahmefähig; LH-FA-06,
LH-RB-02 und die auf das BLF-Profil bezogenen Teile der übrigen Anforderungen sind allein für die Abnahme dieses Profils
maßgeblich.

## 2. Stakeholder

| Stakeholder               | Rolle                   | Erwartung                                                                       |
| ------------------------- | ----------------------- | ------------------------------------------------------------------------------- |
| Anwendungsverantwortliche | Ressourcenverantwortung | Nachweisbar abgesicherte Zugriffe ohne parallele Benutzerverwaltung             |
| Entwickler                | Integration             | Einheitlicher Sicherheitsvertrag und geringe Kopplung an IAM-Produkte           |
| Plattformbetreiber        | Betrieb                 | Reproduzierbare, bei Ausfall sicher verweigernde Integration in Kubernetes und andere Umgebungen |
| IAM-/IGA-Verantwortliche  | Governance              | Zentral verantwortete Berechtigungen bleiben maßgeblich                         |
| Security Officer          | Sicherheitsaufsicht     | Nicht umgehbare Durchsetzung, sicherer Entzug und nachvollziehbare Fehler       |
| Auditoren                 | Kontrolle               | Nachweise über Entscheidung und tatsächliche Durchsetzung                       |
| Auftraggeber | Abnahme | Prüfbarer Vertrag; gibt das Lastenheft frei und erklärt es für `Accepted` |
| Benutzer und Workloads    | Aufrufer                | Berechenbarer Zugriff im genehmigten Umfang                                     |

## 3. Funktionale Anforderungen

Die Kennungen folgen dem Schema `LH-FA-NN`. Jede Anforderung besitzt Happy Path, Boundary, Negative und Out-of-Scope.
Zurückgezogene Anforderungen behalten ihre Kennung.

### LH-FA-01 — Schutzumfang und Ressourcenbindung

**Beschreibung:** Open PEP muss geschützte Ressourcen, Aktionen und Aufrufwege eindeutig einem Schutzbereich zuordnen.
Nicht zuordenbare Aufrufe werden verweigert; öffentliche Endpunkte bedürfen einer ausdrücklichen Festlegung. Die
Zuordnung muss auch Host, Ziel, Methode, Pfad, Kodierung und sicherheitsrelevante Umschreibungen berücksichtigen.
Öffentliche Routen dürfen keinen Zugriff auf geschützte Zieloperationen eröffnen. Die Zuordnung muss vor jeder
Weiterleitung eindeutig sein; bei Überschneidungen zwischen öffentlichen und geschützten Routen gilt keine öffentliche
Freigabe. Die Zielanwendung muss die vereinbarte Ressourceninterpretation nachweislich einhalten.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Registrierter Pfad und Methode. Wenn: ein passender Request eingeht. Dann: genau eine
  Ressourcenaktion wird ermittelt und autorisiert.
- **Boundary:** Gegeben: ein Pfad, den keine Route erfasst. Wenn: ein Request darauf eingeht. Dann: keine Weiterleitung
  erfolgt; eine öffentliche Route gilt nur für die Pfade, die sie ausdrücklich festlegt.
- **Negative:** Gegeben: ein Pfad mit mehrdeutiger Kodierung. Wenn: Proxy und Ziel interpretieren einen kodierten Pfad
  unterschiedlich. Dann: der Request wird vor Weiterleitung abgewiesen.

**Out-of-Scope:** Fachliches Ressourcenmodell der Zielanwendung.

---

### LH-FA-02 — Providerneutrale Authentisierung

**Beschreibung:** Open PEP muss OIDC-Access-Tokens anhand freigegebener Vertrauensanker, Aussteller, Zielgruppe,
Signatur, Gültigkeit und zulässiger Token-Art prüfen. ID-Tokens sind keine Access-Tokens. Zulässige Algorithmen,
Token-Art, zeitliche Grenzen und Schlüsselherkunft sind je Profil festzulegen. Unbekannte oder nicht mehr
vertrauenswürdige Schlüssel dürfen nicht akzeptiert werden. Die Authentisierung allein ist keine Autorisierung. Pflicht
ist die Unterstützung signierter JWT-Access-Tokens. Ein Token ohne erforderliche Claims, mit unzulässiger maximaler
Lebensdauer oder mit nicht vertrauenswürdigem Zeitbezug wird abgewiesen. Schlüsselwechsel und Ausfall der
Schlüsselquelle dürfen nur innerhalb ausdrücklich begrenzter Vertrauensgültigkeit überbrückt werden. Andere Tokenformate
sind nur mit eigenen nachgewiesenen Pflichtfällen zulässig.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein gültiges Access Token für die API. Wenn: die Authentisierung erfolgt. Dann: der Principal
  wird ermittelt, ohne bereits Zugriff zu gewähren.
- **Boundary:** Gegeben: zwei Schlüssel eines Ausstellers, von denen einer zurückgezogen ist. Wenn: ein Schlüsselwechsel
  erfolgt. Dann: nur weiterhin vertrauenswürdige Schlüssel werden akzeptiert.
- **Negative:** Gegeben: ein Token, das den Schlüssel eines freigegebenen Ausstellers nennt. Wenn: seine Signatur nicht
  zu Inhalt und Schlüssel passt oder fehlt. Dann: es wird abgewiesen.
- **Negative:** Gegeben: ein korrekt signiertes Token. Wenn: sein Aussteller nicht freigegeben oder sein Algorithmus
  nicht zugelassen ist. Dann: es wird abgewiesen.
- **Negative:** Gegeben: ein Token eines freigegebenen Ausstellers. Wenn: ein erforderlicher Claim fehlt, die
  Lebensdauer die zulässige Grenze überschreitet oder der Zeitbezug nicht vertrauenswürdig ist. Dann: es wird
  abgewiesen.
- **Negative:** Gegeben: eine geschützte Ressource. Wenn: ein ID-Token, abgelaufenes Token oder falsche Audience
  vorliegt. Dann: keine geschützte Weiterleitung erfolgt.

**Out-of-Scope:** Login, MFA-Durchführung und Token-Ausstellung.

---

### LH-FA-03 — Vertrauenswürdiger Sicherheitskontext

**Beschreibung:** Open PEP muss Subjekt, Aussteller, Mandant, Berechtigungen und relevante Nachweise aus
vertrauenswürdigen Quellen ableiten. Clientseitige Identitätsheader dürfen keine Rechte begründen. Ein Mandant aus Pfad,
Header oder Host ist lediglich eine Auswahl und muss gegen den authentisierten Kontext geprüft werden. Delegation und
technische Aufrufer dürfen nicht als menschliche Identität ausgegeben werden.

Im BLF-Profil sind der authentisierte technische PEP-Principal, das fachliche Subjekt und ein gegebenenfalls handelnder
Principal getrennt zu führen. Die Subjektbindung und eine Stellvertretung müssen dem BLF-Vertrag entsprechen; ein
Token-Claim allein begründet keine Stellvertretung. Der PEP übermittelt nur deklarierte, typgerechte Kontextfelder und
die tatsächliche Gültigkeitsgrenze des Subjektnachweises.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein validierter Principal mit Mandantenbindung. Wenn: der Kontext gebildet wird. Dann:
  Aussteller, Kennung und Mandant sind eindeutig gebunden.
- **Boundary:** Gegeben: zwei freigegebene Aussteller. Wenn: zwei Aussteller dieselbe Kennung verwenden. Dann: entstehen
  zwei verschiedene Principals.
- **Negative:** Gegeben: ein Request mit gültigem Token. Wenn: ein Client fremde Identitätsheader oder einen
  widersprüchlichen Mandanten liefert. Dann: Header begründen keine Rechte; der Mandantenkonflikt führt zur
  Verweigerung.

**Out-of-Scope:** Identitätskorrelation und Benutzerlebenszyklus.

---

### LH-FA-04 — Tokenbasierte Autorisierung

**Beschreibung:** Open PEP muss freigegebene Zuordnungen zwischen Token-Claims und Ressourcenaktionen auswerten können,
ohne eine Laufzeitabfrage beim IAM-/IGA-System vorauszusetzen. Fehlende Rechte führen zur Verweigerung.
Claim-Zuordnungen sind nach Aussteller, Audience, Claim-Typ und gegebenenfalls Client eindeutig begrenzt. Unbekannte
oder widersprüchliche Zuordnungen begründen keine Erlaubnis. Das Profil muss seine begrenzte Aktualität ausdrücklich
ausweisen.

Das Tokenprofil ist ein eigenständiges, ausdrücklich freigegebenes Schutzprofil und keine Ersatzimplementierung des BLF.
Eine für das BLF-Profil erforderliche Entscheidung darf nicht durch eine Tokenrolle ersetzt werden.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: eine freigegebene Claim-Zuordnung und passende Rolle. Wenn: ein Request eingeht. Dann: die
  konfigurierte Aktion wird erlaubt.
- **Boundary:** Gegeben: eine Claim-Zuordnung für genau einen Client. Wenn: die gleichnamige Rolle zu einem anderen
  Client gehört. Dann: entsteht daraus keine Erlaubnis.
- **Negative:** Gegeben: ein gültiges Token. Wenn: die erforderliche Rolle fehlt. Dann: der Zugriff wird verweigert.

**Out-of-Scope:** Vergabe oder Genehmigung der Rollen.

---

### LH-FA-05 — Austauschbare Entscheidungsinstanzen

**Beschreibung:** Open PEP muss lokale und externe PDPs über einen einheitlichen Entscheidungsvertrag anbinden können.
Anfrage und Ergebnis müssen an Subjekt, Ressource, Aktion und Kontext gebunden sein. Die Auswahl der
Entscheidungsinstanz ist Teil der freigegebenen Schutzkonfiguration; ein Fehler darf keinen Wechsel auf eine schwächere
Instanz auslösen. Antworten müssen hinsichtlich Herkunft, Integrität, Gültigkeit und Anfragebindung prüfbar sein. Eine
Entscheidung darf nicht über ihren Geltungsbereich oder ihre Gültigkeit hinaus wiederverwendet werden.
Zwischenspeicherung ist nur bei nachgewiesener Vertragskonformität einschließlich Invalidierung zulässig; im Profil mit
externer Entscheidung wird jeder Zugriff neu entschieden.

Die einheitliche lokale Abstraktion darf die profilabhängigen Lebenszykluspflichten nicht auf Allow/Deny reduzieren.
Simulationen, Erklärungen und bloße Entscheidungskennungen sind keine ausführbaren Erlaubnisse. Kennungen und Prüfwerte
einer BLF-Entscheidung sind kein Berechtigungsnachweis; die verbindliche Prüfung erfolgt durch den BLF.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein vertrauenswürdiger PDP. Wenn: eine gebundene Erlaubnis zurückkommt. Dann: nur die
  zugehörige Anfrage kann freigegeben werden.
- **Boundary:** Gegeben: eine Schutzkonfiguration mit festgelegter Entscheidungsinstanz. Wenn: ein PDP gewechselt wird.
  Dann: die Aktivierung erfordert bestandene Vertragsfälle.
- **Negative:** Gegeben: eine offene Entscheidungsanfrage. Wenn: eine Antwort zu einer anderen Ressource oder Anfrage
  zurückkommt. Dann: sie wird verworfen und der Zugriff verweigert.

**Out-of-Scope:** Implementierung einer eigenen allgemeinen Policy Engine.

---

### LH-FA-06 — BLF-Integration

**Beschreibung:** Open PEP muss die fachdomänenunabhängige Zugriffsentscheidung des BLF unter Wahrung ihres Vertrags
nutzen können, einschließlich Registrierung und Bindung des Enforcement Points. Die BLF-Integration muss insbesondere
die Entscheidungstypen, Vorbedingungen, Gültigkeit, registrierte Fähigkeiten, Zugriffseröffnung, Berichte und
Invalidierung nach dem jeweils kompatiblen Vertrag unterstützen. Wie der BLF Bindung, Reihenfolge und Wiederanlauf
technisch ausdrückt, bestimmt allein dieser Vertrag; das Lastenheft nennt die Schutzziele. Open PEP ersetzt weder den
BLF-PDP noch dessen Trust- oder Provisionierungslogik. Die Konformität ist gegen eine konkret verfügbare Vertragsversion
nachzuweisen. Fehlende BLF-Funktionen sperren das BLF-Profil, nicht die anderen Schutzprofile. Die Integration darf
keine schwächere Ersatzsemantik für verpflichtende BLF-Auflagen anbieten.

Der BLF bleibt führend für Entscheidungsmodell, Auswertung, Quellenbindung, Sicherheitsinformationen,
Gültigkeitsberechnung, Invalidierung, Schutzoperationen, Restore-Sperre und Entscheidungssätze. Open PEP verantwortet
die tatsächliche Durchsetzung und liefert die dafür erforderlichen Nachweise. Es nutzt die vertraglichen Schnittstellen
für Entscheidung, Durchsetzung, Benachrichtigung und Bestandsabfrage. Registrierung und Freigabe erfolgen über den BLF;
Open PEP darf sich keine Fähigkeiten selbst genehmigen. Der Nachweis bindet Produkt, Version, Protokoll und
Konfiguration. Die technische Identität und der Verwaltungsbereich müssen je Mandant der freigegebenen Registrierung
entsprechen. Replikate müssen eindeutig zugeordnet sein und dürfen keine Zugriffskennung doppelt vergeben.

Läuft der BLF außerhalb des Prozesses von Open PEP, weisen sich beide Seiten über TLS gegenseitig aus, und keine
Zwischenstation darf die Verbindung entschlüsseln. Angaben zur Identität, die eine Zwischenstation weiterreicht, etwa
ein Zertifikat in einem Header, sind kein Nachweis. Kommt die Verbindung so nicht zustande, gilt der BLF als nicht
erreichbar. Beendet das Netz eines Betreibers TLS zwischen beiden Seiten, ist das BLF-Profil dort nur in einer
Komposition nutzbar, die den BLF im selben Prozess enthält. Bedient ein Replikat mehrere Mandanten, verwendet es
gegenüber dem entfernten BLF je Mandant eine eigene technische Identität und eine eigene Verbindung; der Zustand oder
Ausfall der einen darf keinen anderen Mandanten betreffen. Beides nennt die
Betriebsdokumentation als Voraussetzung, auch dass die Zahl der Verbindungen mit Mandanten mal Replikaten wächst.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein freigegebener PEP mit kompatiblem BLF-Vertrag. Wenn: ein Zugriff angefordert wird. Dann:
  Entscheidung und Zugriffseröffnung erfolgen über die zuständigen Schnittstellen; der PEP meldet die Wirkung.
- **Boundary:** Gegeben: eine neue Adapterversion mit geänderten Fähigkeiten. Wenn: sie noch nicht freigegeben ist.
  Dann: keine Freigabe mit diesen Fähigkeiten.
- **Boundary:** Gegeben: mehrere Replikate, auch nach einem Neustart. Wenn: sie gleichzeitig Zugriffe eröffnen. Dann:
  keine Zugriffskennung wird zweimal vergeben.
- **Boundary:** Gegeben: ein Replikat mit zwei Mandanten und entferntem BLF. Wenn: die Verbindung des einen ausfällt.
  Dann: dessen neue Zugriffe werden verweigert; die des anderen laufen unverändert weiter.
- **Negative:** Gegeben: ein gesperrter PEP oder fremder Mandant. Wenn: eine Entscheidung angefordert wird. Dann: kein
  Zugriff wird eröffnet.
- **Negative:** Gegeben: eine Zwischenstation, die TLS zwischen Open PEP und BLF beendet und die Identität des PEP in
  einem Header weiterreicht. Wenn: ein Zugriff angefordert wird. Dann: keine Verbindung zum BLF gilt als hergestellt,
  und kein Zugriff wird eröffnet.

**Out-of-Scope:** Neuimplementierung der BLF-Entscheidungslogik.

---

### LH-FA-07 — Durchsetzung von Entscheidungen

**Beschreibung:** Open PEP darf eine Aktion nur nach gültiger Erlaubnis und erfüllten erforderlichen Vorbedingungen
weiterleiten. Eine Anfrage samt ihrer Antwort ist ein Zugriff; jede weitere Anfrage auf derselben Verbindung oder in
derselben Sitzung ist ein neuer Zugriff mit eigener Entscheidung. Eine WebSocket-Verbindung oder ein gRPC-Aufruf
einschließlich seines Stroms ist ein Zugriff. Verbot, unbekannte Entscheidung und fehlende Entscheidung dürfen keinen
Zugriff eröffnen. Die Entscheidung muss an den tatsächlich weitergeleiteten Aufruf einschließlich Ziel und aller
entscheidungsrelevanten Daten gebunden bleiben. Automatische Wiederholungen und Umleitungen dürfen keine zusätzliche
nicht autorisierte Ausführung bewirken. Vor dem ersten sicherheitsrelevanten Byte an das Ziel müssen alle erforderlichen
Eingaben und Vorbedingungen geprüft sein. Ist das bei Streaming nicht möglich, ist diese Aufrufart für das Profil zu
sperren. Wiederholungen mit möglicher Zustandsänderung sind nur bei nachgewiesener sicherer Wiederholung zulässig; ein
unklarer Ausgang wird nicht als Nichtausführung behandelt.

Im BLF-Profil ist vor jeder tatsächlichen Zugriffseröffnung am PEP eine erfolgreiche BLF-Eröffnung zwingend, die an
Entscheidung und Zugriff gebunden ist. Eine Erlaubnis allein reicht nicht. Ablehnung, unklarer Ausgang oder
Nichterreichbarkeit verhindern die Weiterleitung. Der vom BLF bestätigte Stand und seine Gültigkeit sind maßgeblich; die
Freigabe darf nicht für einen anderen Zugriff wiederverwendet werden. Request-Wiederholung und Idempotenz der
Entscheidungsanfrage sind von der Idempotenz der Zieloperation zu unterscheiden. Nach unklarem Ausgang einer
BLF-Eröffnung klärt Open PEP den autoritativen Stand beim BLF. Das ordentliche Ende jedes eröffneten Zugriffs meldet
Open PEP dem BLF, auch wenn der Zugriff nach der Eröffnung nicht weitergeleitet wurde.

Im BLF-Profil muss auch eine bereits committete Invalidierung ohne zugestellte Mitteilung die Eröffnung verhindern. Der
PEP darf den aktuellen Stand nicht aus einer lokalen Kopie ableiten. Simulationsergebnisse sind niemals ausführbare
Entscheidungen. Bei abweichender Bindung muss die Integration die vertragliche Abweisung erhalten bzw. eine lokale
Weiterleitung verhindern. Eine erfolgreiche BLF-Eröffnung garantiert nicht, dass eine spätere Invalidierung bereits am
Ziel wirksam ist.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: eine gebundene Erlaubnis und eine erfolgreiche BLF-Eröffnung im BLF-Profil. Wenn: der
  unveränderte Request weitergeleitet wird. Dann: nur die freigegebene Aktion erreicht das Ziel.
- **Happy Path:** Gegeben: eine gebundene Erlaubnis im Tokenprofil. Wenn: der unveränderte Request weitergeleitet wird.
  Dann: nur die freigegebene Aktion erreicht das Ziel, ohne dass ein BLF erreichbar sein muss.
- **Happy Path:** Gegeben: ein eröffneter und weitergeleiteter Zugriff im BLF-Profil. Wenn: er ordentlich endet. Dann:
  Open PEP meldet dem BLF das Ende, und der BLF führt den Zugriff als beendet.
- **Boundary:** Gegeben: eine BLF-Eröffnung mit unklarem Ausgang. Wenn: der BLF den Zugriff als eröffnet führt. Dann:
  Open PEP leitet diesen Zugriff nicht weiter und meldet das Ende des nicht genutzten Zugriffs.
- **Boundary:** Gegeben: eine Erlaubnis. Wenn: die Gültigkeit vor Weiterleitung endet oder im BLF-Profil die
  BLF-Eröffnung nicht erreichbar ist. Dann: kein sicherheitsrelevantes Byte erreicht das Ziel.
- **Negative:** Gegeben: ein weitergeleiteter Aufruf. Wenn: das Ziel mit einer Umleitung antwortet. Dann: Open PEP folgt
  ihr nicht selbsttätig; das neue Ziel erhält auf Grund der Umleitung weder Anfrage noch Token noch Sicherheitskontext.
- **Boundary:** Gegeben: eine Umleitung auf ein freigegebenes Ziel. Wenn: der Aufrufer ihr mit einer neuen Anfrage
  folgt. Dann: sie gilt als eigener Zugriff mit eigener Entscheidung.
- **Negative:** Gegeben: ein weitergeleiteter Aufruf mit möglicher Zustandsänderung und unklarem Ausgang. Wenn: keine
  sichere Wiederholung nachgewiesen ist. Dann: Open PEP wiederholt ihn nicht.
- **Negative:** Gegeben: eine Verbindung, auf der eine Anfrage bereits erlaubt wurde. Wenn: darauf eine weitere Anfrage
  ohne eigene Erlaubnis eingeht. Dann: keine Weiterleitung.
- **Negative:** Gegeben: eine Entscheidung für einen anderen Zugriff oder im BLF-Profil eine abgelehnte BLF-Eröffnung.
  Wenn: der PEP weiterleiten soll. Dann: keine Weiterleitung.

**Out-of-Scope:** Fachliche Ausführung der Zieloperation.

---

### LH-FA-08 — Verpflichtende Auflagen

**Beschreibung:** Open PEP muss verpflichtende Auflagen entsprechend ihrer Phase und nachgewiesenen Fähigkeiten
durchsetzen oder die Freigabe verweigern. Eine bedingte Entscheidung ist keine Erlaubnis. Vorbedingungen müssen vor
Freigabe erfüllt und entsprechend dem Entscheidungsvertrag bestätigt sein. Auflagen während und nach der Ausführung
müssen überwacht und ihr Ergebnis nachgewiesen werden. Eine fehlende Fähigkeit darf nicht durch eine schwächere Maßnahme
ersetzt werden. Vor Beginn müssen auch Fähigkeiten für während und nach der Ausführung fällige Pflichtauflagen belegt
sein. Scheitert eine nachgelagerte Auflage, darf die Ausführung nicht rückwirkend als verhindert gemeldet werden;
Nachweislücke und verbleibende Wirkung sind zu erfassen und nach Schutzprofil zu eskalieren.

Im BLF-Profil sind Vorbedingungen, begleitende, nachgelagerte und ereignisbezogene Auflagen getrennt zu behandeln.
Nachweise von Vorbedingungen werden dem BLF vor der Eröffnung vorgelegt; erst die Erlaubnis nach sämtlichen
Vorbedingungen und eine erfolgreiche BLF-Eröffnung erlauben die Zugriffseröffnung am PEP. Andere Nachweise werden als
Durchsetzungsbericht gemeldet. Hinweise sind keine Pflichtauflagen. Typ und Version jeder Pflichtauflage müssen durch
die freigegebene Fähigkeit gedeckt sein; begleitende und ereignisbezogene Auflagen erfordern die registrierte
Beendigungsfähigkeit. Fristverletzungen nachgelagerter Auflagen sind kein Erfolg, Verletzungen begleitender Auflagen
lösen die vertragliche Maßnahme aus. Der PEP berechnet keine eigene Auflagenkombination und schwächt keine BLF-Auflage
ab.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: eine bedingte Entscheidung mit Vorbedingung im BLF-Profil. Wenn: der BLF alle Vorbedingungen
  bestätigt und die BLF-Eröffnung gelingt. Dann: der Zugriff wird eröffnet.
- **Happy Path:** Gegeben: eine Entscheidung ohne BLF mit einer Vorbedingung, für die eine Fähigkeit nachgewiesen ist.
  Wenn: die Vorbedingung vor der Weiterleitung erfüllt wird. Dann: der Zugriff wird freigegeben und die Erfüllung
  nachgewiesen.
- **Boundary:** Gegeben: eine nachgelagerte Auflage mit Frist. Wenn: der Nachweis ausbleibt. Dann: Verletzung statt
  Erfolg wird gemeldet.
- **Negative:** Gegeben: eine begleitende Auflage ohne freigegebene Beendigungsfähigkeit. Wenn: der Zugriff angefordert
  wird. Dann: keine Eröffnung.

**Out-of-Scope:** Eigene MFA- oder Session-Recording-Infrastruktur.

---

### LH-FA-09 — Nichtumgehbarkeit

**Beschreibung:** Open PEP muss für jeden beanspruchten Schutzumfang nachweisen können, dass kein nicht autorisierter
alternativer Aufrufweg zum Ziel besteht. Ist dies nicht nachweisbar, darf der Schutz nicht als wirksam gemeldet werden.
Der Schutzanspruch gilt für ein dokumentiertes Bedrohungsmodell mit benannten Vertrauensgrenzen und
Verantwortlichkeiten. Insbesondere sind alternative Ports, direkte Pod-Zugriffe, lokale Aufrufer im gemeinsamen
Netzwerk-Namespace, administrative Zugänge und Backend-interne Aufrufwege zu betrachten. Ein Sidecar oder eine
Loopback-Bindung allein beweist keine Nichtumgehbarkeit. Bei Verlust des Nachweises sind betroffene Freigaben zu
sperren, soweit Open PEP sie kontrolliert, und verbleibende Umgehungswege zu melden. Der Nachweis ist eine gemeinsame
Pflicht von PEP, Plattformbetreiber und Zielverantwortlichem. Nicht kontrollierbare Aufrufwege müssen durch diese
gesperrt oder gleichwertig geschützt werden. Ein Verlust des Nachweises ist auch im Betrieb zu erkennen. Open PEP prüft
dazu wiederkehrend die dokumentierten Aufrufwege; misslingt eine Prüfung oder bleibt ihr Ergebnis aus, gilt der Nachweis
als verloren. Aufrufwege, die nicht dokumentiert sind, überwacht der Betreiber und meldet sie Open PEP. Die
Prüfintervalle und die Erkennungslatenz sind Bestandteil des Schutzprofils und halten die Grenze aus LH-QA-03 ein. Open
PEP darf keine absolute Sicherheit außerhalb der dokumentierten Vertrauensgrenzen zusichern.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein dokumentierter Schutzbereich mit abgesicherten Aufrufwegen. Wenn: die Schutzprüfung
  durchgeführt wird. Dann: Bereitschaft wird nur bei bestandenem Nachweis gemeldet.
- **Boundary:** Gegeben: ein Schutzbereich mit nachgewiesenem Aufrufweg. Wenn: ein weiterer interner Aufrufweg
  existiert. Dann: dieser muss gleichwertig geschützt oder gesperrt sein.
- **Negative:** Gegeben: eine Sidecar-Installation. Wenn: ein unautorisierter Container im selben Pod das Backend direkt
  erreichen kann. Dann: die Schutzfreigabe scheitert.
- **Negative:** Gegeben: ein freigegebener Schutzbereich im Betrieb. Wenn: ein dokumentierter gesperrter Aufrufweg offen
  ist, das Prüfergebnis ausbleibt oder der Betreiber einen neuen Umgehungsweg meldet. Dann: Open PEP erkennt das, sperrt
  die betroffenen Freigaben und meldet den Umgehungsweg.

**Out-of-Scope:** Schutz gegen einen vollständig kompromittierten vertrauenswürdigen Host.

---

### LH-FA-10 — Weitergabe des Sicherheitskontexts

**Beschreibung:** Open PEP muss bei Weiterleitung Identitätsinformationen gegen Manipulation und Verwechslung schützen
und den Kontext an den vorgesehenen Empfänger binden. Die Weitergabe muss gegen Wiederverwendung außerhalb des
autorisierten Aufrufs und gegen Verwechslung von Empfänger, Mandant und Aktion geschützt sein. Das Backend muss die
Herkunft prüfen können; ungesicherte Header allein genügen dafür nicht. Das Projekt liefert dafür eine Prüfbibliothek
und beschreibt das Prüfverfahren so, dass ein Backend auf anderer Plattform es selbst umsetzen kann. Zugangstokens
dürfen nicht an unbeteiligte Ziele weitergegeben werden. Die Zielanwendung muss den Kontext vor der geschützten
Verarbeitung prüfen, sofern sie ihn verwendet. Eine Wiederholung desselben Kontexts für einen neuen Aufruf ist
unzulässig; ein bewusst unterstützter Wiederholungsmechanismus muss an den ursprünglichen Zugriff gebunden sein. Eine
nicht konforme Zielanwendung darf nicht als kontextgesichert gelten.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein authentischer empfängergebundener Kontext. Wenn: das Backend ihn prüft. Dann: nur der
  zugehörige Aufruf erhält diesen Kontext.
- **Boundary:** Gegeben: ein Request eines nicht vertrauenswürdigen Clients. Wenn: reservierte Header im Request stehen.
  Dann: sie werden entfernt oder der Request abgewiesen.
- **Negative:** Gegeben: ein gefälschter oder für eine andere Aktion wiederholter Kontext. Wenn: ein Backend ihn mit der
  gelieferten Prüfbibliothek prüft. Dann: die Prüfung weist ihn ab.
- **Negative:** Gegeben: ein bereits verwendeter Kontext. Wenn: er für einen neuen Aufruf derselben Aktion erneut
  vorgelegt wird. Dann: die Prüfbibliothek weist ihn ab, auch wenn er noch gültig ist.

**Out-of-Scope:** Weitergabe des Kontexts durch die Zielanwendung an weitere Systeme.

---

### LH-FA-11 — Fachliche und mehrstufige Autorisierung

**Beschreibung:** Open PEP muss zusätzliche Autorisierung im Backend zulassen und darf eine vorgelagerte Erlaubnis nicht
als Nachweis fachlicher Zulässigkeit darstellen. Die Schutzkonfiguration muss festhalten, welche Prüfungen das Backend
übernimmt. Objektbezogene Prüfungen müssen mit der geschützten Operation konsistent sein; insbesondere darf eine
zwischen Prüfung und Ausführung geänderte fachliche Voraussetzung nicht unbemerkt zur Freigabe führen. Open PEP weist
nur die eigene Durchsetzung nach.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: eine Schutzkonfiguration, die eine Prüfung dem Backend zuweist. Wenn: Open PEP den Zugriff
  erlaubt und weiterleitet. Dann: der Nachweis weist die eigene Durchsetzung aus und nennt die Prüfung des Backends als
  dessen Aufgabe.
- **Boundary:** Gegeben: eine Ressourcenaktion mit objektbezogener Regel. Wenn: eine objektbezogene Prüfung nur im
  Backend möglich ist. Dann: die vorgelagerte Erlaubnis ersetzt diese Prüfung nicht.
- **Negative:** Gegeben: ein erlaubter und weitergeleiteter Zugriff. Wenn: das Backend ihn verweigert. Dann: Open PEP
  reicht die Verweigerung unverändert weiter, wiederholt den Aufruf nicht und weist ihn nicht als fachlich zulässig aus.

**Out-of-Scope:** Auslagerung transaktionaler Geschäftsregeln in einen Proxy.

---

### LH-FA-12 — Gültigkeit, Entzug und Neubewertung

**Beschreibung:** Open PEP muss Gültigkeitsgrenzen und verfügbare Invalidierungssignale beachten. Für laufende Zugriffe
muss die unterstützte Beendigung nachgewiesen werden; nicht beendbare Zugriffe sind als verbleibende Exposition
auszuweisen. Im Tokenprofil ist die maximale Restgültigkeit einschließlich zulässiger Zeitabweichung auszuweisen; ein
sofortiger Entzug darf ohne geeigneten Mechanismus nicht zugesichert werden. Im Tokenprofil endet die Gültigkeit der
Freigabe mit dem Ablauf des Tokens zuzüglich der zulässigen Uhrabweichung. Im Profil mit externer Entscheidung endet sie
mit der Entscheidung oder mit dem Token zuzüglich der zulässigen Uhrabweichung, je nachdem, was früher eintritt.
Entzugssignale sind dort optional: Ohne sie wirkt ein Entzug erst mit diesem Ende, und das ist auszuweisen; mit ihnen
gilt die Frist aus LH-QA-03. Im BLF-Profil sind Invalidierungen, Neubewertung und laufende Zugriffe nach dem Vertrag des
BLF zu behandeln. Neue Zugriffe, laufende Übertragung und bereits ausgelöste Zieloperationen sind getrennt zu bewerten.
Eine geschlossene Proxy-Verbindung beweist keine Beendigung der Zieloperation. Für jedes Profil sind Auslöser, Beginn
und Ende der Entzugsfrist, Verhalten bei fehlenden oder verspäteten Signalen sowie der Umgang mit getrennten Replikaten
festzulegen. Im Tokenprofil ist die Frist ab letzter möglicher Ausstellung mit alten Rechten von der vorgelagerten
Provisionierungsdauer zu unterscheiden. Im Profil mit externer Entscheidung und im BLF-Profil muss Verlust der
erforderlichen Aktualität neue Zugriffe sperren. Ein abgelaufener Zugriff darf nicht durch Wiederverbindung fortgesetzt
werden.

Im BLF-Profil darf Open PEP die Gültigkeitsgrenze der Entscheidung nicht selbst verlängern. Es muss die Nutzung
spätestens an dieser Grenze beenden, soweit sie seiner Kontrolle unterliegt, auch ohne zugestellte Invalidierung.
Wiederholte Benachrichtigungen wirken nicht doppelt, und verspätete werden als älter erkannt. Ältere Meldungen dürfen
keine Einschränkung aufheben. Eine neue Entscheidung zur Fortsetzung ist nur nach dem BLF-Vertrag zulässig; eine
Neubewertung nach Invalidierung verlängert die alte Frist nicht. Beendigung und Einschränkung sind entsprechend
nachgewiesener Fähigkeiten umzusetzen; dauerhafte Zieländerungen bleiben Aufgabe der dafür zuständigen BLF-Komponente.
Empfang, Bestätigung und verifizierte Wirkung sind getrennt zu melden. Unbekannte Wirkung darf nicht als Erfolg gelten;
Wiederholung einer Beendigung nur bei nachgewiesener Idempotenz oder nach vertraglicher Zustandsklärung.

Der PEP muss eine aktuelle Invalidierungsmitteilung gemäß ihrer Maßnahme durchsetzen; ältere oder doppelte Mitteilungen
dürfen die Wirkung nicht zurücknehmen. Eine bloße Zustellbestätigung ist kein Beendigungsnachweis. Bleibt die
Verifikation bis zur vertraglichen Frist aus, muss die Integration eine unbekannte Wirkung statt einer verifizierten
Beendigung ausweisen; der autoritative Zustandsübergang liegt beim BLF.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein eröffneter Zugriff und eine aktuelle Beendigungsanweisung. Wenn: die Wirkung verifiziert
  ist. Dann: wird die verifizierte Beendigung gemeldet.
- **Happy Path:** Gegeben: ein laufender Zugriff im Tokenprofil. Wenn: die Gültigkeit der Freigabe endet. Dann: die vom
  PEP kontrollierte Nutzung endet, und ein neuer Zugriff braucht ein gültiges Token.
- **Boundary:** Gegeben: ein laufender Zugriff im Profil mit externer Entscheidung. Wenn: das Token vor der Entscheidung
  abläuft. Dann: die vom PEP kontrollierte Nutzung endet mit dem Token zuzüglich der zulässigen Uhrabweichung.
- **Boundary:** Gegeben: ein laufender Zugriff mit externer Entscheidung und eine angebundene Quelle für Entzugssignale.
  Wenn: ein Entzugssignal eintrifft. Dann: die Beendigung beginnt innerhalb der Frist aus LH-QA-03, und neue Zugriffe
  stützen sich nicht auf die entzogene Entscheidung.
- **Boundary:** Gegeben: ein laufender Zugriff ohne zugestellte Invalidierung. Wenn: die Gültigkeitsgrenze erreicht ist.
  Dann: endet die vom PEP kontrollierte Nutzung; unbekannte Zielwirkung bleibt Exposition.
- **Negative:** Gegeben: eine neuere Invalidierung. Wenn: eine ältere Freigabe oder Meldung eintrifft. Dann: keine
  Wiedereröffnung oder Aufhebung der Einschränkung.

**Out-of-Scope:** Rückgängigmachen bereits abgeschlossener Aktionen.

---

### LH-FA-13 — Fehlerverhalten und Verfügbarkeit

**Beschreibung:** Open PEP muss bei nicht prüfbarer Authentisierung, fehlender Policy, Zeitüberschreitung oder nicht
verfügbarer Entscheidungsinstanz den betroffenen Zugriff verweigern. Überlast und erschöpfte Ressourcen werden je
Schutzprofil behandelt; erforderliche Prüfungen dürfen nicht übersprungen werden. Bei Ausfall der Auditierung werden
nachweispflichtige Zugriffe verweigert; andere Zugriffe bleiben zulässig, und die Nachweislücke wird ausgewiesen. Eine
Weiterleitung ohne erforderliche Prüfung ist auch zur Wahrung der Verfügbarkeit unzulässig. Fällt ein Replikat aus,
arbeiten die übrigen abgestimmten Replikate weiter; ist keines verfügbar, wird verweigert. Einen prozentualen
Verfügbarkeitswert sagt Open PEP nicht zu. Unabhängige Profile dürfen nur bei weiterhin nachgewiesener Schutzfähigkeit
betrieben werden.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: eine erreichbare Entscheidungsinstanz. Wenn: sie rechtzeitig gültig antwortet. Dann: die
  Entscheidung wird durchgesetzt.
- **Boundary:** Gegeben: ein Schutzbereich mit lokaler Entscheidung. Wenn: ein lokal prüfbares Token ohne externe
  Laufzeitabhängigkeit vorliegt. Dann: nur das ausdrücklich konfigurierte Tokenprofil wird genutzt.
- **Boundary:** Gegeben: mehrere abgestimmte Replikate. Wenn: eines ausfällt. Dann: die übrigen geben weiter nach
  denselben Regeln frei; ohne verfügbares Replikat erreicht kein Zugriff das Ziel.
- **Negative:** Gegeben: ein Schutzbereich mit externer Entscheidungsinstanz. Wenn: ein erforderlicher PDP ausfällt.
  Dann: kein Rückfall auf ein schwächeres Profil erfolgt.
- **Negative:** Gegeben: eine ausgefallene Auditierung. Wenn: ein nachweispflichtiger Zugriff angefordert wird. Dann: er
  wird verweigert.

**Out-of-Scope:** Hochverfügbarkeit von Identity Provider, Entscheidungsinstanz und Zielsystem.

---

### LH-FA-14 — Konfiguration und Änderungen

**Beschreibung:** Open PEP muss Schutzkonfigurationen versioniert, autorisiert und nachvollziehbar übernehmen. Ungültige
Änderungen dürfen den wirksamen Schutz nicht abschwächen; neue Instanzen ohne gültige Konfiguration dürfen keinen
geschützten Verkehr freigeben. Aktivierung, Rollback und Replikatwechsel müssen die wirksamen Sicherheitsgrenzen
erhalten. Änderungen des Schutzumfangs bedürfen ausdrücklicher Autorisierung. Der Zeitpunkt, ab dem eine Verengung
verbindlich wirksam sein muss, ist vor Aktivierung festzulegen. Er liegt frühestens dort, wo alle Replikate den neuen
Stand bestätigt haben oder das Höchstalter ihres Stands ohne Kontakt zur Konfigurationsquelle aus LH-QA-03 abgelaufen
ist. Sobald die Änderung verbindlich wirksam ist, müssen nicht erreichbare oder veraltete Replikate bis zur sicheren
Abstimmung von betroffenen Zugriffen ausgeschlossen sein. Rollback darf keine inzwischen verbindlich entzogene Freigabe
wiederherstellen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: eine autorisierte und geprüfte Konfiguration. Wenn: sie aktiviert wird. Dann: Version und
  Wirksamkeit sind nachvollziehbar.
- **Boundary:** Gegeben: mehrere Replikate mit unterschiedlichen Ständen während eines Updates. Wenn: ein neuer Stand
  verbindlich wirksam ist, durch Entzug oder durch eine neue Schutzregel. Dann: keine Instanz mit älterem Stand gibt
  betroffene Zugriffe frei.
- **Negative:** Gegeben: eine Freigabe, die ein neuerer Stand verbindlich entzogen hat. Wenn: auf einen älteren Stand
  zurückgesetzt wird. Dann: die Freigabe bleibt entzogen.
- **Negative:** Gegeben: ein Replikat ohne Kontakt zur Konfigurationsquelle. Wenn: das Höchstalter seines Stands
  erreicht ist. Dann: es gibt nichts mehr frei und meldet das.
- **Negative:** Gegeben: eine wirksame Schutzkonfiguration. Wenn: eine unautorisierte oder ungültige Konfiguration
  vorliegt. Dann: sie wird nicht aktiviert.

**Out-of-Scope:** Eigene Governance für IAM-Rollenzuweisungen.

---

### LH-FA-15 — Audit und Durchsetzungsnachweis

**Beschreibung:** Open PEP muss Entscheidung, angewandte Auflagen, Weiterleitung oder Verweigerung und bekannte
Nachweislücken korrelierbar erfassen. Eine PDP-Erlaubnis allein gilt nicht als Durchsetzungsnachweis. Nachweise
unterscheiden Entscheidung, Durchsetzung am PEP, Zielausführung und Beendigung. Sie müssen gegen unbemerkte Veränderung
geschützt sein: Open PEP stellt eine Prüfung bereit, mit der ein Prüfer geänderte, fehlende und umgeordnete Einträge
erkennt, ohne der Ablage zu vertrauen; Nachweislücken und Ausfälle sind erkennbar zu machen. Nachweispflichtig ist jeder
geschützte Zugriff, den die Schutzkonfiguration nicht ausdrücklich ausnimmt; im BLF-Profil ist keine Ausnahme zulässig.
Für nachweispflichtige Zugriffe muss vor Weiterleitung ein dauerhaft korrelierbarer Beginn vorliegen. Ein Absturz
zwischen Weiterleitung und Ergebnis erzeugt einen unklaren Ausgang, der nach Wiederanlauf erkannt und ausgewiesen wird.
Auditdaten dürfen keine Autorisierungsgeheimnisse enthalten; Aufbewahrung und Löschung richten sich nach LH-QA-04.

In einer selbst verwalteten Ablage hinterlässt eine Löschung nach Fristablauf einen Vermerk ohne Personenbezug, der
selbst gegen unbemerkte Veränderung geschützt ist. Er nennt Umfang und Entstehungszeitraum der gelöschten Einträge,
deren Mandanten, soweit vorhanden, die angewandte Frist und den Löschzeitpunkt. Gültig ist er nur, wenn für jeden
gelöschten Eintrag die Frist abgelaufen war, die bei seiner Entstehung galt, diese mindestens die Mindestfrist aus
LH-QA-04 betrug und keine Ausnahme von der Löschung bestand. Maßgebliche Frist und Ausnahmen entnimmt die Prüfung nicht
dem Vermerk, sondern einem eigenen Verlauf. Open PEP führt ihn ohne Personenbezug, schützt ihn ebenso gegen unbemerkte
Veränderung und bewahrt ihn auf, solange Einträge oder Vermerke bestehen, die er betrifft. Die Prüfung unterscheidet
damit fristgerecht gelöschte von unzulässig entfernten Einträgen. In anderen Ablagen meldet sie jeden fehlenden Eintrag
und weist aus, dass sie die Ursache dort nicht unterscheiden kann.

In einer selbst verwalteten Ablage dürfen nur dafür berechtigte Rollen Nachweise lesen; jeder Lesezugriff über Open PEP
wird mit Principal, Zeitpunkt und Umfang protokolliert. Dieses Protokoll unterliegt derselben Frist wie die Nachweise.

Im BLF-Profil führt der BLF den autoritativen Entscheidungssatz und Zugriffszustand. Open PEP meldet dem BLF
tatsächliche Beobachtungen mit gebundener Entscheidung, Zugriff und dem Stand, auf dem sie beruhen. Veraltete Berichte
dürfen keine Invalidierung aufheben oder eine Beendigung bestätigen. Der PEP führt keinen zweiten autoritativen
Entscheidungssatz. Nachweise enthalten keine Kontextwerte, Rohdaten von Sicherheitsinformationen oder Nachweisen,
Tokens, Signaturen oder Zugangsdaten; zulässig sind erforderliche Kennungen, Zustände und Prüfwerte.

Weist der BLF einen Bericht als veraltet zurück, muss der PEP den autoritativen Stand abgleichen; er darf den alten
Bericht weder als Erfolg werten noch durch bloßes Ändern der Standangabe erneut als aktuelle Beobachtung ausgeben. Ein
neuer Bericht erfordert eine dem aktuellen Stand zuordenbare Beobachtung.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein eröffneter BLF-Zugriff. Wenn: eine Auflage nachgewiesen wird. Dann: wird die Beobachtung
  mit Zugriff, Entscheidung und zugrunde liegendem Stand gemeldet.
- **Happy Path:** Gegeben: ein erlaubter Zugriff im Tokenprofil. Wenn: er weitergeleitet und beendet wird. Dann:
  Entscheidung, Beginn, Weiterleitung und Ergebnis sind korrelierbar nachgewiesen.
- **Boundary:** Gegeben: ein Absturz zwischen Weiterleitung und Ergebnis. Wenn: Open PEP wieder anläuft. Dann: der
  Zugriff wird mit unklarem Ausgang ausgewiesen.
- **Boundary:** Gegeben: eine bestätigte Beendigungsanweisung ohne Wirkungsnachweis. Wenn: berichtet wird. Dann: keine
  verifizierte Beendigung wird behauptet.
- **Happy Path:** Gegeben: ein Principal mit Leserecht für Nachweise. Wenn: er Nachweise aus einer selbst verwalteten
  Ablage abruft. Dann: er erhält sie, und der Abruf ist mit Principal, Zeitpunkt und Umfang protokolliert.
- **Boundary:** Gegeben: Nachweise in einer selbst verwalteten Ablage, deren Frist abgelaufen ist. Wenn: sie gelöscht
  werden und die Prüfung läuft. Dann: die Prüfung weist die fristgerechte Löschung aus und meldet keine Manipulation.
- **Boundary:** Gegeben: eine andere Ablage, in der Einträge fehlen. Wenn: die Prüfung läuft. Dann: sie meldet die
  fehlenden Einträge und weist die Ursache als nicht unterscheidbar aus.
- **Negative:** Gegeben: eine Nachweisablage. Wenn: ein Eintrag geändert, umgeordnet oder ohne gültigen Löschvermerk
  entfernt wurde. Dann: die bereitgestellte Prüfung meldet die betroffene Stelle.
- **Negative:** Gegeben: Nachweise, die unter einer Frist von 180 Tagen entstanden sind, und eine danach auf 30 Tage
  verkürzte Frist. Wenn: sie nach 40 Tagen mit einem Vermerk über 30 Tage gelöscht werden und die Prüfung läuft. Dann:
  sie meldet die Löschung als unzulässig.
- **Negative:** Gegeben: ein Verlauf, der eine Frist unter der Mindestfrist ausweist. Wenn: danach gelöscht wird und die
  Prüfung läuft. Dann: sie meldet die Löschung als unzulässig.
- **Negative:** Gegeben: ein Nachweis mit bestehender Ausnahme von der Löschung. Wenn: er nach Fristablauf mit einem
  Vermerk gelöscht wird und die Prüfung läuft. Dann: sie meldet die Löschung als unzulässig.
- **Negative:** Gegeben: ein Principal ohne Leserecht für Nachweise. Wenn: er Nachweise abruft. Dann: der Abruf wird
  verweigert und protokolliert.
- **Negative:** Gegeben: ein veralteter Bericht oder fehlender erforderlicher Nachweis. Wenn: eine Freigabe darauf
  gestützt werden soll. Dann: keine Aufhebung einer Invalidierung und keine neue betroffene Freigabe.

**Out-of-Scope:** Speicherung vollständiger Request-Bodies oder Zugangstokens.

---

### LH-FA-16 — Deployment und Komposition

**Beschreibung:** Open PEP muss als Sidecar und außerhalb von Kubernetes betreibbar sein; eine eingebettete Integration
muss denselben Schutzvertrag erfüllen. Prüfungen der HTTP-Nachricht, die der Server der Anwendung vor Open PEP ausführt,
leistet dort dieser Server; der Betreiber weist sie für Produkt, Version und Konfiguration des Servers nach, und Open
PEP weist diese Aufteilung aus. Nicht unterstützte Fähigkeiten sind ausdrücklich auszuweisen. Die Pflichtvarianten sind
Sidecar, eigenständiger HTTP-Proxy und eingebettete Integration; jede wird als Referenzkomposition geliefert und nutzt
denselben Kern. Ein Gateway oder Envoy-Adapter ist optional und darf erst nach bestandenen Vertragsfällen als
unterstützt gelten.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: eine Sidecar-Installation. Wenn: die Pflichtfälle ausgeführt werden. Dann: alle anwendbaren
  Pflichtfälle bestehen.
- **Boundary:** Gegeben: eine eingebettete Integration. Wenn: die Pflichtfälle ausgeführt werden. Dann: dieselben
  Schutzanforderungen gelten; für Prüfungen des Anwendungsservers liegt der Nachweis vor, bei der Referenzkomposition
  vom Projekt, sonst vom Betreiber.
- **Negative:** Gegeben: eine Deployment-Variante, der eine Pflichtfähigkeit oder ein erforderlicher Nachweis zum
  Anwendungsserver fehlt. Wenn: sie freigegeben werden soll. Dann: sie wird für das betroffene Schutzprofil nicht
  freigegeben.

Eigenständiger HTTP-Proxy:

- **Happy Path:** Gegeben: ein Proxy vor einem Ziel auf einem anderen Host. Wenn: die Pflichtfälle ausgeführt werden.
  Dann: alle anwendbaren Pflichtfälle bestehen.
- **Boundary:** Gegeben: ein Proxy vor mehreren Zielen mit unterschiedlichen Schutzregeln. Wenn: eine Anfrage eingeht.
  Dann: es gilt nur die Schutzregel ihres Ziels.
- **Negative:** Gegeben: ein Ziel hinter dem Proxy. Wenn: ein Aufrufer das Ziel am Proxy vorbei direkt aufruft. Dann:
  der Aufruf scheitert; ist das nicht nachweisbar, wird die Variante für das betroffene Schutzprofil nicht freigegeben.

Betrieb ohne Kubernetes:

- **Happy Path:** Gegeben: ein Linux-Host ohne Kubernetes-API. Wenn: Open PEP gestartet, konfiguriert und ein Secret
  gewechselt wird. Dann: alle anwendbaren Pflichtfälle bestehen.
- **Boundary:** Gegeben: laufende Zugriffe auf einem Host ohne Kubernetes-API. Wenn: der Prozess neu startet. Dann:
  LH-FA-18 gilt unverändert.
- **Negative:** Gegeben: fehlende Konfiguration oder fehlendes Schlüsselmaterial. Wenn: Open PEP startet. Dann: kein
  geschützter Zugriff wird freigegeben.

**Out-of-Scope:** Eigenes Service Mesh oder eigener Kubernetes-Orchestrator.

---

### LH-FA-17 — Mandantentrennung

**Beschreibung:** Open PEP muss Schutzkonfigurationen, Entscheidungen, Nachweise und etwaige Zwischenspeicher nach
Mandant und Schutzbereich trennen. Auch Verwaltungszugriffe, Schlüssel- und Vertrauenskonfigurationen sowie
Betriebsdaten sind mandantengebunden, soweit sie nicht ausdrücklich installationsweit autorisiert sind.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein Principal und eine Ressource desselben Mandanten. Wenn: ein Zugriff angefordert wird.
  Dann: die Entscheidung bleibt auf diesen Mandanten begrenzt.
- **Boundary:** Gegeben: zwei Mandanten mit eigenen Ressourcen. Wenn: identische Ressourcenkennungen in zwei Mandanten
  vorkommen. Dann: Kontexte, Entscheidungen und Nachweise bleiben getrennt.
- **Negative:** Gegeben: ein Principal eines Mandanten. Wenn: ein fremder Mandantenkontext verwendet wird. Dann: der
  Zugriff wird verweigert.

**Out-of-Scope:** Verwaltung der Mandantenstammdaten.

---

### LH-FA-18 — Betriebsbereitschaft und Wiederanlauf

**Beschreibung:** Open PEP muss seine Schutzbereitschaft und Einschränkungen melden. Neustart, Rollback und Restore
dürfen keine abgelaufenen oder entzogenen Freigaben wieder wirksam machen. Die Schutzbereitschaft ist je Schutzprofil zu
bestimmen und von bloßer Prozessverfügbarkeit zu unterscheiden. Ein Ausfall des PEP darf keinen automatischen direkten
Zielzugriff eröffnen. Nach Neustart muss der aktuelle verbindliche Schutzstand einschließlich erforderlicher
Invalidierungen und offener Nachweise festgestellt werden. Schlüssel und Schutzkonfiguration gelten nach einem Neustart
erst als aktuell, wenn ihre Quelle seit dem Start erreicht wurde; die Überbrückung aus LH-QA-03 gilt nur im laufenden
Betrieb. Fehlende Aktualität sperrt betroffene Profile; die Bereitschaftsmeldung allein ersetzt keine Durchsetzung.

Im BLF-Profil sind eine Freigabesperre nach Wiederherstellung und der autoritative Zugriffszustand des BLF zu
respektieren. Open PEP darf keine Sperre eigenständig freigeben. Auf Inventaranfrage sind laufende Zugriffe vollständig
und korrekt zu melden; dem BLF unbekannte oder vor einer Wiederherstellung eröffnete Zugriffe sind nach BLF-Anweisung
einzuschränken oder zu beenden. Ist der Bestand nach Neustart nicht rekonstruierbar, sind Nachweislücke und mögliche
Exposition zu melden; keine neue betroffene Freigabe ohne sicheren Stand. Schutzmaßnahmen und Berichte bleiben auch
während einer Freigabesperre möglich.

Nach einer BLF-seitigen Wiederherstellung einer Vertrauensankersperre darf der PEP keine darauf beruhende alte Freigabe
weiterverwenden. Die Schutzoperation selbst, ihr Nachweis und ihre Wiederherstellung bleiben ausschließlich
BLF-Verantwortung.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: aktueller Schutzstand und rekonstruierter Bestand. Wenn: die Instanz startet. Dann: meldet
  sie nur nachweisbar bereite Profile.
- **Boundary:** Gegeben: ein Neustart im Tokenprofil. Wenn: Vertrauensanker oder Schutzkonfiguration noch nicht aktuell
  vorliegen. Dann: das Profil ist nicht bereit und gibt nichts frei, auch wenn der Prozess läuft.
- **Boundary:** Gegeben: eine Freigabesperre des BLF nach Wiederherstellung. Wenn: eine Inventaranfrage oder
  Schutzmaßnahme eintrifft. Dann: wird sie verarbeitet, ohne neue Freigaben zu eröffnen.
- **Negative:** Gegeben: ein laufender Zugriff, der vor einer Wiederherstellung des BLF eröffnet wurde. Wenn: der
  Bestand abgeglichen wird. Dann: keine Fortsetzung auf Grundlage der alten Entscheidung.

**Out-of-Scope:** Wiederherstellung externer IAM-Datenbanken.

---

### LH-FA-19 — Protokoll- und Adapterkonformität

**Beschreibung:** Open PEP muss für jede angebotene Integration einen überprüfbaren Vertrag über unterstützte
Aufrufarten, Auflagen und Entzugsmöglichkeiten bereitstellen. Nicht unterstützte Aufrufarten dürfen nicht
stillschweigend freigegeben werden. Der Vertrag muss auch Grenzen, Fehlersignale und die für die Zielintegration
erforderlichen Mitwirkungspflichten ausweisen. Ein Nachweis ist an die geprüfte Adapterversion und relevante
Zielkonfiguration gebunden.

Für das BLF-Profil sind die Vertragsfälle des BLF für Enforcement Points gemäß der folgenden Verantwortungsabgrenzung
zusätzlich zu den lokalen Adapterfällen gegen die tatsächlich verwendete Vertragsversion nachzuweisen. Eine nicht
verfügbare oder inkompatible Implementierung verhindert die Freigabe dieses Profils, nicht die unabhängiger Profile.

Die Abnahme des BLF-Profils umfasst alle folgenden Vertragsfälle. Je Fall müssen Testaufbau, konkrete Vertragsversion,
erwartetes Ergebnis und Nachweis vor der Abnahme festgelegt sein. Ein Testdouble allein belegt keine Konformität der
ausgelieferten Integration.

| Vertragsfall | Abnahmeumfang | Verantwortungsgrenze |
| --- | --- | --- |
| Eröffnung | Ohne erfolgreiche BLF-Eröffnung, auch bei Nichterreichbarkeit, kein Zielzugriff | PEP und BLF-Integration |
| Reihenfolge der Mitteilungen | Aktuelle Invalidierung beendet den Zugriff; ältere Mitteilung bleibt wirkungslos | PEP und Benachrichtigungs-Integration |
| Veralteter Bericht | Veralteter Bericht wird als veraltet gekennzeichnet und begründet keinen Zustandswechsel | BLF-Orakel und PEP-Reaktion |
| Bindung | Fremde Ressource, Aktion, Mandant oder Zugriff wird abgewiesen; keine Weiterleitung | BLF-Orakel und PEP-Bindung |
| Wirkungsnachweis | Bestätigung ohne Verifikation ergibt nach Frist eine unbekannte Wirkung; erst die Verifikation ergibt eine verifizierte Beendigung | Gemeinsamer Wirkungsnachweis |
| Fähigkeiten | Fehlende Aufzeichnungs- oder Ablauffähigkeit wird als nicht unterstützte Auflage abgewiesen; keine Freigabe | BLF-Orakel und tatsächliche PEP-Fähigkeiten |
| Nicht zugestellte Invalidierung | Committete Invalidierung ohne zugestellte Mitteilung führt zur Ablehnung der BLF-Eröffnung; kein Zugriff | Gemeinsamer Integrationstest |
| Vertrauensankersperre | Abbruch oder Auditfehler während der Schutzoperation, Wiederanlauf mit und ohne Restore-Mitteilung sowie Wiederholung derselben Operation: keine Sperre ohne Nachweis; nach dem Wiederanlauf ist die Sperre mit Nachweis übernommen; keine zweite Sperre | BLF-Vertragsnachweis; PEP prüft ausschließlich die Wirkung auf seine Zugriffe |

Die Entscheidungsfälle des BLF zu Bindung, Simulation, Auflagen, Ablauf, Nebenläufigkeit und Registrierung sind
zusätzlich als Schnittstellenregressionen zur Abnahme des BLF-Profils zu bestehen. Die übrigen Entscheidungsfälle
bleiben beim BLF bzw. dessen Auswertung; die Vertragsfälle für Sicherheitsinformationen bleiben bei den
Sicherheitsinformationsadaptern, sofern Open PEP keinen solchen Adapter bereitstellt. Eine Implementierung dieser
Komponenten würde deren vollständige einschlägige Vertragsprüfung erfordern. Die unabhängigen Schutzprofile werden gegen
ihre eigenen Verträge geprüft.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein HTTP-Adapter. Wenn: die Pflichtfälle ausgeführt werden. Dann: Konformität wird nur bei
  bestandenen Fällen ausgewiesen.
- **Boundary:** Gegeben: ein Adapter mit ausgewiesenen Fähigkeiten. Wenn: ein Streaming-Aufruf zusätzliche Fähigkeiten
  erfordert. Dann: er wird nur bei nachgewiesenen Fähigkeiten zugelassen.
- **Negative:** Gegeben: ein Schutzprofil mit einer Pflichtfähigkeit. Wenn: ein Adapter eine nicht nachgewiesene
  Pflichtfähigkeit behauptet. Dann: das betroffene Schutzprofil wird nicht freigegeben.

**Out-of-Scope:** Unterstützung beliebiger Protokolle in der ersten Version.

---

### LH-FA-20 — HTTP-Protokollsicherheit

**Beschreibung:** Diese Anforderung gilt für die vom Projekt gelieferten HTTP-Adapter und für jeden anderen Adapter, der
HTTP als unterstützt ausweist. Für den gelieferten Filter der eingebetteten Integration gilt derselbe Umfang; was dort
der Server der Anwendung prüft, regelt LH-FA-16. Open PEP muss mehrdeutige oder widersprüchliche HTTP-Nachrichten
abweisen und die Übereinstimmung der sicherheitsrelevanten Interpretation mit dem Ziel sicherstellen. Größen-, Zeit- und
Verbindungsgrenzen müssen konfigurierbar sein. Die Pflichtfälle umfassen widersprüchliche Framing-Angaben, mehrdeutige
Pfade, Header und Host-Angaben sowie Protokollwechsel. Nicht unterstützte Upgrades, Tunnel und Streaming-Formen werden
verweigert. Bei Überschreitung einer Grenze nach Beginn einer Übertragung ist deren mögliche Teilwirkung auszuweisen.

| Umfang der gelieferten HTTP-Adapter | Protokolle und Aufrufarten |
| --- | --- |
| Pflicht | HTTP/1.1; HTTP/2 über TLS; Anfragen und Antworten mit begrenztem Body, auch ohne vorab genannte Länge; gestreamte Antworten, die spätestens mit der Gültigkeit der Freigabe enden, außer Ereignisströmen |
| Optional | Ereignisströme (Server-Sent Events), WebSocket und Uploads über die Größengrenze des Body hinaus, dann mit eigenen Grenzen für Dauer und Übertragungsrate; jeweils erst nach bestandenen eigenen Vertragsfällen als unterstützt ausgewiesen, bis dahin verweigert |
| Verweigert | HTTP/1.0, HTTP/2 ohne TLS, `CONNECT` und andere Tunnel, unbekannte Upgrades |

gRPC und andere Protokolle sind keine Aufrufart dieser Adapter, sondern Gegenstand eigener Adapter mit eigenen
Vertragsfällen nach LH-FA-19. Ihre Lieferung durch das Projekt ist optional.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein eindeutiger HTTP-Aufruf. Wenn: er verarbeitet wird. Dann: nur die autorisierte Nachricht
  erreicht das Ziel.
- **Boundary:** Gegeben: eine sehr große Nachricht oder ein langsamer Aufrufer. Wenn: eine konfigurierte Größen- oder
  Zeitgrenze erreicht wird. Dann: Open PEP weist die Nachricht ab; hat die Weiterleitung schon begonnen, bricht es sie
  ab und weist die mögliche Teilwirkung aus.
- **Boundary:** Gegeben: eine laufende gestreamte Antwort. Wenn: die Gültigkeit der Freigabe endet. Dann: Open PEP
  beendet die Übertragung und weist die mögliche Teilwirkung aus.
- **Negative:** Gegeben: ein HTTP-Adapter vor einem geschützten Ziel. Wenn: widersprüchliche Nachrichtenlängen oder
  nicht unterstützte Protokollwechsel auftreten. Dann: keine geschützte Weiterleitung erfolgt.
- **Negative:** Gegeben: ein HTTP-Adapter mit ausgewiesenen Aufrufarten. Wenn: ein Aufruf eine verweigerte oder nicht
  als unterstützt ausgewiesene Aufrufart nutzt. Dann: keine geschützte Weiterleitung erfolgt.
- **Negative:** Gegeben: ein weitergeleiteter Aufruf. Wenn: erst die Antwort des Ziels eine nicht unterstützte Aufrufart
  erkennen lässt. Dann: die Antwort erreicht den Aufrufer nicht, und die mögliche Wirkung am Ziel wird ausgewiesen.

**Out-of-Scope:** HTTP/3; Implementierung beliebiger Anwendungsprotokolle.

---

### LH-FA-21 — Schutz der Verwaltungs- und Betriebsschnittstellen

**Beschreibung:** Konfigurations-, Diagnose-, Bereitschafts- und Verwaltungsschnittstellen müssen einen ausdrücklich
festgelegten Schutzumfang besitzen. Verwaltungsrechte dürfen nicht aus gewöhnlichen Anwendungsrechten abgeleitet werden.
Betriebs- und Verwaltungszugriffe sind getrennt von fachlichen Zugriffen zu autorisieren. Änderungen an
Vertrauensankern, Zielbindungen und Schutzregeln müssen einem autorisierten Betreiber zurechenbar sein. Diagnoseausgaben
dürfen keine geheimen Nachweise offenlegen.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein autorisierter Betreiber. Wenn: er eine Konfiguration ändert. Dann: die Änderung wird
  geprüft und protokolliert.
- **Boundary:** Gegeben: eine ohne Anmeldung erreichbare Bereitschaftsschnittstelle. Wenn: eine öffentliche
  Bereitschaftsabfrage erfolgt. Dann: sie liefert nur freigegebene minimale Statusinformationen.
- **Negative:** Gegeben: ein Principal mit gewöhnlichen Anwendungsrechten. Wenn: ein Anwendungsbenutzer eine
  Verwaltungsaktion aufruft. Dann: sie wird verweigert.

**Out-of-Scope:** Eigenes Identitätsmanagement für Betreiber.

---

### LH-FA-22 — Sichere Zielbindung und Transport

**Beschreibung:** Open PEP muss Zielsysteme und erforderliche Kommunikationspartner authentisch binden und
Sicherheitsinformationen bei Übertragung schützen. Aufrufer dürfen das Weiterleitungsziel nicht außerhalb der
freigegebenen Zuordnung bestimmen. Auch Namensauflösung, Weiterleitungsregeln und Vertrauenswechsel dürfen keine
ungebundenen Ziele eröffnen. Lokale Transporte ohne eigene kryptografische Zielauthentisierung sind nur bei
nachgewiesener gleichwertiger Isolation im dokumentierten Bedrohungsmodell zulässig.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein freigegebenes Ziel mit gültigem Vertrauensnachweis. Wenn: ein autorisierter Request
  weitergeleitet wird. Dann: nur dieses Ziel erhält den Request.
- **Boundary:** Gegeben: zwei Vertrauensanker, von denen einer abgelöst wird. Wenn: ein Vertrauensanker gewechselt wird.
  Dann: nur ausdrücklich zulässige Nachweise werden akzeptiert.
- **Negative:** Gegeben: ein gebundenes Ziel. Wenn: ein Request ein fremdes Weiterleitungsziel oder ungültigen
  Zielnachweis erzwingt. Dann: keine Weiterleitung erfolgt.

**Out-of-Scope:** Eigene Zertifizierungsstelle oder Secret-Verwaltung.

---

### LH-FA-23 — Schutz ausgehender Antworten und Datenfreigabe

**Beschreibung:** Open PEP muss den Umfang seines Schutzes für Antworten ausdrücklich ausweisen. Verlangt ein Profil
eine Prüfung oder Auflage vor Offenlegung von Daten, darf kein betroffener Antwortteil vor deren Erfüllung an den
Aufrufer gelangen. Gemeinsame Antwortzwischenspeicher dürfen keine Daten zwischen unterschiedlichen
Berechtigungskontexten offenlegen. Ohne nachgewiesene Fähigkeit ist ein entsprechendes Profil nicht zulässig. Die
fachliche Auswahl zulässiger Daten bleibt beim Backend oder einer dafür zuständigen Entscheidungsinstanz.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: eine Antwort mit erfüllter verpflichtender Offenlegungsauflage. Wenn: die Antwort freigegeben
  wird. Dann: erhält der berechtigte Aufrufer nur die freigegebenen Daten.
- **Boundary:** Gegeben: eine Streaming-Antwort mit einer vor Offenlegung fälligen Prüfung. Wenn: die Prüfung vor dem
  ersten betroffenen Byte nicht möglich ist. Dann: wird diese Aufrufart für das Profil verweigert.
- **Negative:** Gegeben: eine für einen anderen Mandanten gespeicherte Antwort. Wenn: ein Aufrufer mit identischer
  Ressourcenkennung zugreift. Dann: werden keine fremden Daten aus dem Zwischenspeicher offengelegt.
- **Negative:** Gegeben: eine zwischengespeicherte Antwort für einen Aufrufer. Wenn: ein Aufrufer desselben Mandanten
  mit anderem Berechtigungskontext zugreift. Dann: er erhält diese Antwort nicht.

**Out-of-Scope:** Generische fachliche Datenklassifikation und automatische Ermittlung zulässiger Antwortattribute.

---

### LH-FA-24 — Testkit

**Beschreibung:** Das Projekt liefert ein Testkit, mit dem Adapter und Kompositionen ihre Pflichtfälle unabhängig vom
Projekt nachweisen. Es enthält je Pflichtfall mindestens einen Positiv- und einen Negativfall, soweit der Pflichtfall
beide Ausgänge kennt, und weist aus, welche Pflichtfälle geprüft, nicht bestanden oder nicht geprüft sind. Eigenschaften
des echten Ziels, insbesondere die Nichtumgehbarkeit, belegt ein Lauf gegen das simulierte Ziel nicht; diesen Nachweis
führt der Betreiber am echten Ziel.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: ein außerhalb des Projekts entwickelter konformer Adapter. Wenn: das Testkit ausgeführt wird.
  Dann: alle anwendbaren Pflichtfälle bestehen und der Bericht nennt Adapterversion und geprüfte Fälle.
- **Boundary:** Gegeben: ein Pflichtfall, der nur am echten Ziel nachweisbar ist. Wenn: das Testkit gegen das simulierte
  Ziel läuft. Dann: der Bericht weist ihn als nicht geprüft aus, nicht als bestanden.
- **Negative:** Gegeben: absichtlich fehlerhafte Adapter, darunter einer, der eine Verweigerung verschluckt. Wenn: das
  Testkit ausgeführt wird. Dann: jeder von ihnen fällt durch.

**Out-of-Scope:** Zertifizierung fremder Adapter durch das Projekt.

---

## 4. Nichtfunktionale Anforderungen und Randbedingungen

### LH-QA-01 — Sicherheit und vollständige Vermittlung

- **Anforderung:** Kein erfolgreicher geschützter Zugriff in den definierten Negativfällen, einschließlich direkter
  Zielzugriffe, Header-Spoofing, Pfadnormalisierung und Mandantenwechsel.
- **Messmethode:** Integrations- und adversariale Tests je unterstützter Deployment-Variante; alle Pflichtfälle müssen
  bestehen.

### LH-QA-02 — Performance und Skalierung

- **Anforderung:** Eine Instanz jeder Referenzkomposition mit 2 vCPU und 512 MiB Arbeitsspeicher, bei der eingebetteten
  Integration zuzüglich des Bedarfs der Beispielanwendung, verarbeitet 1000 Anfragen je Sekunde mit je 4 KiB Nutzdaten
  in Anfrage und Antwort. Die zusätzliche Latenz beträgt dabei mit lokaler Entscheidung höchstens 5 ms (p95) und 15 ms
  (p99), mit externer Entscheidung höchstens 10 ms (p95) und 25 ms (p99), jeweils ohne die Antwortzeit der externen
  Entscheidungsinstanz oder des BLF und einschließlich des dauerhaften Nachweisbeginns. Bei Überlast darf Open PEP
  Zugriffe abweisen, aber keinen ungeprüft durchlassen.
- **Messmethode:** Gemessen wird beim Aufrufer, einmal über Open PEP und einmal im direkten Aufruf desselben Ziels. Die
  zusätzliche Latenz ist die Differenz der beiden p95-Werte und die der beiden p99-Werte. Simulierte
  Entscheidungsinstanz und simulierter BLF antworten mit fester, im Nachweis genannter Zeit; sie wird je Aufruf
  abgezogen. Je abzunehmendem Paar aus Schutzprofil und Referenzkomposition drei Läufe von je 10 Minuten nach Aufwärmen,
  im BLF-Profil mit simuliertem BLF; jeder Lauf hält die Grenzwerte ein. Getrennt davon ein Überlasttest mit 2000
  Anfragen je Sekunde, für den die Latenzgrenzen nicht gelten. Den Referenzprozessor legt der Auftraggeber vor der
  ersten Messung fest; er und die übrige Messumgebung sind im Nachweis dokumentiert.

### LH-QA-03 — Resilienz und Entzug

- **Anforderung:** Fehler dürfen keine zusätzlichen Zugriffe eröffnen. Es gelten die Grenzwerte der folgenden Tabelle.
  Weitere Fristen, die ein Schutzprofil braucht, gibt der Auftraggeber mit Messbeginn und Messende frei; sie werden in
  die Tabelle aufgenommen, und bis dahin ist die Abnahme dieses Schutzprofils gesperrt.
- **Messmethode:** Ausfall-, Zeitgrenzen-, Wiederanlauf- und Invalidierungstests.

| Größe | Grenzwert | Messbeginn | Messende |
| --- | --- | --- | --- |
| Entscheidungsdauer | höchstens 2 s, danach Verweigerung | Absenden der Entscheidungsanfrage | Eingang der gültigen Entscheidung |
| Token-Lebensdauer | höchstens 15 min | Ausstellung des Tokens | Ablauf des Tokens |
| Zulässige Uhrabweichung | höchstens 5 s | — | — |
| Entzug im Tokenprofil | Ablauf des Tokens zuzüglich 5 s | letzte mögliche Ausstellung mit alten Rechten | Ende der vom PEP kontrollierten Nutzung |
| Zurückgezogener Schlüssel bei erreichbarer Schlüsselquelle | nach höchstens 5 min unwirksam | Rückzug an der Schlüsselquelle | Zeitpunkt, ab dem jedes damit signierte Token abgelehnt wird |
| Ausfall der Schlüsselquelle | höchstens 1 h überbrückt, danach Verweigerung | letzter erfolgreicher Abruf | Ende der Nutzung der zuletzt abgerufenen Schlüssel |
| Verlorener Nachweis der Nichtumgehbarkeit | binnen 5 min erkannt, gesperrt und gemeldet | Öffnung eines dokumentierten Aufrufwegs, Ausbleiben des Prüfergebnisses oder Eingang der Meldung des Betreibers | Sperre der betroffenen Freigaben und Meldung |
| Stand der Schutzkonfiguration ohne Kontakt zur Konfigurationsquelle | höchstens 5 min, danach Verweigerung | letzte Bestätigung des Stands durch die Quelle | Zeitpunkt, ab dem jeder betroffene Zugriff verweigert wird |
| Entzugssignal im Profil mit externer Entscheidung, soweit angebunden | höchstens 1 s | Eingang des Signals bei Open PEP | Auslösen der Beendigung |
| Gültigkeit einer externen Entscheidung | höchstens 5 min, längstens bis zum Ablauf des Tokens zuzüglich 5 s | Eingang der Entscheidung | Ende der vom PEP kontrollierten Nutzung |
| Dauer der BLF-Eröffnung | höchstens 2 s, danach Verweigerung | Absenden der BLF-Eröffnung | Eingang der Bestätigung |
| Entzug im BLF-Profil, neue Zugriffe | kein Zugriff nach dem Messbeginn | Commit der Invalidierung beim BLF | Ablehnung jeder danach begonnenen BLF-Eröffnung |
| Entzug im BLF-Profil, Beginn der Beendigung | höchstens 1 s | Eingang der Mitteilung bei Open PEP | Auslösen der Beendigung |
| Entzug im BLF-Profil, laufende Zugriffe | im Betrieb die vertragliche Frist des BLF, danach unbekannte Wirkung; in der Abnahme höchstens 60 s, sonst nicht bestanden | Anforderung der Beendigung durch den BLF | verifizierte Beendigung |

Die Zeit vom Commit einer Invalidierung bis zum Eingang der Mitteilung verantwortet der BLF. Bleibt die Mitteilung aus,
endet die vom PEP kontrollierte Nutzung an der Gültigkeitsgrenze. Der Grenzwert für laufende Zugriffe gilt für Adapter
mit nachgewiesener Beendigungsfähigkeit; ohne sie gilt LH-FA-12.

### LH-QA-04 — Datenschutz

- **Anforderung:** Keine Access Tokens oder Secrets in Logs, Metriken und Auditnachweisen; Nutzdaten nur bei
  ausdrücklich freigegebenem, zweckgebundenem und minimiertem Nachweisumfang. In selbst verwalteten Ablagen sind die
  Aufbewahrungsfristen für Durchsetzungsnachweise und Betriebslogs vom Betreiber je Mandant einstellbar; für Einträge
  ohne Mandantenbezug gilt die Einstellung der Installation. Die Standardwerte sind 180 und 30 Tage. Die Frist beginnt
  mit der Entstehung des Eintrags; nach ihrem Ablauf wird binnen 7 Tagen gelöscht.
- **Grenzen der Frist für Durchsetzungsnachweise:** Die Mindestfrist beträgt 30 Tage. Eine Frist über 180 Tagen wird nur
  wirksam, wenn ihr Zweck in der Schutzkonfiguration dokumentiert ist. Eine geänderte Frist gilt nur für Nachweise, die
  nach der Änderung entstehen.
- **Ausnahme von der Löschung:** Ein autorisierter Betreiber darf benannte Nachweise befristet und mit Begründung von
  der Löschung ausnehmen, etwa für einen Vorfall oder Rechtsstreit. Die Ausnahme wird protokolliert und verlängert die
  Frist anderer Nachweise nicht. Nach ihrem Ende wird binnen 7 Tagen gelöscht, sofern die Frist abgelaufen ist.
- **Betriebslogs:** Personenkennungen und Netzadressen erscheinen nur, soweit sie für den Betrieb erforderlich sind,
  sonst gekürzt oder pseudonymisiert. Open PEP dokumentiert, welche davon es in der Standardeinstellung ausgibt und
  wozu.
- **Andere Ablagen:** Der Betreiber legt Fristen und Leserechte fest; Open PEP dokumentiert, welche Daten es an sie
  übergibt.
- **Messmethode:** Automatisierte Prüfung der Ausgaben mit markierten Testgeheimnissen, Personenkennungen und
  Netzadressen; Prüfung von Aufbewahrung und Löschung mit vorgestellter Zeit für die Standardwerte, für eine kürzere
  Frist, für zwei Mandanten mit verschiedenen Fristen, für Einträge ohne Mandantenbezug und für eine befristete
  Ausnahme. Eine Frist unter 30 Tagen und eine über 180 Tagen ohne dokumentierten Zweck werden für
  Durchsetzungsnachweise abgelehnt; nach einer Verkürzung wie nach einer Verlängerung behalten vorhandene Nachweise ihre
  bisherige Frist. Die Löschung von Betriebslogs wird an Kompositionen geprüft, die sie selbst verwalten; die
  Referenzkompositionen müssen das nicht.

### LH-QA-05 — Austauschbarkeit

- **Anforderung:** Der fachdomänenunabhängige Enforcement-Vertrag bleibt unabhängig von Kubernetes, Keycloak und den
  Fachmodulen von Open IAM, Open NET und Open PAM.
- **Messmethode:** Architekturprüfung und Vertragsfälle mit mindestens zwei Entscheidungsimplementierungen sowie
  eingebetteter und Sidecar-Komposition.

### LH-QA-06 — Veröffentlichungsqualität

- **Anforderung:** Veröffentlichte Artefakte besitzen versionierte Verträge, reproduzierbare Build-Nachweise, SBOM und
  dokumentierte Sicherheitsprüfungen.
- **Messmethode:** Release-Gates; keine Veröffentlichung bei nicht bestandenen Pflichtprüfungen.

### LH-QA-07 — Beobachtbarkeit

- **Anforderung:** Schutzbereitschaft, Verweigerungen, Entscheidungsfehler, offene Exposition und Latenzen sind ohne
  Offenlegung von Geheimnissen beobachtbar.
- **Messmethode:** Betriebs- und Fehlerfalltests mit Prüfung der ausgegebenen Signale.

### LH-QA-08 — Begrenzter Ressourcenverbrauch

- **Anforderung:** Jeder Driving Adapter hat für jedes unterstützte Protokoll verbindliche Grenzen für Nachrichtengröße,
  parallele Zugriffe, Warteschlangen, Zeitüberschreitungen und Nachweispuffer; jede Grenze hat einen festgelegten
  Standardwert und ist konfigurierbar. Sind die Grenzen für parallele Zugriffe und Warteschlange erreicht, werden
  weitere Zugriffe abgewiesen; bei vollem Nachweispuffer entstehen keine neuen nachweispflichtigen Zugriffe.
  Überschreitungen dürfen keine ungeprüfte Freigabe bewirken.
- **Messmethode:** Grenzwert- und Überlasttests einschließlich langsamer Aufrufer, erschöpfter Puffer und Wiederanlauf;
  keine geschützte Weiterleitung ohne gültige Entscheidung.

### LH-QA-09 — Umgebungs-Zusage

- **Anforderung:** Jedes Werkzeug, das ein Prüflauf des Projekts voraussetzt, ist mit seinem Soll deklariert. Ein
  Prüflauf gilt nur dann als bestanden, wenn die vorhandene Umgebung vor den übrigen Prüfungen gegen dieses Soll geprüft
  wurde und es trägt.
- **Messmethode:** Abgleich der Werkzeuge, die die Prüfläufe aufrufen, mit der Deklaration; ein nicht deklariertes
  Werkzeug ist ein Befund. `make environment-check` als erste Prüfung in `make gates`; ein fehlendes oder vom Soll
  abweichendes Pflicht-Werkzeug beendet den Lauf mit einem Befund, der Werkzeug, Soll und Ist nennt.

### LH-RB-01 — Externer Identity Provider

- **Art:** technisch
- **Vorgabe:** Signierte JWT-Access-Tokens eines externen OAuth-2.0-/OIDC-Providers sind als Zugangsnachweis zu
  unterstützen; Keycloak ist ein Referenzsystem, kein zwingendes Produkt. One Identity Manager kann die Rollen
  provisionieren, ist aber keine Laufzeitvoraussetzung.
- **Nachweis:** Vertrags- und Integrationstests mit Keycloak und produktneutralen Testnachweisen.

### LH-RB-02 — BLF-Verträge

- **Art:** technisch
- **Vorgabe:** Die BLF-Integration verwendet die veröffentlichten Verträge zur fachdomänenunabhängigen
  Zugriffsentscheidung, Auflagen und Invalidierung. Der Abnahmeumfang folgt LH-FA-19. Ohne verfügbaren kompatiblen
  Vertrag darf keine BLF-Konformität behauptet werden. Das Tokenprofil bleibt unabhängig davon nutzbar.
- **Nachweis:** Versionierte externe Verträge und Konformitätstests gegen die tatsächlich verfügbare BLF-Version.

### LH-RB-03 — Kubernetes

- **Art:** technisch
- **Vorgabe:** Kubernetes ist als Zielumgebung in den Minor-Versionen zu unterstützen, die das Kubernetes-Projekt zum
  Zeitpunkt eines Releases pflegt. Ein Sidecar allein gilt nicht als Sicherheitsgrenze; insbesondere ist der gemeinsame
  Netzwerk-Namespace des Pods zu berücksichtigen.
- **Nachweis:** Deployment- und Umgehungstests je unterstützter Version einschließlich alternativer Ports und interner
  Aufrufwege.

### LH-RB-04 — Lizenz

- **Art:** rechtlich
- **Vorgabe:** Es gilt die MIT-Lizenz in Anlehnung an die IDA-Projekte.
- **Nachweis:** Lizenzprüfung.

### LH-RB-05 — Plattform

- **Art:** technisch
- **Vorgabe:** Der wiederverwendbare Kern ist in Anlehnung an die IDA-Projekte in Kotlin/JVM umgesetzt. Jedes Release
  unterstützt die zwei jüngsten JDK-LTS-Versionen sowie die aktuelle und die vorherige Kotlin-Minor-Version.
- **Nachweis:** Build-/Kompatibilitätsmatrix der unterstützten Laufzeitversionen.

### LH-RB-06 — Hexagonale Architektur

- **Art:** technisch
- **Vorgabe:** Das Framework folgt der hexagonalen Architektur. Kern und Anwendungsschicht enthalten kein Produkt, kein
  Transportprotokoll und kein Anwendungsframework und hängen von keinem Adapter ab. Aufrufe von außen erreichen sie nur
  über Driving Ports, Aufrufe nach außen verlassen sie nur über Driven Ports. Adapter hängen von Ports ab, nicht
  voneinander; Modulzyklen und Abhängigkeiten von Open IAM, Open NET oder Open PAM bestehen im Kern und in der
  Anwendungsschicht nicht. Beide sind ohne Server, Broker, Cluster und BLF nutzbar. Ein Anwender kann eigene Adapter
  ohne Änderung des Frameworks einbinden. Der Driving Port für Zugriffe ist protokollneutral; ein weiteres
  Eingangsprotokoll erfordert nur einen weiteren Adapter. Protokollunabhängige Pflichtprüfungen und ihre Reihenfolge
  liegen in der Anwendungsschicht; ihre Ports bieten keine Möglichkeit, eine davon auszulassen. Protokollgebundene
  Pflichtprüfungen liegen im Driving Adapter, der sie als Fähigkeit nachweist, bei der eingebetteten Integration auch im
  Server der Anwendung mit dem Nachweis nach LH-FA-16. Ohne diese Nachweise wird ein Schutzprofil, das die Prüfungen
  braucht, nicht freigegeben. Adaptercode ist vertrauenswürdiger, vom Betreiber zugelassener Bestandteil der
  Komposition, keine Sandbox.
- **Nachweis:** Automatisierte Prüfung der Abhängigkeitsrichtung; unabhängiger Nutzer, der das Framework im eigenen
  Prozess mit einem außerhalb des Projekts entwickelten Testadapter einbindet; eine Komposition mit zwei verschiedenen
  Driving Adaptern nebeneinander, die dieselben protokollunabhängigen Vertragsfälle bestehen; Negativfall mit einem
  Adapter ohne nachgewiesene Pflichtfähigkeit, dessen Schutzprofil nicht freigegeben wird; Prüfung des öffentlichen
  Vertrags der Ports darauf, dass keine Pflichtprüfung abwählbar ist.

---

## 5. Globale Out-of-Scope-Punkte

- Benutzer-, Passwort-, Rollen- und Identitätslebenszyklusverwaltung sowie Genehmigungsprozesse und Provisionierung.
- Eigener Identity Provider, eigener allgemeiner PDP oder redundante BLF-Policy-Implementierung.
- Eigene Firewall, Netzwerk-Governance, Secret Vault, privilegierte Session-Vermittlung oder Credential-Rotation.
- Ersatz fachlicher und transaktionaler Sicherheitsprüfungen im Backend.
- Garantierter sofortiger Entzug bereits ausgestellter Offline-Tokens ohne geeigneten zusätzlichen Mechanismus.
- Garantierte Rücknahme bereits ausgeführter Aktionen oder bereits offengelegter Daten.
- Produktspezifische Adapter und deren Zertifizierung, soweit keine Referenzkomposition sie braucht.
- Festlegung auf Envoy, Istio, Spring Boot oder Micronaut als zwingende Implementierung.

## 6. Glossar

| Begriff               | Bedeutung im Lastenheft                                                            |
| --------------------- | ---------------------------------------------------------------------------------- |
| PEP                   | Policy Enforcement Point; setzt Zugriffsentscheidungen technisch durch             |
| PDP                   | Policy Decision Point; ermittelt Zugriffsentscheidungen                            |
| Principal             | Durch Aussteller und Kennung eindeutig gebundene Identität eines Aufrufers oder einer technischen Komponente, auch des PEP |
| Subjekt | Person oder Workload, über deren Zugriff entschieden wird; nicht notwendig der Aufrufer |
| Schutzprofil | Tokenprofil, Profil mit externer Entscheidung oder BLF-Profil: festgelegte Kombination aus Nachweisprüfung, Entscheidungsweg, Auflagen und Fristen; die Schutzkonfiguration ordnet es Schutzbereichen zu |
| Pflichtprofil | Schutzprofil, ohne dessen Abnahme Open PEP nicht abgenommen ist |
| Pflichtfall | Akzeptanzkriterium aus LH-FA-01 bis LH-FA-23, das auf ein Schutzprofil oder eine Komposition anwendbar ist; im BLF-Profil zusätzlich die Vertragsfälle aus LH-FA-19. Fordert ein Kriterium das Bestehen von Pflichtfällen, sind die übrigen anwendbaren Pflichtfälle unter den dort genannten Bedingungen gemeint |
| Vertragsfall | Prüffall mit Aufbau und erwartetem Ergebnis, der einen Pflichtfall oder die Zusage eines externen Vertrags nachweist |
| Zugriff | Eine Anfrage samt ihrer Antwort; eine WebSocket-Verbindung oder ein gRPC-Aufruf einschließlich seines Stroms zählt als ein Zugriff |
| Schutzbereich         | Menge der Ressourcen, Aktionen und Aufrufwege mit definiertem Schutzvertrag        |
| Auflage               | Bedingung oder Maßnahme einer Zugriffsentscheidung; Pflichtauflage, soweit die Entscheidung sie als verpflichtend kennzeichnet |
| Sidecar               | Begleitcontainer im selben Pod wie die geschützte Anwendung                        |
| BLF                   | Business Logic Framework, generische Grundlage der IDA-Projekte                    |
| BLF-Eröffnung | Nur im BLF-Profil: Vorgang, mit dem der BLF einen Zugriff verbindlich als eröffnet führt; kein wiederholbarer Prüfschritt |
| BLF-Orakel | Vom BLF-Vertrag vorgegebenes erwartetes Ergebnis eines Vertragsfalls |
| Selbst verwaltete Ablage | Ablage für Durchsetzungsnachweise oder Betriebslogs, in der Open PEP Schreiben, Lesen und Löschen selbst steuert; jede sonstige ist eine andere Ablage, auch die Logausgabe an die Plattform |
| Framework | Kern, Anwendungsschicht, Ports, Adapter, Testkit und Prüfbibliothek; ohne Komposition nicht lauffähig |
| Driving Port | Schnittstelle des Frameworks, über die Aufrufe von außen den Kern erreichen |
| Driven Port | Schnittstelle, über die das Framework ein System außerhalb nutzt |
| Adapter | Umsetzung oder Nutzung eines Ports für ein Produkt, Protokoll oder Anwendungsframework |
| Komposition | Auswahl und Verbindung von Adaptern mit dem Kern, als eigenes Programm oder als Teil der geschützten Anwendung |
| Testkit | Wiederverwendbare Vertragsfälle zum Nachweis von Adaptern und Kompositionen, mit simuliertem Ziel |
| Referenzkomposition | Vom Projekt gelieferte Komposition, an der die Abnahme nachgewiesen wird |
| Offene Exposition     | Zugriffsmöglichkeit, deren Beendigung oder Begrenzung nicht nachgewiesen ist       |
| Durchsetzungsnachweis | Nachweis der tatsächlich durchgeführten Schutzmaßnahme, nicht nur der Entscheidung |

## 7. Historie

Ab Status `Accepted` entsteht jede Vertragsänderung einschließlich neuer Anforderungen ausschließlich aus einem Change
Request. Sie erfordert eine neue Versionsnummer nach den Konventionen des Repositorys und einen Historieneintrag mit
externem CR-Verweis. Tatsachenberichtigungen ohne Änderung einer Anforderung werden als solche mit Verweis `—`
gekennzeichnet. Bei identischem Auftraggeber und Entwickler erfolgt die Vertragsänderung in einem eigenen Commit vor der
Umsetzung; der Verweis benennt diesen Vorgang. Keine ADR-, Slice-, Wellen- oder Spezifikationsverweise in der Historie.
Zurückgezogene Anforderungen behalten ihre ID. Vor `Accepted` sind Änderungen ohne CR und Historieneintrag zulässig.

| Version | Datum      | Änderung         | Verweis |
| ------- | ---------- | ---------------- | ------- |
| 0.1.0   | 2026-12-31 | Initiale Fassung | —       |
| 1.0.0   | 2027-01-01 | Erste vom Auftraggeber angenommene Fassung | — |
| 1.1.0   | 2027-01-01 | Auftraggeber setzt das Lastenheft auf `Draft` zurück; Entwurf bis zur nächsten Annahme | — |
