package de.lightrixx.rulesbook;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public record RegelKonfiguration(RegelStand stand, String titel, String autor, List<String> seiten,
        boolean beimBeitritt, boolean erneutAnbieten, boolean inventarSperren, boolean wegwerfenSperren,
        boolean lesenErforderlich, Set<String> erlaubteBefehle, int oeffnenTicks,
        Map<String, String> nachrichten) {
    private static final MiniMessage MINI = MiniMessage.builder().strict(true).build();

    public RegelKonfiguration {
        seiten = List.copyOf(seiten);
        erlaubteBefehle = Set.copyOf(erlaubteBefehle);
        nachrichten = Map.copyOf(nachrichten);
    }

    public static RegelKonfiguration laden(JavaPlugin plugin) throws IOException {
        var config = lesen(plugin, "config.yml");
        var messages = lesen(plugin, "messages.yml");
        try {
            var stand = new RegelStand(text(config, "regeln.version"), text(config, "regeln.bisherige-version"),
                    zahl(config, "annahme.lesefrist-sekunden", 0, 3600));
            String titel = text(config, "buch.titel"), autor = text(config, "buch.autor");
            if (titel.length() > 32 || autor.length() > 64) throw new IllegalArgumentException("Buchtitel höchstens 32, Autor höchstens 64 Zeichen.");
            List<String> seiten = texte(config, "buch.seiten");
            if (seiten.isEmpty() || seiten.size() > 100 || seiten.stream().anyMatch(s -> s.isBlank() || s.length() > 4096)) {
                throw new IllegalArgumentException("Das Buch braucht 1–100 Seiten mit jeweils höchstens 4096 Zeichen.");
            }
            for (String seite : seiten) MINI.deserialize(seite);
            var nachrichten = new java.util.HashMap<String, String>();
            for (String key : messages.getKeys(true)) if (!messages.isConfigurationSection(key)) {
                Object raw = messages.get(key);
                if (!(raw instanceof String value) || (!key.equals("prefix") && value.isBlank())) throw new IllegalArgumentException("Text fehlt: " + key);
                MINI.deserialize(value);
                nachrichten.put(key, value);
            }
            Set<String> erlaubt = texte(config, "annahme.erlaubte-befehle").stream()
                    .map(s -> s.toLowerCase(java.util.Locale.ROOT).replaceFirst("^/", ""))
                    .collect(Collectors.toUnmodifiableSet());
            if (erlaubt.stream().anyMatch(s -> !s.matches("[a-z0-9_:-]+"))) throw new IllegalArgumentException("Erlaubte Befehle nur als Befehlsname ohne Argumente eintragen.");
            return new RegelKonfiguration(stand, titel, autor, seiten, bool(config, "anzeige.beim-beitritt"),
                    bool(config, "anzeige.erneut-anbieten"), bool(config, "annahme.inventar-sperren"),
                    bool(config, "annahme.wegwerfen-sperren"), bool(config, "annahme.buch-vorher-oeffnen"),
                    erlaubt, zahl(config, "anzeige.verzoegerung-ticks", 1, 1200), nachrichten);
        } catch (RuntimeException failure) {
            throw new IOException("Ungültige RulesBook-Konfiguration: " + failure.getMessage(), failure);
        }
    }

    static YamlConfiguration lesen(JavaPlugin plugin, String name) throws IOException {
        try {
            var standard = new YamlConfiguration();
            try (var input = plugin.getResource(name)) {
                if (input == null) throw new IOException("Vorlage fehlt: " + name);
                standard.load(new InputStreamReader(input, StandardCharsets.UTF_8));
            }
            var file = new java.io.File(plugin.getDataFolder(), name);
            if (!file.exists()) plugin.saveResource(name, false);
            var yaml = new YamlConfiguration();
            if (java.nio.file.Files.size(file.toPath()) > 1024 * 1024) throw new IOException(name + " ist größer als 1 MiB.");
            String content = java.nio.file.Files.readString(file.toPath(), StandardCharsets.UTF_8);
            var options = new org.yaml.snakeyaml.LoaderOptions(); options.setAllowDuplicateKeys(false); options.setCodePointLimit(1024 * 1024);
            new org.yaml.snakeyaml.Yaml(new org.yaml.snakeyaml.constructor.SafeConstructor(options)).load(content);
            yaml.loadFromString(content);
            if (yaml.getKeys(false).isEmpty()) throw new IOException(name + " ist leer.");
            for (String key : standard.getKeys(true)) {
                if (standard.isConfigurationSection(key) && yaml.contains(key) && !yaml.isConfigurationSection(key)) {
                    throw new IOException("Abschnitt erwartet: " + key);
                }
            }
            yaml.setDefaults(standard);
            yaml.options().copyDefaults(true);
            return yaml;
        } catch (Exception failure) {
            throw new IOException(name + " konnte nicht geladen werden. Die Datei bleibt erhalten.", failure);
        }
    }

    public Component nachricht(String key, Map<String, String> values) {
        var resolvers = values.entrySet().stream().map(e -> Placeholder.unparsed(e.getKey(), e.getValue()))
                .toArray(net.kyori.adventure.text.minimessage.tag.resolver.TagResolver[]::new);
        return MINI.deserialize(nachrichten.getOrDefault("prefix", "") + nachrichten.getOrDefault(key, key), resolvers);
    }

    public Component seite(String value, String player) {
        return MINI.deserialize(value, Placeholder.unparsed("spieler", player),
                Placeholder.unparsed("version", stand.version())).colorIfAbsent(net.kyori.adventure.text.format.NamedTextColor.BLACK);
    }

    private static String text(YamlConfiguration yaml, String key) {
        if (!(yaml.get(key) instanceof String value) || value.isBlank()) throw new IllegalArgumentException("Text fehlt: " + key);
        return value;
    }

    private static boolean bool(YamlConfiguration yaml, String key) {
        if (!(yaml.get(key) instanceof Boolean value)) throw new IllegalArgumentException("true oder false erwartet: " + key);
        return value;
    }

    private static int zahl(YamlConfiguration yaml, String key, int min, int max) {
        if (!(yaml.get(key) instanceof Integer value) || value < min || value > max) throw new IllegalArgumentException("Ungültige Zahl: " + key);
        return value;
    }

    private static List<String> texte(YamlConfiguration yaml, String key) {
        if (!(yaml.get(key) instanceof List<?> list) || list.stream().anyMatch(v -> !(v instanceof String))) {
            throw new IllegalArgumentException("Textliste erwartet: " + key);
        }
        return list.stream().map(String.class::cast).toList();
    }
}
