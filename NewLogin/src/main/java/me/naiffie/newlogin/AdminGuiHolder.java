package me.naiffie.newlogin;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.List;
import java.util.UUID;

/**
 * Identifie l'inventaire du GUI admin et porte l'état de pagination,
 * pour que le listener sache quel compte correspond à quel slot.
 */
public final class AdminGuiHolder implements InventoryHolder {

    private final int page;
    private final int totalPages;
    private final List<UUID> pageAccounts;
    private Inventory inventory;

    public AdminGuiHolder(int page, int totalPages, List<UUID> pageAccounts) {
        this.page = page;
        this.totalPages = totalPages;
        this.pageAccounts = pageAccounts;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public int getPage() {
        return page;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public List<UUID> getPageAccounts() {
        return pageAccounts;
    }
}