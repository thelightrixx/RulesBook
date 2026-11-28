package de.lightrixx.rulesbook;

import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RegelAblaufTest {
    private RulesBookPlugin plugin;
    private Player player;
    private PersistentDataContainer data;
    private final Map<NamespacedKey, Object> values = new HashMap<>();
    private final NamespacedKey accepted = new NamespacedKey("rulesbook", "rules_accepted");
    private final NamespacedKey version = new NamespacedKey("rulesbook", "rules_version");

    @BeforeEach void setup() throws Exception {
        plugin = mock(RulesBookPlugin.class, CALLS_REAL_METHODS);
        player = mock(Player.class);
        data = mock(PersistentDataContainer.class);
        when(player.getPersistentDataContainer()).thenReturn(data);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn("Alex");
        when(data.get(any(), any())).thenAnswer(call -> values.get(call.getArgument(0)));
        doAnswer(call -> { values.put(call.getArgument(0), call.getArgument(2)); return null; }).when(data).set(any(), any(), any());
        doAnswer(call -> { values.remove(call.getArgument(0)); return null; }).when(data).remove(any());
        doReturn(LoggerFactory.getLogger(RegelAblaufTest.class)).when(plugin).getSLF4JLogger();
        var server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.getPlayerExact("Alex")).thenReturn(player);
        field("acceptedKey", accepted);
        field("versionKey", version);
        field("timeKey", new NamespacedKey("rulesbook", "rules_accepted_at"));
        field("gelesen", new HashMap<>());
        field("anzeigen", new HashMap<>());
        settings(new RegelStand("1", "1", 0));
    }

    private void field(String name, Object value) throws Exception {
        var field = RulesBookPlugin.class.getDeclaredField(name);
        field.setAccessible(true); field.set(plugin, value);
    }

    private void settings(RegelStand stand) throws Exception {
        field("settings", new RegelKonfiguration(stand, "Regeln", "Team", List.of("Regeln"), true, false, true, true,
                false, Set.of(), 1, Map.of("angenommen", "Danke", "bereits-angenommen", "Schon angenommen", "kein-recht", "Nicht erlaubt", "reset-hinweis", "Bestätigung nötig")));
    }

    private void command(String name, String... args) {
        var command = mock(Command.class);
        when(command.getName()).thenReturn(name);
        plugin.onCommand(player, command, name, args);
    }

    @Test void gesperrterBefehlBietetDasBuchErneutAnOhneErlaubteBefehleZuSperren() throws Exception {
        field("settings", new RegelKonfiguration(new RegelStand("1", "1", 0), "Regeln", "Team", List.of("Regeln"), true, true, true, true, false, Set.of(), 1, Map.of("gesperrt", "Bitte Regeln lesen")));
        doNothing().when(plugin).buchAnzeigen(any(), anyBoolean());
        var denied = mock(org.bukkit.event.player.PlayerCommandPreprocessEvent.class); when(denied.getPlayer()).thenReturn(player); when(denied.getMessage()).thenReturn("/spawn");
        plugin.onCommand(denied); verify(denied).setCancelled(true); verify(plugin).buchAnzeigen(player, false);
        var allowed = mock(org.bukkit.event.player.PlayerCommandPreprocessEvent.class); when(allowed.getPlayer()).thenReturn(player); when(allowed.getMessage()).thenReturn("/rulesbook:rules");
        plugin.onCommand(allowed); verify(allowed, never()).setCancelled(true);
    }

    @Test void annahmeSetztDenAltenSchluesselUndDieRegelversion() {
        command("accept");
        assertEquals((byte) 1, values.get(accepted));
        assertEquals("1", values.get(version));
        assertTrue(plugin.hatAngenommen(player));
    }

    @Test void gemeinsamerHauptbefehlNutztDieselbeRegelannahmeUndLehntZusaetzeAb() {
        var familie = de.lightrixx.rulesbook.command.FamilienBefehle.verbinden(plugin, plugin,
                (ziel, key, werte) -> { });
        var root = mock(Command.class); when(root.getName()).thenReturn("rulesbook");
        familie.onCommand(player, root, "rulesbook", new String[]{"accept", "zu-viel"});
        assertFalse(values.containsKey(accepted));
        familie.onCommand(player, root, "rulesbook", new String[]{"ACCEPT"});
        assertEquals((byte) 1, values.get(accepted));
        assertTrue(plugin.hatAngenommen(player));
    }

    @Test void schonAngenommeneRegelnWerdenNichtErneutGeschrieben() {
        values.put(accepted, (byte) 1);
        command("accept");
        verify(data, never()).set(any(), any(), any());
        assertTrue(plugin.hatAngenommen(player));
    }

    @Test void resetBrauchtRechtUndBestaetigung() {
        values.put(accepted, (byte) 1);
        values.put(version, "1");
        command("rulesbook", "reset", "Alex", "confirm");
        assertTrue(plugin.hatAngenommen(player));
        when(player.hasPermission("rulesbook.reset")).thenReturn(true);
        command("rulesbook", "reset", "Alex");
        assertTrue(plugin.hatAngenommen(player));
        verify(data, never()).remove(any());
    }

    @Test void eineNeueRegelversionErfordertEineNeueAnnahme() throws Exception {
        values.put(accepted, (byte) 1); values.put(version, "1");
        settings(new RegelStand("2", "1", 0));
        assertFalse(plugin.hatAngenommen(player));
        command("accept");
        assertEquals("2", values.get(version));
        assertTrue(plugin.hatAngenommen(player));
    }

    @Test void bestaetigterResetEntferntNurDieAnnahmeDesZielspielers() {
        values.put(accepted, (byte) 1); values.put(version, "1");
        var fremd = new NamespacedKey("anderesplugin", "bestand");
        values.put(fremd, "erhalten");
        when(player.hasPermission("rulesbook.reset")).thenReturn(true);
        doNothing().when(plugin).buchAnzeigen(player, false);
        command("rulesbook", "reset", "Alex", "confirm");
        assertFalse(plugin.hatAngenommen(player));
        assertEquals("erhalten", values.get(fremd));
        verify(plugin).buchAnzeigen(player, false);
    }
}
