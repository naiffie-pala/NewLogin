package me.naiffie.newlogin;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public final class AdminAccountsGui {

    private static final int SIZE = 54;
    private static final int CONTENT_SLOTS = 45; // rangées 0 à 4, dernière rangée = navigation
    private static final int SLOT_PREV = 45;
    private static final int SLOT_INFO = 49;
    private static final int SLOT_NEXT = 53;
    private static final int ACCOUNTS_PER_PAGE = CONTENT_SLOTS / 2; // paires tête+livre

    private final NewLogin plugin;

    public AdminAccountsGui(NewLogin plugin) {
        this.plugin = plugin;
    }

    public Inventory build(int page) {
        LangManager lang = plugin.getLangManager();

        List<UUID> all = new ArrayList<>(plugin.getPlayerDataStore().getRegisteredUUIDs());
        all.sort(Comparator.comparing(uuid -> {
            String name = Bukkit.getOfflinePlayer(uuid).getName();
            return name != null ? name.toLowerCase() : uuid.toString();
        }));

        int totalPages = Math.max(1, (int) Math.ceil(all.size() / (double) ACCOUNTS_PER_PAGE));
        int clampedPage = Math.max(0, Math.min(page, totalPages - 1));

        int from = clampedPage * ACCOUNTS_PER_PAGE;
        int to = Math.min(from + ACCOUNTS_PER_PAGE, all.size());
        List<UUID> pageAccounts = new ArrayList<>(all.subList(from, to));

        AdminGuiHolder holder = new AdminGuiHolder(clampedPage, totalPages, pageAccounts);
        Inventory inv = Bukkit.createInventory(holder, SIZE,
                lang.get("admin.gui-title", clampedPage + 1, totalPages));
        holder.setInventory(inv);

        int slot = 0;
        for (UUID uuid : pageAccounts) {
            inv.setItem(slot, buildHead(uuid));
            inv.setItem(slot + 1, buildBook());
            slot += 2;
        }

        if (clampedPage > 0) {
            inv.setItem(SLOT_PREV, buildNavItem(Material.ARROW, lang.get("admin.previous-page")));
        }
        if (clampedPage < totalPages - 1) {
            inv.setItem(SLOT_NEXT, buildNavItem(Material.ARROW, lang.get("admin.next-page")));
        }
        inv.setItem(SLOT_INFO, buildNavItem(Material.BOOK,
                lang.get("admin.page-info", clampedPage + 1, totalPages, all.size())));

        return inv;
    }

    private ItemStack buildHead(UUID uuid) {
        LangManager lang = plugin.getLangManager();
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
        meta.setOwningPlayer(offline);

        String name = offline.getName() != null ? offline.getName() : uuid.toString();
        meta.displayName(lang.get("admin.head-name", name));

        Long registeredAt = plugin.getPlayerDataStore().getRegisteredAt(uuid);
        String dateStr = registeredAt != null
                ? new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(registeredAt))
                : "?";

        meta.lore(List.of(lang.get("admin.head-lore-created", dateStr)));
        head.setItemMeta(meta);
        return head;
    }

    private ItemStack buildBook() {
        LangManager lang = plugin.getLangManager();
        ItemStack book = new ItemStack(Material.WRITABLE_BOOK);
        ItemMeta meta = book.getItemMeta();
        meta.displayName(lang.get("admin.book-name"));
        meta.lore(List.of(lang.get("admin.book-lore")));
        book.setItemMeta(meta);
        return book;
    }

    private ItemStack buildNavItem(Material material, Component name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name);
        item.setItemMeta(meta);
        return item;
    }
}