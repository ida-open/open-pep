# Open PEP

[English](README.md) | **Deutsch**

Open PEP ist ein einbettbares Framework, das Zugriffsentscheidungen vor Anwendungen und APIs durchsetzt, derzeit in der
Spezifikationsphase. Es soll prüfen, wer aufruft, eine Entscheidung einholen, nur Erlaubtes durchlassen und festhalten,
was tatsächlich durchgesetzt wurde. Das Protokoll am Eingang und die Entscheidungsinstanz wählen die Nutzer selbst,
indem sie Adapter auswählen. Geplant sind Bibliotheken für Kotlin/JVM; ein eigener Server ist für den fachlichen Kern
nicht nötig.

Open PEP gehört zu IDA (Identity Driven Architecture). PEP steht für Policy Enforcement Point.

> **Stand: frühe Entwicklung. Es gibt noch keine nutzbare Funktion und kein Release.** Das Lastenheft ist angenommen,
> Spezifikation und Architektur liegen vor. Alle Fähigkeiten unten beschreiben das Ziel. Die Projektdokumente sind auf
> Deutsch verfasst.

## Warum Open PEP?

Viele Anwendungen bauen ihre Zugriffsprüfung selbst, jede ein wenig anders. Eine Entscheidungsinstanz kann beantworten,
ob ein Zugriff erlaubt ist, aber die Antwort allein hält niemanden auf: Etwas muss sie durchsetzen, auf jedem Weg zur
Anwendung und auch dann, wenn ein Dienst ausfällt oder ein Recht entzogen wird. Open PEP soll diesen Teil einmal
übernehmen, mit denselben Regeln für jedes Protokoll und jede Betriebsform.

## Kerngedanke

1. **Prüfen:** Jeder Aufruf wird einer geschützten Ressource und Aktion zugeordnet und sein Token geprüft. Vom Client
   gesendete Header begründen keine Rechte.
2. **Entscheiden:** Eine lokale oder externe Entscheidungsinstanz entscheidet über genau diesen Zugriff. Eine eigene
   allgemeine Policy Engine enthält Open PEP nicht.
3. **Durchsetzen:** Weitergeleitet wird nur mit gültiger Erlaubnis und erfüllten Vorbedingungen.
4. **Nachweisen:** Entscheidung, Weiterleitung und Ergebnis werden getrennt festgehalten. Eine Erlaubnis allein gilt
   nicht als Nachweis der Durchsetzung.

Im Zweifel gibt es keinen Zugriff: Fehlt eine erforderliche Prüfung, eine Entscheidung oder ein Nachweis, wird der
Aufruf verweigert. Einen Rückfall auf ein schwächeres Profil gibt es nicht.

## Ein Framework mit freier Wahl der Adapter

Open PEP folgt der hexagonalen Architektur. Der Kern kennt weder Protokolle noch Produkte; beides wird über Ports
angeschlossen.

| Seite | Was dort angeschlossen wird | Beispiele |
|---|---|---|
| Driving Adapter | wie Aufrufe eingehen | HTTP/1.1 und HTTP/2, gRPC, ein Filter in der Anwendung |
| Driven Adapter | was Open PEP nutzt | Identity Provider, Entscheidungsinstanz, Ziel, Ablage für Nachweise |

Eine Komposition wählt Adapter aus und verbindet sie mit dem Kern. Mehrere Driving Adapter können nebeneinander laufen,
und Nutzer können eigene ergänzen, ohne das Framework zu ändern. Das Projekt selbst soll liefern:

- Adapter für HTTP/1.1 und HTTP/2 über TLS sowie einen Filter zum Einbetten; ein gRPC-Adapter ist optional
- je einen Adapter für eine lokale und für eine externe Entscheidungsinstanz
- drei Referenzkompositionen: Sidecar, eigenständiger HTTP-Proxy und eingebettete Integration
- ein Testkit mit Vertragsfällen für Adapter und Kompositionen
- eine Bibliothek, mit der die geschützte Anwendung den weitergegebenen Sicherheitskontext prüft
- eine einfache Ablage für Nachweise mit Aufbewahrungsfristen und Leseprotokoll

Adaptercode läuft im selben Prozess und muss vertrauenswürdig sein. Wer eine eigene Komposition bildet, verantwortet die
Auswahl und den Nachweis, dass sie die Vertragsfälle erfüllt.

## Was es können soll

- **Authentisierung:** signierte JWT-Access-Tokens beliebiger OAuth-2.0-/OIDC-Provider prüfen
- **Autorisierung:** Rollen und Claims lokal auswerten oder eine externe Entscheidungsinstanz fragen
- **Auflagen:** Bedingungen vor, während und nach dem Zugriff durchsetzen oder verweigern, wenn die Fähigkeit fehlt
- **Gültigkeit und Entzug:** Zugriffe mit dem Ende ihrer Gültigkeit beenden; melden, wenn ein Ende nicht nachweisbar ist
- **Keine Umgehung:** Schutz nur dann als wirksam melden, wenn nachgewiesen ist, dass kein unbefugter Weg zum Ziel
  besteht
- **HTTP-Sicherheit:** mehrdeutige oder widersprüchliche Nachrichten abweisen, bevor sie das Ziel erreichen
- **Mandantentrennung:** Konfiguration, Entscheidungen und Nachweise je Mandant getrennt halten
- **Audit:** nachvollziehbare Nachweise ohne Tokens oder Secrets

Nicht dazu gehören Anmeldung, Benutzer- und Rollenverwaltung, eine allgemeine Policy Engine, eine Firewall, ein Secret
Vault und die fachlichen Prüfungen der geschützten Anwendung. Bereits ausgeführte Aktionen kann Open PEP nicht
rückgängig machen. Umfang und Grenzen legt das [Lastenheft](spec/lastenheft.md) fest.

## Einordnung

- **BLF (Business Logic Framework):** die fachdomänenneutrale Grundlage der IDA-Projekte, veröffentlicht von
  [Open IAM](https://github.com/ida-open/open-iam). Zugriffsentscheidungen des BLF werden über ein eigenes Schutzprofil
  unterstützt. Es ist optional: Open PEP soll auch ohne BLF funktionieren.
- **Open IAM, [Open NET](https://github.com/ida-open/open-net) und [Open PAM](https://github.com/ida-open/open-pam):**
  keine Abhängigkeiten des Kerns.
- **Produktadapter:** können in eigenen Projekten gegen die öffentlichen Ports entstehen.

## Stand des Projekts

- Das [Lastenheft](spec/lastenheft.md) ist vom Auftraggeber angenommen (Version 1.0.0). Die Lastwerte sind
  noch nicht gemessen.
- Die [Spezifikation](spec/specification.md) behandelt die Anbindung an den BLF und die Standardwerte der Grenzen.
- Die [Architektur](spec/architecture.md) beschreibt Komponenten, Ports, Abläufe und Fehlerverhalten.
- Die Wahl eines Frameworks in hexagonaler Architektur ist eine
  [angenommene Architekturentscheidung](docs/plan/adr/0001-framework-in-hexagonaler-architektur.md).
- Die [Roadmap](docs/plan/planning/in-progress/roadmap.md) ordnet die geplante Arbeit; der Aufbau des
  Builds läuft.
- `make gates` prüft die benötigten Werkzeuge, die Dokumente und die Integrität der mitgelieferten Regeln und Vorlagen
  für den Entwicklungsprozess (`.harness/baseline/`), und es baut und testet den Code.

## Mitarbeiten

Gebraucht wird Linux auf x86_64 mit `bash` ab 4.0, `git`, GNU `make`, `sha256sum`, `curl` und `tar`. Die
folgenden Schritte brauchen kein Docker.

```bash
make dcheck-fetch    # holt das Prüfwerkzeug für die Dokumente, braucht einmalig Netz
make build-fetch     # holt gepinntes JDK, Gradle, a-check und Bibliotheken, braucht einmalig Netz
make hooks-install   # aktiviert den commit-msg-Hook
make gates           # läuft ohne Netz
```

Jede Commit-Message muss die betroffene Anforderung oder Architekturentscheidung nennen, etwa `LH-FA-01` aus dem
Lastenheft; der Hook prüft, ob eine Kennung vorhanden ist. Regeln und Arbeitsweise stehen in
[`AGENTS.md`](AGENTS.md) und [`harness/README.md`](harness/README.md), alle Targets zeigt `make help`.

Beide README-Fassungen haben denselben Inhalt und werden gemeinsam geändert.

## Lizenz

[MIT](LICENSE)
