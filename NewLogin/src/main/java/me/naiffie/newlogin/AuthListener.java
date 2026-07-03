package me.naiffie.newlogin;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class AuthListener implements Listener {

    private final NewLogin plugin;
    private final RegisterDialog registerDialog;
    private final LoginDialog loginDialog;

    public AuthListener(NewLogin plugin, RegisterDialog registerDialog, LoginDialog loginDialog) {
        this.plugin = plugin;
        this.registerDialog = registerDialog;
        this.loginDialog = loginDialog;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var uuid = player.getUniqueId();

        if (!plugin.getPlayerDataStore().isRegistered(uuid)) {
            player.showDialog(registerDialog.build(true));
            return;
        }

        boolean premiumEnabled = plugin.getConfig().getBoolean("premium-check.enabled", false);
        if (premiumEnabled && plugin.getPremiumRegistry().isPremium(uuid)) {
            plugin.getAuthManager().setAuthenticated(uuid);
            player.sendMessage(plugin.getLangManager().get("login.auto-premium"));
            return;
        }

        long timeoutSeconds = plugin.getConfig().getLong("session-timeout-seconds", 0);
        if (plugin.getAuthManager().tryResumeSession(uuid, timeoutSeconds)) {
            player.sendMessage(plugin.getLangManager().get("login.auto-resumed"));
            return;
        }

        player.showDialog(loginDialog.build());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        var uuid = event.getPlayer().getUniqueId();
        plugin.getAuthManager().handleQuit(uuid);
        plugin.getPremiumRegistry().clear(uuid);
    }
}