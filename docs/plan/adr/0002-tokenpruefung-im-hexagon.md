# ADR-0002: Tokenprüfung im Hexagon mit der Kryptografie des JDK

**Status:** Accepted

**Datum:** 2027-01-02

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--providerneutrale-authentisierung),
[`LH-RB-01`](../../../spec/lastenheft.md#lh-rb-01--externer-identity-provider),
[`LH-RB-06`](../../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur),
[ADR-0001](0001-framework-in-hexagonaler-architektur.md)

**Schärft:** [`LH-FA-02.a`](../../../spec/specification.md#lh-fa-02a--prüfung-der-token-signatur),
[`SPEC-024`](../../../spec/specification.md#3-defaults-und-konstanten),
[`ARC-002`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-013`](../../../spec/architecture.md#3-externe-abhängigkeiten)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Jedes Schutzprofil prüft signierte JWT-Access-Tokens
([`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--providerneutrale-authentisierung)).
Die Prüfung gilt für jedes Eingangsprotokoll gleich und darf nicht abwählbar sein
([`LH-RB-06`](../../../spec/lastenheft.md#lh-rb-06--hexagonale-architektur)). Zu entscheiden ist, wo sie läuft und
womit:
Die Anwendungsschicht importiert bisher nur eine kurze Liste der Standardbibliothek ohne Kryptografie.

Annahmen, mit denen die Entscheidung steht und fällt:

- Das JDK enthält alle zulässigen Verfahren aus `SPEC-024`.
- Gebraucht wird nur die kompakte, signierte Form; verschlüsselte Tokens sind nicht gefordert.

## Entscheidung

Wir wählen **die Prüfung in der Anwendungsschicht mit der Kryptografie des JDK und einem eigenen, strengen JSON-Leser**.

1. Der Port für Vertrauensanker liefert nur Schlüssel. Ob ein Token gilt, entscheidet allein die Anwendungsschicht.
2. Die Anwendungsschicht darf `KeyFactory`, `PublicKey`, `Signature` und `SignatureException` aus `java.security` sowie
   die Pakete `interfaces` und `spec` darunter importieren, sonst nichts daraus. Für
   Kern und Ports bleibt `java.security` gesperrt.
3. Das Framework bindet für Tokens keine fremde Bibliothek ein.

## Verglichene Alternativen

Regeln dieser Sektion: **mindestens drei Optionen mit Pro/Contra** — „nichts
tun" ist eine davon. Eine ADR ohne Alternativen ist ein Postulat, kein
Entscheidungsprotokoll, und im Review nicht verteidigbar (Baseline-Regelwerk
`modul-04-adrs.md` §Ziel-Form: ADR (MADR)).

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: Die Anwendungsschicht bleibt ohne Kryptografie | keine Änderung der Importliste | kein Zugriff ist möglich; LH-FA-02 bleibt offen |
| B — Driven Port, der fertige Ergebnisse liefert; ein Adapter prüft mit einer JOSE-Bibliothek | erprobter Code; Kryptografie außerhalb des Hexagons | ein fehlerhafter oder fremder Adapter kann die Pflichtprüfung auslassen, und niemand bemerkt es |
| C — JOSE-Bibliothek in der Anwendungsschicht | erprobter Code; viele Formate | ein Produkt im Hexagon, gegen LH-RB-06; jede Anwendung erbt Abhängigkeit und Lücken; mehr Formate als erlaubt |
| **D — JDK und eigener JSON-Leser (gewählt)** | nicht abwählbar; keine Abhängigkeit; nur die erlaubten Verfahren sind darstellbar | eigener sicherheitskritischer Code, der geprüft und gepflegt werden muss |

## Konsequenzen

- Positiv: Jeder Adapter und jedes Protokoll bekommt dieselbe Prüfung.
- Positiv: `none`, symmetrische Verfahren und Schlüssel aus dem Token sind nicht darstellbar.
- Negativ: Für Fehler in JSON-Leser und Tokenprüfung haftet dieses Projekt selbst.
- Negativ: Ein neues Verfahren braucht eine Änderung im Kern und in `SPEC-024`.
- Folgepflicht: Das Testkit liefert die Negativfälle aus LH-FA-02 auch für fremde Kompositionen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check | Aus `java.security` sind in der Anwendungsschicht nur die Typen aus Nr. 2 erlaubt, in Kern, Ports und Kontextprüfung keiner | `make architecture-check` |
| Negativbeispiele | `java.security.KeyStore` in der Anwendungsschicht und `java.security.Signature` in den übrigen Modulen sind rot | `make architecture-fixtures` |

## Re-Evaluierungs-Trigger

Regeln dieser Sektion: **jede ADR trägt einen Trigger** — eine beobachtbare
Bedingung — oder ausdrücklich *permanent*. Ohne Trigger gilt die Entscheidung
unbefristet weiter, auch wenn ihre Voraussetzung weg ist (Baseline-Regelwerk
`modul-04-adrs.md` §Kernidee (Modul 4)).

Eine dieser Bedingungen genügt:

- Ein Schutzprofil verlangt verschlüsselte Tokens oder ein Verfahren, das das JDK nicht enthält.
- Eine Sicherheitslücke im eigenen JSON-Leser oder in der Tokenprüfung wird bekannt.
- Die Tokenprüfung verhindert, dass eine Referenzkomposition die Grenzwerte aus LH-QA-02 einhält.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2027-01-02 | Proposed | — |
| 2027-01-02 | Accepted durch den Auftraggeber | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
