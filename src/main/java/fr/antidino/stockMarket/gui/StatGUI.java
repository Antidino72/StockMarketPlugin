package fr.antidino.stockMarket.gui;

import fr.antidino.stockMarket.StockMarket;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class StatGUI {
    private final StockMarket stockMarket;
    private final Map<UUID, Integer> playerPage = new HashMap<>();
    private static final int ITEMS_PER_PAGE = 27;

    public StatGUI(StockMarket stockMarket) {
        this.stockMarket = stockMarket;
    }
    public void open(Player player, int page) {
        playerPage.put(player.getUniqueId(), page);
        UUID userUUID = player.getUniqueId();
        Map<String,Integer> portfolio = stockMarket.getPortfolioManager().getPortfolio(userUUID).getStocks();
        List<String> symbols = new ArrayList<>(portfolio.keySet());
        int total = symbols.size();
        int start = page * ITEMS_PER_PAGE;
        int end   = Math.min(start + ITEMS_PER_PAGE, total);
        int totalPages = (int) Math.ceil((double) total / ITEMS_PER_PAGE);

        Inventory inv = Bukkit.createInventory(null, 36,
                ChatColor.GOLD + "Portfolio | Page " + (page + 1));

        // Remplit les actions
        for (int i = start; i < end; i++) {
            String symbol = symbols.get(i);
            ItemStack item = new ItemStack(Material.GOLD_INGOT);
            ItemMeta meta = item.getItemMeta();
            if (meta == null) continue;

            meta.setDisplayName(ChatColor.YELLOW + "" + ChatColor.BOLD + symbol);

            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.YELLOW  +Integer.toString(portfolio.get(symbol)));

            meta.setLore(lore);
            item.setItemMeta(meta);
            inv.setItem(i - start, item);
        }


        // Page précédente
        if (page > 0) {
            ItemStack prev = new ItemStack(Material.ARROW);
            ItemMeta prevMeta = prev.getItemMeta();
            prevMeta.setDisplayName(ChatColor.YELLOW + "← Page précédente");
            prev.setItemMeta(prevMeta);
            inv.setItem(ITEMS_PER_PAGE, prev);
        }

        // Info page
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName(ChatColor.WHITE + "Page " + (page + 1) + " / " + totalPages);
        info.setItemMeta(infoMeta);
        inv.setItem(ITEMS_PER_PAGE+4, info);

        // Page suivante
        if (end < total) {
            ItemStack next = new ItemStack(Material.ARROW);
            ItemMeta nextMeta = next.getItemMeta();
            nextMeta.setDisplayName(ChatColor.YELLOW + "Page suivante →");
            next.setItemMeta(nextMeta);
            inv.setItem(ITEMS_PER_PAGE+8, next);
        }

        player.openInventory(inv);
    }

}
