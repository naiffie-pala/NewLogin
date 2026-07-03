package me.naiffie.newlogin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;

/**
 * Charge les messages depuis /lang/<langue>.yml (défini par 'language'
 * dans config.yml) et les convertit en Component (support des codes
 * couleur &).
 */
public final class LangManager {

    private final JavaPlugin plugin;
    private YamlConfiguration messages;
    private String language;

    public LangManager(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        this.language = plugin.getConfig().getString("language", "fr");
        saveDefaultLangFiles();

        File langFile = new File(plugin.getDataFolder(), "lang/" + language + ".yml");
        if (!langFile.exists()) {
            plugin.getLogger().warning("Fichier de langue introuvable pour '" + language + "', repli sur 'en'.");
            language = "en";
            langFile = new File(plugin.getDataFolder(), "lang/en.yml");
        }

        this.messages = YamlConfiguration.loadConfiguration(langFile);

        // Complète avec les valeurs par défaut embarquées dans le jar,
        // au cas où une clé aurait été ajoutée depuis la dernière mise à jour.
        try (InputStream defStream = plugin.getResource("lang/" + language + ".yml")) {
            if (defStream != null) {
                YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defStream, StandardCharsets.UTF_8));
                messages.setDefaults(defaults);
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Impossible de charger les valeurs par défaut de langue", e);
        }
    }

    private void saveDefaultLangFiles() {
        saveResourceIfMissing("lang/fr.yml");
        saveResourceIfMissing("lang/en.yml");
    }

    private void saveResourceIfMissing(String resourcePath) {
        File target = new File(plugin.getDataFolder(), resourcePath);
        if (!target.exists()) {
            plugin.saveResource(resourcePath, false);
        }
    }

    public Component get(String key, Object... placeholders) {
        String raw = messages.getString(key, key);
        for (int i = 0; i < placeholders.length; i++) {
            raw = raw.replace("{" + i + "}", String.valueOf(placeholders[i]));
        }
        return LegacyComponentSerializer.legacyAmpersand().deserialize(raw);
    }
}