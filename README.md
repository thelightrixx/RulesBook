# RulesBook v1.1.0

RulesBook zeigt neuen Spielern ein Buch und speichert ihre Regelannahme. Mit `/accept` bestätigen sie die Regeln. Bis dahin sind andere Befehle, Inventarklicks, Inventarziehen und das Wegwerfen von Items gesperrt.

## Einrichten

| Server | Java | JAR-Endung |
|---|---|---|
| Paper/Purpur 1.21.8 | 21 | `paper-1.21.jar` |
| Paper/Purpur 26.1 | 25 | `paper.jar` |

Installiere genau eine JAR in `plugins/` und starte den Server. Weitere Plugins sind nicht nötig; Folia wird nicht unterstützt. Das Buch wird virtuell geöffnet und belegt keinen Inventarplatz.

## Buchtext und Annahme

Es gibt keine `config.yml`. Der mitgelieferte Buchtext ist eine kurze Begrüßung mit Hinweis auf `/accept`; deinen eigenen Regeltext trägst du in `RulesBookPlugin.createBook()` ein und baust das Plugin neu.

Die Bestätigung bleibt in den Spielerdaten der Welt unter `rulesbook:rules_accepted` gespeichert. Weltsicherungen müssen deshalb auch `playerdata` enthalten. Ein Update verlangt keine neue Annahme; ein Reset-Befehl ist nicht vorhanden.

RulesBook sperrt keine Bewegung und ersetzt keinen Bauschutz. Der [Funktionsumfang](docs/index.html#/funktionsweise) nennt die gesperrten Aktionen.

## Nachlesen

Das [Handbuch](https://thelightrixx.github.io/RulesBook/) enthält [Installation](docs/index.html#/installation), [erste Schritte](docs/index.html#/schnellstart) und [Fehlerbehebung](docs/index.html#/fehlerbehebung). `docs/index.html` funktioniert auch offline.

## Download und eigener Build

Im [Release v1.1.0](https://github.com/thelightrixx/RulesBook/releases/tag/v1.1.0) findest du die JARs und `SHA256SUMS.txt`. Prüfe den Hash der gewählten Datei vor der Installation.

Zum Bauen brauchst du JDK 25 oder neuer und Python ab 3.10. Unter Windows führt `build_all_jars.bat nobump ci` alle Prüfungen aus und stellt die Ergebnisse in `dist/` bereit. Maven wird gefunden oder als Version 3.9.11 heruntergeladen. Die [Entwicklungsanleitung](docs/index.html#/projektstandard) beschreibt auch den Build unter Linux und macOS. Ein Build erhöht keine Versionsnummer.

## Lizenz

Plugin und Quellcode: [MIT](LICENSE). Die Lizenzhinweise der Handbuchschriften liegen unter [docs/licenses/](docs/licenses/).
