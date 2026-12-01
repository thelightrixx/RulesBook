# RulesBook v1.3.1

Kleines Experiment für **Paper/Purpur 26.1 mit Java 25**. Folia wird nicht unterstützt; neue Builds für 1.21 sind nicht vorgesehen. Frühere Releases bleiben verfügbar.

Zeigt ein virtuelles Regelbuch und speichert die Regelannahme eines Spielers.

`/rules` öffnet das Buch, `/accept` bestätigt die Regeln. Bis dahin sind nicht freigegebene Befehle und Inventaraktionen gesperrt. `/rulesbook status Alex` prüft die Annahme, `/rulesbook reset Alex confirm` fordert sie erneut an (Rechte: `rulesbook.status`, `rulesbook.reset`).

Das Buch und die erlaubten Befehle stehen in `config.yml`, Texte in `messages.yml`. Bestehende Annahmen bleiben erhalten. Nur eine bewusst erhöhte `regeln.version` verlangt eine erneute Annahme.

## Installation und Befehle

Die JAR aus den [GitHub-Releases](https://github.com/thelightrixx/RulesBook/releases/latest) in `plugins/` legen und den Server starten. Je Plugin nur eine JAR installieren. Bestehende Konfigurationen und Daten weiterverwenden.

`/rulesbook help` zeigt die erlaubten Befehle, `version` die installierte Version, `reload` lädt Einstellungen und Texte und `diagnostics` hilft bei der Fehlersuche. Verwaltungsrechte: `rulesbook.reload`, `rulesbook.diagnostics` und `rulesbook.update` (Standard: OP).

## Updates und Build

`/rulesbook update check` prüft stabile GitHub-Releases, `update status` zeigt den Stand. `update apply confirm` lädt die geprüfte JAR in Papers Update-Ordner; übernommen wird sie beim nächsten normalen Serverstart. `config/updates.yml` steuert automatische Prüfungen und Texte. Die SHA-256-Prüfsummen bleiben Teil jedes Releases.

Mit JDK 25 oder neuer `build_all_jars.bat` starten. Maven wird gefunden oder bei Bedarf geprüft heruntergeladen; Python ist nicht erforderlich. Der Build führt alle Tests aus und legt JAR und `SHA256SUMS.txt` in `dist/` ab. `build_all_jars.bat nobump ci` bleibt gültig. Unter Linux/macOS: `mvn clean verify` (JAR in `target/`). Builds ändern keine Versionsnummer.

GitHub baut und testet Änderungen automatisch. Ein Tag im Format `vMajor.Minor.Patch`, passend zu `pom.xml`, veröffentlicht die JAR mit Prüfsumme. Die Projekte haben keine gemeinsame Quellcode-Vorlage.

Lizenz: [MIT](LICENSE).
