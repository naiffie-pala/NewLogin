package me.naiffie.newlogin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class NewLoginCommand implements CommandExecutor {

    private final NewLogin plugin;
    private final AdminAccountsGui gui;

    public NewLoginCommand(NewLogin plugin, AdminAccountsGui gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        LangManager lang = plugin.getLangManager();

        if (args.length == 0 || !args[0].equalsIgnoreCase("admin")) {
            sender.sendMessage(lang.get("admin.usage"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(lang.get("admin.players-only"));
            return true;
        }

        if (!player.hasPermission("newlogin.admin")) {
            player.sendMessage(lang.get("admin.no-permission"));
            return true;
        }

        int page = 0;
        if (args.length >= 2) {
            try {
                page = Math.max(0, Integer.parseInt(args[1]) - 1);
            } catch (NumberFormatException ignored) {
                // page invalide -> on retombe sur la page 0
            }
        }

        player.openInventory(gui.build(page));
        return true;
    }
}