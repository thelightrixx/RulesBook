# RulesBook v1.2.1

RulesBook zeigt neuen Spielern ein Buch und speichert ihre Regelannahme. Mit `/accept` bestätigen sie die Regeln. Bis dahin sind andere Befehle, Inventarklicks, Inventarziehen und das Wegwerfen von Items gesperrt.

## Einrichten

| Server | Java | JAR-Endung |
|---|---|---|
| Paper/Purpur 1.21.8 | 21 | `paper-1.21.jar` |
| Paper/Purpur 26.1 | 25 | `paper.jar` |

Installiere genau eine JAR in `plugins/` und starte den Server. Weitere Plugins sind nicht nötig; Folia wird nicht unterstützt. Das Buch wird virtuell geöffnet und belegt keinen Inventarplatz.

## Benutzen

Bearbeite `plugins/RulesBook/config.yml`: Unter `buch.seiten` ist jeder Listeneintrag eine Seite. Titel, Autor, Wartezeit und erlaubte Befehle stehen in derselben Datei. Nachrichten lassen sich in `messages.yml` ändern. `/rulesbook reload` übernimmt beide Dateien nach vollständiger Prüfung.

Mit `/rules` öffnet jeder Spieler das Buch erneut. `/rulesbook status Alex` zeigt die Annahme eines Online-Spielers; `/rulesbook reset Alex confirm` fordert sie für diesen Spieler neu an.

Die voreingestellte Regelversion `1` übernimmt frühere Bestätigungen. Ändere `regeln.version` nur, wenn alle Spieler die geänderten Regeln erneut annehmen sollen. `regeln.bisherige-version` bezeichnet weiterhin den Stand der alten Bestätigungen.

Annahmen liegen in den Minecraft-Spielerdaten. Sichere deshalb auch `playerdata`. RulesBook sperrt keine Bewegung und ersetzt keinen Bauschutz.

## Betrieb und Updates

`/rulesbook update check` prüft auf eine neue stabile Version; `status` zeigt den Stand. Mit `/rulesbook update apply confirm` wird die geprüfte JAR für den nächsten normalen Serverstart in Papers Update-Ordner gelegt. Die laufende JAR und die installierte Plattformvariante bleiben erhalten. Nötiges Recht: `rulesbook.update` (Standard: OP).

Automatische Prüfungen und Update-Texte stehen in `config/updates.yml`. Diese Datei separat mit `/rulesbook update reload` neu laden. Der [Updateablauf im Handbuch](docs/index.html#/betrieb/plugin-updates) beschreibt Prüfung, Ordner und Fehlerfälle.

<!-- SHARED:readme-update-note -->
Lies vor einem Update den [Changelog](docs/index.html#/changelog). [Speicherung und Sicherungen](docs/index.html#/speicher) nennt die zusammengehörigen Daten; [Betrieb und Updates](docs/index.html#/betrieb) beschreibt Vorbereitung, Neustart und Wiederherstellung.
<!-- /SHARED:readme-update-note -->

## Nachlesen

Das [Online-Handbuch](https://thelightrixx.github.io/RulesBook/) enthält dieselben Inhalte wie die lokale Datei.

<!-- SHARED:readme-help -->
Die lokale Datei [docs/index.html](docs/index.html) enthält Inhalte, Suche, Schriften und Beispiele. Sie funktioniert offline und lässt sich über den Browser drucken. Downloads und externe Referenzen brauchen eine Internetverbindung.

Direkt zu [Installation](docs/index.html#/installation), [Schnellstart](docs/index.html#/schnellstart), [Befehlen](docs/index.html#/befehle), [Berechtigungen](docs/index.html#/rechte), [Konfiguration](docs/index.html#/config-uebersicht), [Fehlerbehebung](docs/index.html#/fehlerbehebung) und [Entwicklung](docs/index.html#/projektstandard).
<!-- /SHARED:readme-help -->

## Download und eigener Build

Im [Release v1.2.1](https://github.com/thelightrixx/RulesBook/releases/tag/v1.2.1) findest du die JARs und `SHA256SUMS.txt`. Prüfe den Hash der gewählten Datei vor der Installation.

<!-- SHARED:readme-build -->
Zum Bauen brauchst du JDK 25 oder neuer und Python ab 3.10. Unter Windows führt `build_all_jars.bat nobump ci` alle Prüfungen aus und stellt die Ergebnisse in `dist/` bereit. Maven wird gefunden oder als Version 3.9.11 heruntergeladen. Die [Entwicklungsanleitung](docs/index.html#/projektstandard) beschreibt auch den Build unter Linux und macOS. Ein Build erhöht keine Versionsnummer.
<!-- /SHARED:readme-build -->

## Lizenz

Plugin und Quellcode: [MIT](LICENSE). Die Lizenzhinweise der Handbuchschriften liegen unter [docs/licenses/](docs/licenses/). Die vollständigen Texte sind im [Handbuch](docs/index.html#/lizenz) auch offline enthalten.
