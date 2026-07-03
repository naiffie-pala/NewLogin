package me.naiffie.newlogin;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class RegisterListener implements Listener {

    private final NewLogin plugin;
    private final RegisterDialog registerDialog;

    public RegisterListener(NewLogin plugin, RegisterDialog registerDialog) {
        this.plugin = plugin;
        this.registerDialog = registerDialog;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        if (!plugin.getPlayerDataStore().isRegistered(player.getUniqueId())) {
            player.showDialog(registerDialog.build(true));
        }
    }
}