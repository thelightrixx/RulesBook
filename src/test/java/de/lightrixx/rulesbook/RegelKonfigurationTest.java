package de.lightrixx.rulesbook;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegelKonfigurationTest {
    @TempDir Path directory;
    private JavaPlugin plugin;

    @BeforeEach void vorlagen() throws Exception {
        plugin = mock(JavaPlugin.class);
        when(plugin.getDataFolder()).thenReturn(directory.toFile());
        for (String name : new String[]{"config.yml", "messages.yml"}) {
            when(plugin.getResource(name)).thenAnswer(call -> getClass().getResourceAsStream('/' + name));
            try (var input = getClass().getResourceAsStream('/' + name)) {
                assertNotNull(input); Files.copy(input, directory.resolve(name));
            }
        }
    }

    @Test void liestMehrereSeitenUndKlickbareBestaetigung() throws Exception {
        var settings = RegelKonfiguration.laden(plugin);
        assertEquals(3, settings.seiten().size());
        assertTrue(settings.stand().angenommen(true, null));
        String text = PlainTextComponentSerializer.plainText().serialize(settings.seite(settings.seiten().getFirst(), "<red>Alex"));
        assertTrue(text.contains("<red>Alex"));
        assertNotNull(settings.seite(settings.seiten().getLast(), "Alex"));
    }

    @Test void eigeneWerteBleibenErhaltenFehlendeDefaultsWerdenNichtAufDieDateiGeschrieben() throws Exception {
        String config = "regeln:\n  version: '2'\nbuch:\n  titel: 'Eigene Regeln'\n  seiten: ['Neue Regeln']\n";
        Files.writeString(directory.resolve("config.yml"), config);
        Files.writeString(directory.resolve("messages.yml"), "prefix: ''\nangenommen: 'Danke, <spieler>'\n");
        var settings = RegelKonfiguration.laden(plugin);
        assertEquals("2", settings.stand().version());
        assertFalse(settings.stand().angenommen(true, null));
        assertEquals("Eigene Regeln", settings.titel());
        assertNotNull(settings.nachrichten().get("status-ja"));
        assertEquals("Danke, <red>Alex", PlainTextComponentSerializer.plainText().serialize(settings.nachricht("angenommen", Map.of("spieler", "<red>Alex"))));
        assertEquals(config, Files.readString(directory.resolve("config.yml")));
    }

    @Test void falscheTypenDefekteVorlagenUndGrenzenWerdenVorUebernahmeAbgewiesen() throws Exception {
        for (String config : new String[]{"regeln: true", "buch:\n  seiten: []", "buch:\n  seiten: [123]", "annahme:\n  lesefrist-sekunden: -1", "buch:\n  seiten: ['<bold>offen']", "anzeige:\n  beim-beitritt: 'false'", "annahme: ["}) {
            Files.writeString(directory.resolve("config.yml"), config);
            assertThrows(java.io.IOException.class, () -> RegelKonfiguration.laden(plugin), config);
            assertEquals(config, Files.readString(directory.resolve("config.yml")));
        }
    }
}
