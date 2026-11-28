package de.lightrixx.rulesbook;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class RulesBookPlugin extends JavaPlugin implements Listener {
    private NamespacedKey acceptedKey;

    @Override
    public void onEnable() {
        // Der alte Schlüssel bleibt erhalten: bestehende Regelannahmen gelten weiter.
        acceptedKey = new NamespacedKey(this, "rules_accepted");
        var command = getCommand("accept");
        if (command == null) {
            getSLF4JLogger().error("Befehl /accept fehlt in plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        command.setExecutor((sender, cmd, label, args) -> {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Dieser Befehl ist nur für Spieler.", NamedTextColor.RED));
                return true;
            }
            if (args.length != 0) {
                player.sendMessage(Component.text("Verwendung: /accept", NamedTextColor.RED));
                return true;
            }
            player.getPersistentDataContainer().set(acceptedKey, PersistentDataType.BYTE, (byte) 1);
            player.sendMessage(Component.text("Regeln akzeptiert. Viel Spaß!", NamedTextColor.GREEN));
            return true;
        });
        getServer().getPluginManager().registerEvents(this, this);
        getSLF4JLogger().info("RulesBook {} aktiviert.", getPluginMeta().getVersion());
    }

    private boolean hasAccepted(Player player) {
        Byte value = player.getPersistentDataContainer().get(acceptedKey, PersistentDataType.BYTE);
        return value != null && value == 1;
    }

    private ItemStack createBook() {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        meta.title(Component.text("Serverregeln"));
        meta.author(Component.text("Server"));
        meta.addPages(Component.text("Willkommen!", NamedTextColor.BLACK).decorate(TextDecoration.BOLD)
                .append(Component.text("\n\nBitte lies die Regeln.\n\n", NamedTextColor.BLACK)
                        .decoration(TextDecoration.BOLD, false))
                .append(Component.text("Akzeptieren:\n", NamedTextColor.DARK_GREEN)
                        .decoration(TextDecoration.BOLD, false))
                .append(Component.text("Tippe im Chat:\n\n/accept", NamedTextColor.DARK_AQUA)
                        .decoration(TextDecoration.BOLD, false)));
        book.setItemMeta(meta);
        return book;
    }

    private void showBook(Player player) {
        getServer().getScheduler().runTask(this, () -> {
            if (isEnabled() && player.isOnline() && !hasAccepted(player)) {
                // openBook zeigt ein virtuelles Buch, ohne einen Inventarplatz zu überschreiben.
                player.openBook(createBook());
            }
        });
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!hasAccepted(event.getPlayer())) {
            showBook(event.getPlayer());
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player && !hasAccepted(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player && !hasAccepted(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (!hasAccepted(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!RegelAnnahme.darfBefehlAusfuehren(hasAccepted(event.getPlayer()), event.getMessage())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Component.text("Du musst zuerst /accept ausführen.", NamedTextColor.RED));
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player && !hasAccepted(player)) {
            showBook(player);
        }
    }
}
