# Roadmap

**Format-Regel:** Die Roadmap ist eine Reihenfolge von **Wellen**,
keine Reihenfolge von Terminen (siehe
Baseline-Regelwerk `modul-06-roadmap.md`).
Termine werden — falls überhaupt — als Konsequenz der Wellen-Schätzung
gezeigt, nicht als Treiber.

---

## Offene Wellen

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte — *Offene Wellen* ist **derivativ**: Der
Zustand sind die flachen Welle-Dateien; woran gearbeitet wird, sagt das
`Welle:`-Feld der Slices in `in-progress/`. Ziel, Trigger und
Closure-Kriterien stehen in der Welle-Datei, nicht hier.

Keine.

Nichts in Arbeit.

## Nächste Wellen

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte, Bullet *Nächste Wellen* — die geordnete
Vorschau: je Zeile Welle, Trigger als beobachtbare Bedingung, wichtigste Slices
und geschätzter Aufwand (S/M/L, kein Termin).

| Welle | Trigger | Wichtigste Slices | Geschätzter Aufwand |
|---|---|---|---|
| wave-002-kern-tokenprofil | wave-001-baugrund geschlossen | Ressourcenbindung und Sicherheitskontext (LH-FA-01, LH-FA-03); Tokenprüfung mit externem Identity Provider (LH-FA-02, LH-RB-01); lokale Entscheidung (LH-FA-04, LH-FA-05); Durchsetzung, Gültigkeit und Fehlerverhalten (LH-FA-07, LH-FA-12, LH-FA-13); Zeitgrenze der Entscheidung (LH-QA-03); Fähigkeitsnachweis der Driving Adapter (LH-RB-06); Mandantentrennung (LH-FA-17); Testkit mit simuliertem Ziel (LH-FA-19, LH-FA-24) | L |
| wave-003-http-proxy | wave-002-kern-tokenprofil geschlossen | HTTP-Adapter für HTTP/1.1 und HTTP/2 (LH-FA-20); Zielbindung und TLS (LH-FA-22); Schutz der Antworten (LH-FA-23); Grenzen (LH-QA-08); Referenzkomposition Proxy (LH-FA-16) | L |
| wave-004-nachweis-und-betrieb | wave-002-kern-tokenprofil geschlossen | Nachweise, Prüfung und selbst verwaltete Ablage (LH-FA-15, LH-QA-04); Konfigurationsstände (LH-FA-14); Bereitschaft und Wiederanlauf (LH-FA-18); Verwaltungsschnittstellen (LH-FA-21); Beobachtbarkeit (LH-QA-07) | L |
| wave-005-sidecar-und-einbettung | wave-003-http-proxy und wave-004-nachweis-und-betrieb geschlossen | Referenzkompositionen Sidecar und eingebettete Integration (LH-FA-16, LH-RB-03); Nichtumgehbarkeit (LH-FA-09); Weitergabe des Kontexts mit Prüfbibliothek (LH-FA-10); fachliche Autorisierung (LH-FA-11) | L |
| wave-006-externe-entscheidung | wave-003-http-proxy und wave-004-nachweis-und-betrieb geschlossen | Adapter der externen Entscheidungsinstanz (LH-FA-05); Auflagen (LH-FA-08); Entzugssignale und Replikate (LH-FA-12) | M |
| wave-007-abnahme | wave-005-sidecar-und-einbettung und wave-006-externe-entscheidung geschlossen; Referenzprozessor vom Auftraggeber festgelegt | Pflichtfälle je Paar aus Schutzprofil und Referenzkomposition (LH-QA-01); Lasttest (LH-QA-02); Ausfall- und Entzugstests (LH-QA-03); Austauschbarkeit über beide Entscheidungswege (LH-QA-05); Release-Gates mit SBOM, Lizenzprüfung und Nachweis der unterstützten Laufzeiten (LH-QA-06, LH-RB-04, LH-RB-05) | M |
| wave-008-blf-profil | wave-005-sidecar-und-einbettung und wave-006-externe-entscheidung geschlossen; in Open IAM liegen `slice-828`, `slice-539` und `slice-540` in `done/` | BLF-Profil in der eingebetteten Integration: BLF-Adapter und Lebenszyklus (LH-FA-06, LH-FA-07, LH-FA-12); Vertragsfälle des BLF (LH-FA-19, LH-RB-02) | L |
| wave-009-blf-fernzugriff | wave-008-blf-profil geschlossen; `slice-001` in `done/`; Open IAM hat Gegenstelle und Client veröffentlicht | BLF-Profil in Sidecar und HTTP-Proxy über die entfernte Verbindung (LH-FA-06, LH-FA-16); Vertragsfälle darüber (LH-FA-19) | M |

Die Slices werden bei Eröffnung der jeweiligen Welle geschnitten; die Spalte nennt bis dahin ihren Inhalt. wave-003 und
wave-004 sowie wave-005 und wave-006 können nebeneinander laufen.

## Meilensteine

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Welle ≠ Meilenstein ≠ Release.

| Meilenstein | Welle(n) | Trigger | Status |
|---|---|---|---|
| M1 — Open PEP als Ganzes abgenommen | wave-001 bis wave-007 | Auftraggeber bestätigt die Abnahme nach Lastenheft §1: Tokenprofil in allen drei Referenzkompositionen | offen |
| M2 — Profil mit externer Entscheidung abgenommen | wave-006, wave-007 | Auftraggeber bestätigt die Abnahme in mindestens einer Referenzkomposition | offen |
| M3 — Erstes Release | wave-007 | Tag gesetzt und Artefakte veröffentlicht, nach M1 | offen |
| M4 — BLF-Profil abgenommen | wave-008 | Auftraggeber bestätigt die Abnahme in mindestens einer Referenzkomposition | offen |

## Abhängigkeitsgraph

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte, Bullet *Nächste Wellen* — die Abhängigkeit
steht als beobachtbare Bedingung in der `Trigger`-Spalte **und** als gerichtete
Kante hier; eine Welle, die ohne fertige Vorgängerin nicht starten kann, ist
eine Phantom-Welle.

```mermaid
flowchart LR
    W1[wave-001 Baugrund]
    W2[wave-002 Kern und Tokenprofil]
    W3[wave-003 HTTP-Proxy]
    W4[wave-004 Nachweis und Betrieb]
    W5[wave-005 Sidecar und Einbettung]
    W6[wave-006 Externe Entscheidung]
    W7[wave-007 Abnahme]
    W8[wave-008 BLF-Profil]
    W9[wave-009 BLF-Fernzugriff]

    W1 --> W2
    W2 --> W3
    W2 --> W4
    W3 --> W5
    W4 --> W5
    W3 --> W6
    W4 --> W6
    W5 --> W7
    W6 --> W7
    W5 --> W8
    W6 --> W8
    W8 --> W9
```

## Abgeschlossene Wellen

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

| Welle | Ergebnis |
|---|---|
| wave-001-baugrund | [Ergebnisnotiz](../done/wave-001-baugrund-results.md) |

## Historische Trigger-Verschiebungen

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte, Bullet *Historische Trigger-Verschiebungen*
— das Drift-Log: jede Umplanung mit Datum, Änderung, Grund. Leer heißt starre
Roadmap, jede Zeile voll heißt treibende.

| Datum | Änderung | Grund |
|---|---|---|
| 2027-01-01 | wave-008-blf-profil auf die eingebettete Integration begrenzt, Sidecar und HTTP-Proxy nach wave-009-blf-fernzugriff verschoben | Die entfernte Verbindung entsteht in Open IAM erst nach `slice-539` und `slice-540`, ohne Termin |
| 2027-01-01 | `slice-006` in wave-001-baugrund ergänzt | Der Auftraggeber möchte die Module unter `modules/`, bevor Adapter und Kompositionen dazukommen |
| 2027-01-01 | wave-002-kern-tokenprofil um die Zeitgrenze der Entscheidung und den Fähigkeitsnachweis der Driving Adapter ergänzt | `slice-005` schließt beides aus; ohne Zeile blieben LH-QA-03 und LH-RB-06 dort ungeplant |
