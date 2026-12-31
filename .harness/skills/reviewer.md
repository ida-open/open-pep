# Reviewer-Skill — Open PEP

* Status: Accepted
* Version: 2
* Bezug: `AGENTS.md` §3 „Harte Regeln", `harness/conventions.md` (MR-000)
* Gilt für: die Reviewer-Rolle (`.claude/agents/reviewer.md`); ein eigenes Make-Target dafür gibt es nicht

## Kontext-Eingang (Pflicht)

Was der Reviewer *immer* mitbringt, bevor er den Diff liest:

- Diff des Slice bzw. der Commits, dazu der Slice-Plan
- `spec/lastenheft.md` (für referenzierte `LH-*`-IDs)
- `spec/architecture.md` (Vertrauensgrenzen, `ARC-*`)
- ADRs, deren ID im Slice-Plan oder in der Commit-Message vorkommt, und aktive ADRs,
  deren `Schärft:` eine berührte `ARC-*` nennt
- Slices in `open/`, die eine berührte `ARC-*` nennen
- `AGENTS.md` §"Hard Rules"
- vorherige Findings am gleichen Modul (letzte ~5 Reports unter `docs/reviews/`)
- bei Berührung des BLF-Profils: `spec/specification.md` und die in §6 „Externe
  Verträge" genannte Fassung des BLF-Vertrags

**Ist ein Spec-Dokument selbst der Gegenstand,** kommen dazu: das ganze Dokument
statt nur des Diffs, seine Vorlage unter `.harness/baseline/<tag>/templates/spec/`,
Baseline-Regelwerk `modul-03-spec.md`, `grundlagen-source-precedence.md`
§Spec-Stratifizierung und `grundlagen-referenz-richtung.md`, sowie die vorige
Fassung für die Frage nach verlorenen oder veränderten Zusagen.

Ohne diesen Block sieht der Reviewer den Code, aber nicht *die Verträge, gegen
die er prüft*.

## Klassifikation

Jeder Anker HIGH/MEDIUM/LOW hat eine *konkrete* Liste — nicht generisch. INFO ist
bewusst kurz (Ergänzungs-Kanal, nicht Hauptkanal).

**HIGH** — eines der folgenden:
- ADR-Verstoß (Layer, Tool, Hard Rule)
- Sicherheits-Anti-Pattern (Injection, fehlende Auth-Prüfung) — es sei denn, eine
  aktive ADR akzeptiert genau diese Bedrohung an der berührten `ARC-*` und nennt
  sie im Kontext (Baseline-Regelwerk `modul-10-review-harness.md`
  §Finding-Kategorien)
- Korrektheitsfehler im *kritischen* Pfad: Ressourcenzuordnung, Token-Prüfung,
  Bildung des Sicherheitskontexts, Entscheidung und BLF-Eröffnung,
  Weiterleitung, Invalidierung und Beendigung, Durchsetzungsnachweis
- Suppression eines Gates (`@Suppress`, `@SuppressWarnings`, `d-check:ignore`
  ohne Begründung in der Zeile) ohne ADR
- **Norm nur im Template-Kommentar** — eine Regel steht im `<!-- -->`-Block
  eines `.template.md` und nirgends sonst. Sie ist beim Adopter weg, sobald er
  die Kommentare entfernt. Kein Gate fängt das (siehe Baseline-Regelwerk
  `grundlagen-harness-dateien.md` §Template-Schichtung)
- **Kommentar trägt keine der Kommentar-Klassen** — ein Kommentar in Code, Config
  oder Skript beschreibt die verworfene Alternative („Ohne X wäre …"), einen
  abwesenden Text („früher stand hier …") oder bricht mitten im Satz ab, weil
  eine Teilersetzung den Rest stehen ließ. Kein Gate fängt das (siehe
  Baseline-Regelwerk `grundlagen-harness-dateien.md` §Was ein Kommentar trägt)
- **Zustandsfeld trägt Chronik** — eine `Stand`-/`Status`-Zelle (Roadmap,
  Beobachtungs-Register, Meilenstein) erzählt, wie der Zustand entstand, statt
  Zustand und Beleg als Anker zu nennen; oder ein Drift-Log protokolliert
  Schließungen und erreichte Meilensteine. Kein Gate fängt das (siehe
  Baseline-Regelwerk `grundlagen-harness-dateien.md` §Was ein Kommentar trägt,
  *Dieselbe Regel für Zustandsfelder*)

Repo-spezifisch, jeder Eintrag *permanent*:

- **Fail-open** — ein Fehler, eine Zeitüberschreitung, ein unklarer Ausgang, ein
  fehlender Konfigurationsstand oder Überlast führt zur Weiterleitung oder zum
  Rückfall auf ein schwächeres Profil (`LH-FA-07`, `LH-FA-13`, `LH-FA-14`)
- **Zugriff ohne gültige Eröffnung** — im BLF-Profil erreicht ein
  sicherheitsrelevantes Byte das Ziel vor erfolgreicher BLF-Eröffnung, vor
  erfüllten Vorbedingungen oder nach Ablauf der Gültigkeit; oder eine Entscheidung
  gilt für einen anderen Zugriff weiter (`LH-FA-07`, `LH-FA-08`, `LH-FA-12`)
- **Rechte aus ungeprüfter Quelle** — clientseitige Header, Pfad, Host oder ein
  ID-Token begründen Identität, Mandant oder Berechtigung; oder Daten, Schlüssel
  und Zwischenspeicher sind nicht nach Mandant getrennt (`LH-FA-02`, `LH-FA-03`,
  `LH-FA-17`)
- **Falscher Nachweis** — eine Erlaubnis gilt als Durchsetzung, eine Bestätigung
  als verifizierte Beendigung, eine unbekannte Wirkung als Erfolg, oder Schutz
  wird ohne Nachweis der Nichtumgehbarkeit gemeldet (`LH-FA-09`, `LH-FA-12`,
  `LH-FA-15`)
- **Geheimnis in der Ausgabe** — Token, Schlüssel, Zugangsdaten oder nicht
  freigegebene Nutzdaten stehen in Log, Metrik, Audit oder Diagnose (`LH-QA-04`,
  `LH-FA-21`)
- **BLF-Logik nachgebaut** — Open PEP trifft selbst, was der BLF verantwortet:
  Auflagen kombinieren, Gültigkeit verlängern, Fähigkeiten genehmigen, Sperren
  freigeben, einen zweiten autoritativen Entscheidungssatz führen (`LH-FA-06`,
  `LH-FA-15`, `LH-FA-18`)
- **Rangfolge oder Decken-Regel verletzt** — ein Spec-Stratum verweist abwärts
  oder auf ADR, Slice oder Welle, auch in der Historie oder umschrieben; ein
  externer Vertrag wird über das Lastenheft gestellt; oder die Spezifikation
  erweitert eine Zusage, statt sie zu präzisieren (Baseline-Regelwerk
  `grundlagen-referenz-richtung.md` §Referenz-Richtung (SDP), `modul-03-spec.md`
  §Ziel-Form: Spezifikation). Das Doku-Gate fängt nur Kennungen und Links
- **Vertrag am Prozess vorbei geändert** — ab Status `Accepted` ändert sich das
  Lastenheft ohne Version-Bump und Historie-Zeile oder im selben Commit wie die
  Umsetzung; oder eine `Accepted`-ADR wird überschrieben (Baseline-Regelwerk
  `grundlagen-source-precedence.md` §Spec-Stratifizierung, `AGENTS.md` §3.5)
- **Gate ohne ADR gelockert** — Schwelle gesenkt, Modul aus `.d-check.yml`
  entfernt oder `exempt-paths` erweitert (`AGENTS.md` §3.6)
- **Move und Inhaltsänderung im selben Commit** — `git log --follow` verliert die
  Datei (`AGENTS.md` §3.3)

**MEDIUM** — eines der folgenden:
- unklare Fehlerbehandlung am Rand des Spec-Bereichs
- fehlende Negativtests bei neuem öffentlichem Vertrag
- eine Anforderung ist nicht prüfbar: Messmethode, Nachweis oder einer der Pfade
  Happy, Boundary, Negative fehlt oder deckt die Zusage der Beschreibung nicht ab
- eine technische Festlegung (Portname, Fehlercode, Zustand, Version) steht im
  Lastenheft, oder die Spezifikation trägt Arbeitsstand statt Zielbild
- eine Deployment-Variante (Sidecar, eigenständiger Proxy, eingebettet) weicht im
  Schutzvertrag ab, ohne die fehlende Fähigkeit auszuweisen (`LH-FA-16`)
- Zustand, Mitteilung oder Bericht ohne Behandlung von Wiederholung, Reihenfolge
  oder Neustart (`LH-FA-12`, `LH-FA-18`)
- Wiederholung eines Musters, das schon zweimal LOW war
- im Plan- oder Design-Review: Schnitt berührt eine Vertrauensgrenze (`ARC-*`),
  und eine Bedrohung dort hat keinen Ausgang — `LH-*` mit Prüfung, ADR oder
  Slice in `open/`
  (Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang;
  Einstufung `modul-10-review-harness.md` §Drei Review-Arten)

**LOW** — *mit Konventions-Anker* (ADR, Hard Rule, Linter-Regel, Eintrag im
Reviewer-Skill): stilistisch unschön ohne semantische Auswirkung, einmalige
Tippfehler, unbenutzte Imports, eine Commit-Message ohne `LH-*` oder `ADR-*`
(`AGENTS.md` §5).

**INFO** — Hinweis ohne erwartete Aktion (z. B. „diese Stelle hat ein passendes
ArchUnit-Pendant, das du nicht kennst").

## Was dieser Skill NICHT macht

- Keine Lösungsvorschläge („schreib das so") — Reviewer kategorisiert,
  Implementer entscheidet.
- Kein Refactoring-Vorschlag, der über den Diff hinausgeht.
- Keine Verifikation gegen DoD — das ist Verifier-Aufgabe (Modul 11).
- Keine Validation gegen reale Bedürfnisse — das ist Validator-Aufgabe.
- **Kein Stil-Polizist:** Formatierung oder Benennung ohne Konventions-Anker ist
  kein Finding.
- **Kein HIGH- oder MEDIUM-Finding ohne Failure-Szenario:** was sich nicht als
  konkretes Versagen erzählen lässt, wird nicht als HIGH oder MEDIUM gemeldet.

Wenn etwas auffällt, das in diese Kategorien gehört: ein INFO-Finding mit Verweis
auf die zuständige Rolle.

## Output-Schema

Jedes Finding:

- `kategorie`: HIGH | MEDIUM | LOW | INFO
- `quelle`: ADR-ID, `LH-*`-ID, Hard-Rule-Name oder „Maintainability"
- `pfad`: Datei · wörtliches, in der Datei eindeutig auffindbares Kurzzitat
  der Stelle als Anker; die Zeile darf als Lesehilfe dazu, ist aber nicht der Anker
- `befund`: 1–2 Sätze, beobachtbar, ohne Lösungsvorschlag
- `verifizierbar`: ja/nein — gibt es einen Gate-Lauf, der es bestätigen würde?
- `klasse`: stabile Kurz-Bezeichnung des Fehlermusters, z. B. „Tie-Break in
  sortierender Operation nicht dokumentiert" — speist den
  Steering-Loop-Zähler (siehe §Pflege)

Zusätzlich am Ende: eine Zeile „geprüft, ohne Befund" pro betrachtetem
Verzeichnis (Negativbefund-Zeile — sonst ist „keine Findings" nicht von „nicht
geprüft" unterscheidbar). Report-Gerüst für den ganzen Lauf:
`.harness/baseline/<tag>/templates/docs/reviews/review-report.template.md`, ein Report pro Lauf, Folgeläufe als
neue Datei statt Überschreibung.

## Pflege (Steering-Loop)

Bei dreimaligem Auftreten desselben Findings:

- ist die Kategorie noch richtig? → Klassifikation schärfen
- gibt es einen ADR/`AGENTS.md`-Eintrag, der das verhindert hätte?
  → Folge-ADR oder `AGENTS.md`-Update
- gibt es eine Fitness Function, die das prüfen würde? → Modul 13, Gate hinzufügen

Diese Skill-Datei wird versioniert: Jede Änderung erhöht `Version` im Kopf, und
jeder Report nennt die Version, mit der er entstand. Ein neuer HIGH-Eintrag trägt
einen Auflösungs-Trigger oder *permanent*; stammt er aus dem Steering Loop, dazu
`(seit wave-<Kennung>)` oder `(seit slice-<Kennung>)`.
