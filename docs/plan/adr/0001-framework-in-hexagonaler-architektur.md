# ADR-0001: Framework in hexagonaler Architektur statt fertigem Werkzeug

**Status:** Accepted

**Datum:** 2026-12-31

**Autor:** Claude (Architect)

**Bezug:** [`LH-RB-06`](../../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--austauschbare-entscheidungsinstanzen),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--weitergabe-des-sicherheitskontexts),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--audit-und-durchsetzungsnachweis),
[`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--deployment-und-komposition),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--protokoll--und-adapterkonformität),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--http-protokollsicherheit),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--datenschutz),
[`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--austauschbarkeit)

**Schärft:** [`ARC-001` bis `ARC-008` und `ARC-021`](../../../spec/architecture.md#1-komponenten-übersicht),
[`architecture.md` §2](../../../spec/architecture.md#2-schichten-und-constraints),
[`ARC-009` bis `ARC-020` und `ARC-022` bis `ARC-026`](../../../spec/architecture.md#3-externe-abhängigkeiten)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Open PEP soll vor sehr verschiedenen Anwendungen durchsetzen: als Sidecar, als eigenständiger Proxy und eingebettet
([`LH-FA-16`](../../../spec/lastenheft.md#lh-fa-16--deployment-und-komposition)), mit lokaler oder externer Entscheidung
([`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--austauschbare-entscheidungsinstanzen)). Welches Protokoll am Eingang
gebraucht wird, weiß nur, wer die Anwendung betreibt: HTTP/1.1, HTTP/2, gRPC oder ein Filter in der Anwendung. Zu
entscheiden ist, ob das Projekt ein fertiges Werkzeug mit fester Auswahl liefert oder ein Framework, aus dem Nutzer ihre
Lösung zusammensetzen.

Annahmen, mit denen die Entscheidung steht und fällt:

- Die Pflichtprüfungen eines Zugriffs sind überwiegend unabhängig vom Protokoll. Gebunden sind nur Prüfungen der
  Nachricht selbst ([`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--http-protokollsicherheit)).
- Nutzer brauchen verschiedene Eingangsprotokolle, und einige schreiben eigene Adapter.
- Open IAM, Open NET und Open PAM sind ebenfalls Frameworks; wer sie einsetzt, kennt Ports, Adapter und Komposition.

## Entscheidung

Wir wählen **ein Framework in hexagonaler Architektur, dessen Adapter der Nutzer selbst wählt, mit Referenzkompositionen
als lauffähigem Nachweis**.

1. **Hexagon ohne Protokoll und Produkt.** Kern und Anwendungsschicht kennen nur Driving und Driven Ports
   ([`architecture.md` §2](../../../spec/architecture.md#2-schichten-und-constraints)).
2. **Freie Wahl des Eingangs.** Der Port für Zugriffe
   ([`ARC-009`](../../../spec/architecture.md#3-externe-abhängigkeiten)) ist protokollneutral. Jedes Protokoll ist ein
   Driving Adapter davor. Eine Komposition bindet einen oder mehrere, auch eigene.
3. **Geteilte Pflichtprüfungen.** Protokollunabhängige Prüfungen führt die Anwendungsschicht, protokollgebundene der
   Driving Adapter. Er weist sie als Fähigkeit nach; was bei der eingebetteten Integration der Server der Anwendung
   prüft, wird mit der Komposition nachgewiesen; fehlt der Nachweis, gibt das betroffene Schutzprofil nichts frei.
4. **Geliefert werden** Bibliotheken, das Testkit, HTTP-Adapter für HTTP/1.1 und HTTP/2 über TLS, ein Filter für die
   eingebettete Integration, je ein Adapter für die lokale und für eine externe Entscheidungsinstanz, die übrigen
   Adapter der Referenzkompositionen, eine einfache selbst verwaltete Nachweisablage, eine Prüfbibliothek für das
   Backend und die drei Referenzkompositionen. Der Adapter für den BLF gehört zum BLF-Profil. Ein gRPC-Adapter ist
   optional.
5. **Adaptercode ist vertrauenswürdig** und wird nicht isoliert. Wer eine Komposition bildet, verantwortet die Auswahl
   und weist die Vertragsfälle nach.
6. **Der Modulschnitt folgt den Nutzern**, wie in
   [`architecture.md` §2](../../../spec/architecture.md#2-schichten-und-constraints) aufgeführt.

## Verglichene Alternativen

Regeln dieser Sektion: **mindestens drei Optionen mit Pro/Contra** — „nichts
tun" ist eine davon. Eine ADR ohne Alternativen ist ein Postulat, kein
Entscheidungsprotokoll, und im Review nicht verteidigbar (Baseline-Regelwerk
`modul-04-adrs.md` §Ziel-Form: ADR (MADR)).

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: kein vorgegebener Schnitt, der erste Proxy bestimmt die Struktur | Schnellster Anfang | HTTP dringt in die Prüfungen ein; die eingebettete Integration und jedes weitere Protokoll brauchen dann eine zweite Umsetzung derselben Regeln |
| B — Fertiges Werkzeug: ein konfigurierbarer Proxy | Sofort betreibbar; eine Abnahme gilt für alle Nutzer; kleinste Angriffsfläche durch fremden Code | Das Projekt entscheidet über Protokolle und Produkte; eigene Anbindungen gehen nur über Änderungen am Werkzeug; nicht einbettbar |
| C — Erweiterungen für einen vorhandenen Proxy | Protokollbehandlung und Leistung sind erprobt | Bindung an ein Produkt, die das Lastenheft ausschließt; eingebettete Integration nicht möglich |
| D — Reines Framework ohne lauffähige Komposition, wie bei Open NET | Kleinster Lieferumfang | Umgehungsschutz und Latenz sind nur an einem laufenden Programm nachweisbar; jeder Nutzer beginnt ohne Vorbild |
| **E — Framework mit Referenzkompositionen (gewählt)** | Nutzer wählen Protokoll und Produkte selbst; dieselben Regeln in jeder Variante; Abnahme an echten Programmen | Nutzer eigener Kompositionen tragen Auswahl und Nachweis; öffentliche Ports müssen stabil bleiben |

## Konsequenzen

- Positiv: Ein neues Eingangsprotokoll ist ein neuer Adapter, ohne Änderung an Kern und Anwendungsschicht.
- Positiv: Wer nur ein Protokoll braucht, bindet nur dieses ein.
- Positiv: Der Kern ist ohne Netzwerk testbar.
- Negativ: Eine Abnahme der Referenzkompositionen gilt nicht für eigene Kompositionen.
- Negativ: Ein fehlerhafter Driving Adapter kann eine protokollgebundene Prüfung falsch ausführen. Das Testkit deckt
  bekannte Fälle auf, es isoliert nicht.
- Negativ: Der protokollneutrale Port muss auch Fähigkeiten tragen, die nicht jedes Protokoll hat, etwa das Beenden
  eines laufenden Stroms.
- Folgepflicht: Mit dem ersten Code entstehen die Prüfungen des nächsten Abschnitts und ihre Einträge im Gate-Index.

## Fitness Function (falls maschinell prüfbar)

Die Regeln bekommen mit dem ersten Code ein Target.

| Tooling | Regel | Make-Target |
|---|---|---|
| Architekturtest (Werkzeug offen) | Nur die Abhängigkeiten der Schichttabelle in [`architecture.md` §2](../../../spec/architecture.md#2-schichten-und-constraints); keine Zyklen, kein Adapter hängt von einem anderen ab | noch keines, Folgepflicht |
| Architekturtest (Werkzeug offen) | Kern, Ports und Anwendungsschicht importieren kein Transportprotokoll, kein Produkt und keine Schnittstelle des BLF | noch keines, Folgepflicht |
| Vertragsfälle des Testkits | Zwei verschiedene Driving Adapter bestehen dieselben protokollunabhängigen Fälle; ein Adapter ohne nachgewiesene Pflichtfähigkeit gibt nichts frei | noch keines, Folgepflicht |

## Re-Evaluierungs-Trigger

Regeln dieser Sektion: **jede ADR trägt einen Trigger** — eine beobachtbare
Bedingung — oder ausdrücklich *permanent*. Ohne Trigger gilt die Entscheidung
unbefristet weiter, auch wenn ihre Voraussetzung weg ist (Baseline-Regelwerk
`modul-04-adrs.md` §Kernidee (Modul 4)).

Eine dieser Bedingungen genügt:

- Ein weiterer Driving Adapter ist nur mit einer Änderung an Kern oder Anwendungsschicht umsetzbar.
- Eine Referenzkomposition hält die Grenzwerte aus
  [`LH-QA-02`](../../../spec/lastenheft.md#lh-qa-02--performance-und-skalierung) wegen der Schichtung nicht ein.
- Ein Nutzer muss Adapter einbinden, denen er nicht vertraut; dann braucht es eine Isolation.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-31 | Proposed | — |
| 2027-01-01 | Accepted durch den Auftraggeber (`pt9912`) | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
