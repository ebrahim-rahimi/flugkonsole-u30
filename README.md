# Flugkonsole-u30 (OrbitDesk Flugkonsole)

Java-Swing-Flugsimulator für kurze Versorgungsflüge der Forschungsstation **Kepler-9** an Bord des Frachters **Kestrel-7** (U30-Abschlussprojekt für Fachinformatiker Anwendungsentwicklung).

## Projektüberblick
- **Szenario:** Die *Kestrel-7* fliegt durch ein 10×6-Testfeld (`x = 0..9`, `y = 0..5`) von `(1, 2)` zur Andockzone bei `(8, 2)`. Missionszeit, Energie, Sauerstoff, Ereignisse und Warnungen müssen jederzeit klar sichtbar sein.
- **Cockpit-Sprache:** Alle Beschriftungen, Schaltflächen und Meldungen im Cockpit sind auf Englisch gehalten.
- **Zeitplan:** Start am Montag, 30.11.2026 um 12:00 Uhr — Abgabe und Online-Präsentation am Freitag, 04.12.2026 um 09:00 Uhr (deutsche Ortszeit).

## Technik & Voraussetzungen
- **Java:** JDK 17+ (genutzte Java-Version des Teams ergänzen)
- **Oberfläche:** Java Swing (`javax.swing`)
- **JSON-Bibliothek:** Gson oder Jackson (Entscheidung des Teams ergänzen)
- **Build / Start:** Standard-Java-Kompilierung / IDE oder Build-Tool (an euer Setup anpassen)

## Ordnerstruktur
- `src/app` – Startklasse und Verdrahtung der Anwendung
- `src/model` – Gekapselter Missionszustand, Position, Ereignisse und Protokolleinträge
- `src/service` – Tick-Logik, Ressourcenverbrauch, Bewegung, Notreserve, Andocken und Abbruchbedingungen
- `src/ui` – Cockpit-`JFrame`, Flugkarten-`JPanel` (10×6) und Berichts-`JFrame`
- `src/persistence` – Laden/Validieren von `config/mission.json` und Export von `flight-report.txt` (UTF-8)
- `resources` – Raumschiff-PNG (mit sichtbarem Platzhalter als Fallback bei fehlendem Bild)
- `config` – Missionskonfiguration (`config/mission.json`)
- `reports` – Erzeugte TXT-Flugberichte (`flight-report.txt`)
- `docs` – Rückfragen/Annahmen, Anforderungen, UML-Diagramme, Pseudocode, GUI-Skizzen und Abnahmetests

## Starten der Anwendung
1. Sicherstellen, dass `config/mission.json` und das Raumschiff-PNG in `resources/` vorhanden sind.
2. Java-Quellcode unter `src/` inklusive JSON-Bibliothek kompilieren.
3. Einstiegsklasse in `src/app` starten.

## Team & Arbeitspakete
- **Paket 1 (Missionsmodell und Tick):** Ebrahim Rahimi — PR `#...`
- **Paket 2 (Flugkarte und Bewegung):** Rahmatullah Khan — PR `#...`
- **Paket 3 (Cockpit und Missionssteuerung):** Saman Shirzadi — PR `#...`
- **Paket 4 (Ereignisse und JSON):** Hermann Perutskyi — PR `#...`
- **Paket 5 (Flugprotokoll und Bericht):** Reyhaneh Dolatigorooh — PR `#...`

## Zusammenarbeit & Qualitätssicherung
- Arbeit in Feature-Branches mit mindestens einem Pull Request (PR) pro Person.
- Jeder PR wird von einer zweiten Person geprüft (Review), bevor er in `main` gemergt wird.
- Der zusammengeführte Stand auf `main` wird lauffähig gehalten und gegen die Abnahmetests geprüft.
```[cite: 1, 2, 3, 4, 5, 6]


