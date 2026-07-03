package me.naiffie.newlogin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class AdminGuiListener implements Listener {

    private static final int SLOT_PREV = 45;
    private static final int SLOT_NEXT = 53;

    private final NewLogin plugin;
    private final AdminAccountsGui gui;

    public AdminGuiListener(NewLogin plugin, AdminAccountsGui gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory topInventory = event.getView().getTopInventory();
        InventoryHolder holder = topInventory.getHolder();
        if (!(holder instanceof AdminGuiHolder guiHolder)) {
            return;
        }

        // On bloque tout déplacement d'item : c'est un GUI en lecture seule.
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player admin)) {
            return;
        }

        int rawSlot = event.getRawSlot();
        if (rawSlot < 0 || rawSlot >= topInventory.getSize()) {
            return; // clic dans l'inventaire du joueur, pas dans le GUI
        }

        if (rawSlot == SLOT_PREV) {
            admin.openInventory(gui.build(guiHolder.getPage() - 1));
            return;
        }
        if (rawSlot == SLOT_NEXT) {
            admin.openInventory(gui.build(guiHolder.getPage() + 1));
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() != Material.WRITABLE_BOOK) {
            return;
        }

        int headSlot = rawSlot - 1;
        List<UUID> pageAccounts = guiHolder.getPageAccounts();
        int index = headSlot / 2;
        if (headSlot < 0 || headSlot % 2 != 0 || index >= pageAccounts.size()) {
            return;
        }

        UUID target = pageAccounts.get(index);
        removePassword(admin, target);

        // On reconstruit la même page (le nombre de comptes peut avoir changé).
        admin.openInventory(gui.build(guiHolder.getPage()));
    }

    private void removePassword(Player admin, UUID target) {
        LangManager lang = plugin.getLangManager();

        plugin.getPlayerDataStore().unregister(target);
        plugin.getAuthManager().forceUnauthenticate(target);

        Player online = Bukkit.getPlayer(target);
        String targetName;
        if (online != null) {
            targetName = online.getName();
            online.kick(lang.get("admin.kick-password-reset"));
        } else {
            targetName = Objects.requireNonNullElse(Bukkit.getOfflinePlayer(target).getName(), target.toString());
        }

        admin.sendMessage(lang.get("admin.password-removed", targetName));
    }
}