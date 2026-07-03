package me.naiffie.newlogin;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.util.Optional;

/**
 * Avant même que le joueur ne se connecte, détermine si son pseudo
 * correspond à un compte premium Mojang et applique le skin associé.
 * Les comptes crack gardent le skin par défaut (Steve/Alex).
 */
public final class PremiumSkinListener implements Listener {

    private final NewLogin plugin;

    public PremiumSkinListener(NewLogin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (!plugin.getConfig().getBoolean("premium-check.enabled", false)) {
            return;
        }

        Optional<PremiumUtil.PremiumProfile> profile = PremiumUtil.lookup(event.getName(), plugin.getLogger());

        if (profile.isEmpty()) {
            plugin.getPremiumRegistry().clear(event.getUniqueId());
            return;
        }

        plugin.getPremiumRegistry().markPremium(event.getUniqueId());

        String skinValue = profile.get().skinValue();
        if (skinValue == null) {
            return; // premium confirmé mais texture indisponible
        }

        PlayerProfile playerProfile = event.getPlayerProfile();
        playerProfile.setProperty(new ProfileProperty("textures", skinValue, profile.get().skinSignature()));
        event.setPlayerProfile(playerProfile);
    }
}