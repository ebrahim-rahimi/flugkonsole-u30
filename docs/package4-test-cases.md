# Paket 4 – Abnahmetests

Diese Fälle sollten nach der Integration mit dem Tick-Service und der UI geprüft werden.

| Nr. | Test | Erwartetes Ergebnis |
|---|---|---|
| 1 | Gültige `config/mission.json` laden | Startposition `(1, 2)`, Ziel `(8, 2)`, Energie `100`, Sauerstoff `100` und zwei Events werden gelesen. |
| 2 | Datei fehlt oder enthält ungültiges JSON | Loader wirft `IOException`; die UI zeigt eine englische Fehlermeldung und lässt den Start deaktiviert. |
| 3 | Position außerhalb `x=0..9`, `y=0..5` | Konfiguration wird abgelehnt. |
| 4 | Energie oder Sauerstoff außerhalb `0..100` | Konfiguration wird abgelehnt. |
| 5 | Event ohne Sekunde, Typ oder Beschreibung; oder doppelte Event-Sekunde | Konfiguration wird abgelehnt. |
| 6 | Tick 4 erreicht, Ressourcenverbrauch und erster Fehler-Check waren erfolgreich | Solar Gust verschiebt das Schiff eine Zeile nach unten; Energie erhält keinen zusätzlichen Abzug; ein Log-Eintrag entsteht. |
| 7 | Solar Gust bei `y=5` | Position bleibt unverändert; Event wird trotzdem protokolliert und als ausgelöst markiert. |
| 8 | Tick 8 erreicht, erster Fehler-Check war erfolgreich | Power Surge zieht zusätzlich 12 Energie ab; Warnung wird protokolliert. |
| 9 | Derselbe Event Processor wird für dieselbe Missionssekunde erneut aufgerufen | Ein bereits ausgelöstes Event wird nicht erneut angewendet oder protokolliert. |
| 10 | Mission wird zurückgesetzt | Missionszeit und Fluglog werden zurückgesetzt; alle Event-Flags sind wieder `false`. |

Hinweis zum Tick 8: Bei unveränderter Startenergie und ohne Steuerbewegung beträgt die Energie nach acht normalen Ticks `84`; nach Power Surge beträgt sie `72`.
