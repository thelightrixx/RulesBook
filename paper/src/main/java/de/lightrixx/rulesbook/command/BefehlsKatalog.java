package de.lightrixx.rulesbook.command;

import java.util.List;

/** Aus scripts/project.json erzeugt; mit sync-standard.py aktualisieren. */
public final class BefehlsKatalog {
    private BefehlsKatalog() { }
    public static final String WURZEL = "rulesbook";
    public static final List<FamilienBefehle.Eintrag> EINTRAEGE = List.of(
            new FamilienBefehle.Eintrag("help", "help [Seite]", List.of("rulesbook.help"), List.of(), false, 0, 1, List.of("help"), List.of("hilfe")),
            new FamilienBefehle.Eintrag("version", "version", List.of("rulesbook.version"), List.of(), false, 0, 0, List.of("version"), List.of()),
            new FamilienBefehle.Eintrag("rules", "rules", List.of(), List.of(), true, 0, 0, List.of("rules"), List.of()),
            new FamilienBefehle.Eintrag("accept", "accept", List.of(), List.of(), true, 0, 0, List.of("accept"), List.of()),
            new FamilienBefehle.Eintrag("status", "status [Spieler]", List.of(), List.of(), false, 0, 1, List.of("status"), List.of()),
            new FamilienBefehle.Eintrag("open", "open [Spieler]", List.of("rulesbook.open"), List.of(), false, 0, 1, List.of("open"), List.of()),
            new FamilienBefehle.Eintrag("reset", "reset <Spieler> confirm", List.of("rulesbook.reset"), List.of(), false, 2, 2, List.of("reset"), List.of()),
            new FamilienBefehle.Eintrag("reload", "reload", List.of("rulesbook.reload"), List.of(), false, 0, 0, List.of("reload"), List.of()),
            new FamilienBefehle.Eintrag("diagnostics", "diagnostics", List.of("rulesbook.diagnostics"), List.of(), false, 0, 0, List.of("diagnostics"), List.of()),
            new FamilienBefehle.Eintrag("update", "update [status|check|apply confirm]", List.of("rulesbook.update"), List.of(), false, 0, 2, List.of("update"), List.of()));
}
