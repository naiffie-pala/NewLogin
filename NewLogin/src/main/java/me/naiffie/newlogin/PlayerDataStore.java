package me.naiffie.newlogin;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public final class PlayerDataStore {

    private final JavaPlugin plugin;
    private final File file;
    private final YamlConfiguration config;

    public PlayerDataStore(JavaPlugin plugin) {
        this.plugin = plugin;
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        this.file = new File(plugin.getDataFolder(), "players.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public boolean isRegistered(UUID uuid) {
        return config.contains("players." + uuid + ".hash");
    }

    public void registerHash(UUID uuid, String bcryptHash) {
        String path = "players." + uuid;
        config.set(path + ".hash", bcryptHash);
        if (!config.contains(path + ".registeredAt")) {
            config.set(path + ".registeredAt", System.currentTimeMillis());
        }
        save();
    }

    public String getHash(UUID uuid) {
        return config.getString("players." + uuid + ".hash");
    }

    public Long getRegisteredAt(UUID uuid) {
        String path = "players." + uuid + ".registeredAt";
        return config.contains(path) ? config.getLong(path) : null;
    }

    /**
     * Supprime totalement les données du joueur (hash + date d'inscription).
     * Il devra se réinscrire à sa prochaine connexion.
     */
    public void unregister(UUID uuid) {
        config.set("players." + uuid, null);
        save();
    }

    public Set<UUID> getRegisteredUUIDs() {
        ConfigurationSection section = config.getConfigurationSection("players");
        if (section == null) {
            return Set.of();
        }
        Set<UUID> uuids = new HashSet<>();
        for (String key : section.getKeys(false)) {
            try {
                uuids.add(UUID.fromString(key));
            } catch (IllegalArgumentException ignored) {
                // clé malformée, on ignore
            }
        }
        return uuids;
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Impossible de sauvegarder players.yml", e);
        }
    }
}