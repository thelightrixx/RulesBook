package de.lightrixx.rulesbook;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class RulesBookPlugin extends JavaPlugin implements Listener {
    private de.lightrixx.rulesbook.update.PluginUpdater updater;
    private record Lesestand(String version, long geoeffnetAm) {}
    private NamespacedKey acceptedKey;
    private NamespacedKey versionKey;
    private NamespacedKey timeKey;
    private RegelKonfiguration settings;
    private final Map<UUID, Lesestand> gelesen = new HashMap<>();
    private final Map<UUID, BukkitTask> anzeigen = new HashMap<>();

    @Override
    public void onEnable() {
        for (String zeile : de.lightrixx.rulesbook.util.StartBanner.zeilen(getPluginMeta().getVersion(), getServer().getName())) {
            getSLF4JLogger().info(zeile);
        }
        acceptedKey = new NamespacedKey(this, "rules_accepted");
        versionKey = new NamespacedKey(this, "rules_version");
        timeKey = new NamespacedKey(this, "rules_accepted_at");
        try {
            settings = RegelKonfiguration.laden(this);
        } catch (IOException failure) {
            getSLF4JLogger().error("RulesBook konnte seine Einstellungen nicht laden.", failure);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        for (String name : List.of("accept", "rules", "rulesbook")) {
            var command = getCommand(name);
            if (command == null) throw new IllegalStateException("Befehl fehlt in plugin.yml: " + name);
            command.setExecutor(this);
            command.setTabCompleter((sender, cmd, alias, args) -> vervollstaendigen(sender, cmd, args));
        }
        updater = de.lightrixx.rulesbook.update.PluginUpdater.starten(this, getFile().toPath(), "rulesbook", "rulesbook.update");
        de.lightrixx.rulesbook.command.FamilienBefehle.registrieren(this, this::senden);
        getServer().getPluginManager().registerEvents(this, this);
        for (Player player : getServer().getOnlinePlayers()) if (!hatAngenommen(player) && settings.beimBeitritt()) buchAnzeigen(player, false);
        getSLF4JLogger().info("RulesBook {} aktiviert. Regelversion {}, {} Seiten.", getPluginMeta().getVersion(), settings.stand().version(), settings.seiten().size());
    }

    public boolean hatAngenommen(Player player) {
        var data = player.getPersistentDataContainer();
        Byte legacy = data.get(acceptedKey, PersistentDataType.BYTE);
        return settings.stand().angenommen(legacy != null && legacy == 1, data.get(versionKey, PersistentDataType.STRING));
    }

    private void senden(CommandSender sender, String key, Map<String, String> values) {
        sender.sendMessage(settings.nachricht(key, values));
    }

    private void senden(CommandSender sender, String key) { senden(sender, key, Map.of()); }

    private Map<String, String> versionWerte() {
        return Map.of("version", settings.stand().version(), "plugin-version", getPluginMeta().getVersion(), "seiten", Integer.toString(settings.seiten().size()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("accept")) {
            if (!(sender instanceof Player player)) senden(sender, "nur-spieler");
            else if (args.length != 0) syntax(sender, "/accept");
            else annehmen(player);
            return true;
        }
        if (command.getName().equalsIgnoreCase("rules")) {
            if (args.length != 0) syntax(sender, "/rules");
            else if (sender instanceof Player player) buchAnzeigen(player, true);
            else senden(sender, "nur-spieler");
            return true;
        }
        String action = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        if (action.equals("rules") || action.equals("accept")) {
            if (args.length != 1) syntax(sender, "/rulesbook " + action);
            else if (!(sender instanceof Player player)) senden(sender, "nur-spieler");
            else if (action.equals("rules")) buchAnzeigen(player, true);
            else annehmen(player);
            return true;
        }
        if (action.equals("help")) { senden(sender, "hilfe"); return true; }
        if (action.equals("version") && args.length == 1) { senden(sender, "version", versionWerte()); return true; }
        boolean selfStatus = action.equals("status") && args.length == 1 && sender instanceof Player;
        if (!selfStatus && !sender.hasPermission("rulesbook." + action)) { senden(sender, "kein-recht"); return true; }
        switch (action) {
            case "reload" -> {
                if (args.length != 1) { syntax(sender, "/rulesbook reload"); break; }
                try {
                    var nextUpdates = updater == null ? null : updater.vorbereiten();
                    var neu = RegelKonfiguration.laden(this);
                    boolean neueVersion = !neu.stand().version().equals(settings.stand().version());
                    settings = neu;
                    if (nextUpdates != null) updater.uebernehmen(nextUpdates);
                    if (neueVersion) gelesen.clear();
                    for (Player player : getServer().getOnlinePlayers()) if (!hatAngenommen(player) && settings.beimBeitritt()) buchAnzeigen(player, false);
                    senden(sender, "neu-geladen", versionWerte());
                } catch (IOException | IllegalArgumentException failure) {
                    getSLF4JLogger().warn("RulesBook-Reload abgebrochen. Die bisherigen Einstellungen bleiben aktiv.", failure);
                    senden(sender, "reload-fehler");
                }
            }
            case "diagnostics" -> {
                if (args.length != 1) { syntax(sender, "/rulesbook diagnostics"); break; }
                long offen = getServer().getOnlinePlayers().stream().filter(p -> !hatAngenommen(p)).count();
                senden(sender, "diagnose", Map.of("version", settings.stand().version(), "seiten", Integer.toString(settings.seiten().size()), "offen", Long.toString(offen), "sekunden", Integer.toString(settings.stand().leseSekunden())));
            }
            case "status", "open", "reset" -> {
                if (args.length > (action.equals("reset") ? 3 : 2) || (args.length == 1 && !(sender instanceof Player))) {
                    syntax(sender, "/rulesbook " + action + " <Spieler>" + (action.equals("reset") ? " confirm" : "")); break;
                }
                Player player = args.length > 1 ? getServer().getPlayerExact(args[1]) : (Player) sender;
                if (player == null) { senden(sender, "unbekannter-spieler"); break; }
                if (action.equals("status")) {
                    String saved = player.getPersistentDataContainer().get(versionKey, PersistentDataType.STRING);
                    if (saved == null) saved = hatAngenommen(player) ? settings.stand().alteVersion() : "–";
                    senden(sender, "status", Map.of("spieler", player.getName(), "version", settings.stand().version(), "bestaetigt", saved,
                            "status", settings.nachrichten().get(hatAngenommen(player) ? "status-ja" : "status-nein")));
                } else if (action.equals("open")) {
                    buchAnzeigen(player, true);
                    senden(sender, "geoeffnet", Map.of("spieler", player.getName()));
                } else if (args.length != 3 || !args[2].equalsIgnoreCase("confirm")) {
                    senden(sender, "reset-hinweis", Map.of("spieler", player.getName()));
                } else {
                    var data = player.getPersistentDataContainer();
                    data.remove(acceptedKey); data.remove(versionKey); data.remove(timeKey);
                    gelesen.remove(player.getUniqueId());
                    senden(player, "bestaetigung-angefordert");
                    buchAnzeigen(player, false);
                    senden(sender, "zurueckgesetzt", Map.of("spieler", player.getName()));
                    getSLF4JLogger().info("{} hat die Regelannahme von {} ({}) zurückgesetzt.", sender.getName(), player.getName(), player.getUniqueId());
                }
            }
            default -> senden(sender, "hilfe");
        }
        return true;
    }

    private void syntax(CommandSender sender, String value) { senden(sender, "syntax", Map.of("befehl", value)); }

    private void annehmen(Player player) {
        if (hatAngenommen(player)) { senden(player, "bereits-angenommen"); return; }
        Lesestand gelesenStand = gelesen.get(player.getUniqueId());
        Long seit = gelesenStand != null && gelesenStand.version().equals(settings.stand().version()) ? gelesenStand.geoeffnetAm() : null;
        if (settings.lesenErforderlich() && seit == null) { senden(player, "erst-lesen"); buchAnzeigen(player, true); return; }
        long rest = settings.stand().restSekunden(System.nanoTime() / 1_000_000, seit);
        if (rest > 0) { senden(player, "warten", Map.of("sekunden", Long.toString(rest))); if (seit == null) buchAnzeigen(player, true); return; }
        var data = player.getPersistentDataContainer();
        data.set(acceptedKey, PersistentDataType.BYTE, (byte) 1);
        data.set(versionKey, PersistentDataType.STRING, settings.stand().version());
        data.set(timeKey, PersistentDataType.LONG, System.currentTimeMillis());
        gelesen.remove(player.getUniqueId());
        BukkitTask pending = anzeigen.remove(player.getUniqueId());
        if (pending != null) pending.cancel();
        senden(player, "angenommen");
        getSLF4JLogger().info("{} ({}) hat Regelversion {} angenommen.", player.getName(), player.getUniqueId(), settings.stand().version());
    }

    private ItemStack buch(Player player) {
        var item = new ItemStack(Material.WRITTEN_BOOK);
        var meta = (BookMeta) item.getItemMeta();
        meta.title(Component.text(settings.titel()));
        meta.author(Component.text(settings.autor()));
        meta.pages(settings.seiten().stream().map(s -> settings.seite(s, player.getName())).toList());
        item.setItemMeta(meta);
        return item;
    }

    public void buchAnzeigen(Player player, boolean immer) {
        if (!immer && anzeigen.containsKey(player.getUniqueId())) return;
        BukkitTask vorher = anzeigen.remove(player.getUniqueId());
        if (vorher != null) vorher.cancel();
        anzeigen.put(player.getUniqueId(), getServer().getScheduler().runTaskLater(this, () -> {
            anzeigen.remove(player.getUniqueId());
            if (!isEnabled() || !player.isOnline() || (!immer && hatAngenommen(player))) return;
            var bisher = gelesen.get(player.getUniqueId());
            if (bisher == null || !bisher.version().equals(settings.stand().version())) {
                gelesen.put(player.getUniqueId(), new Lesestand(settings.stand().version(), System.nanoTime() / 1_000_000));
            }
            player.openBook(buch(player));
        }, settings.oeffnenTicks()));
    }

    private List<String> vervollstaendigen(CommandSender sender, Command cmd, String[] args) {
        if (!cmd.getName().equalsIgnoreCase("rulesbook")) return List.of();
        var choices = new java.util.ArrayList<String>();
        if (args.length == 1) {
            choices.addAll(List.of("help", "version", "status"));
            for (String name : List.of("open", "reload", "diagnostics", "reset")) if (sender.hasPermission("rulesbook." + name)) choices.add(name);
        } else if (args.length == 2 && List.of("open", "status", "reset").contains(args[0].toLowerCase(Locale.ROOT)) && sender.hasPermission("rulesbook." + args[0].toLowerCase(Locale.ROOT))) {
            getServer().getOnlinePlayers().forEach(p -> choices.add(p.getName()));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("reset") && sender.hasPermission("rulesbook.reset")) choices.add("confirm");
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        return choices.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix)).sorted().toList();
    }

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        if (settings.beimBeitritt() && !hatAngenommen(event.getPlayer())) buchAnzeigen(event.getPlayer(), false);
    }
    @EventHandler public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        gelesen.remove(id);
        BukkitTask pending = anzeigen.remove(id);
        if (pending != null) pending.cancel();
    }
    @EventHandler public void onInventoryClick(InventoryClickEvent event) {
        if (settings.inventarSperren() && event.getWhoClicked() instanceof Player p && !hatAngenommen(p)) { event.setCancelled(true); erneutAnbieten(p); }
    }
    @EventHandler public void onInventoryDrag(InventoryDragEvent event) {
        if (settings.inventarSperren() && event.getWhoClicked() instanceof Player p && !hatAngenommen(p)) { event.setCancelled(true); erneutAnbieten(p); }
    }
    @EventHandler public void onDrop(PlayerDropItemEvent event) {
        if (settings.wegwerfenSperren() && !hatAngenommen(event.getPlayer())) { event.setCancelled(true); erneutAnbieten(event.getPlayer()); }
    }
    @EventHandler public void onCommand(PlayerCommandPreprocessEvent event) {
        if (hatAngenommen(event.getPlayer())) return;
        String name = event.getMessage().strip().split("\\s+", 2)[0].replaceFirst("^/", "").toLowerCase(Locale.ROOT);
        boolean frei = List.of("accept", "rulesbook:accept", "rules", "rulesbook:rules", "rulesbook", "rulesbook:rulesbook").contains(name)
                || settings.erlaubteBefehle().contains(name);
        if (!frei) { event.setCancelled(true); senden(event.getPlayer(), "gesperrt"); erneutAnbieten(event.getPlayer()); }
    }
    @EventHandler public void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player p && !hatAngenommen(p)) erneutAnbieten(p);
    }
    private void erneutAnbieten(Player player) { if (settings.erneutAnbieten()) buchAnzeigen(player, false); }
    @Override public void onDisable() {
        if (updater != null) updater.beenden();
        anzeigen.values().forEach(BukkitTask::cancel);
        anzeigen.clear(); gelesen.clear();
    }
}
