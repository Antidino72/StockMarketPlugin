package fr.antidino.stockMarket.gui;

import fr.antidino.stockMarket.StockMarket;
import fr.antidino.stockMarket.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class MarketGUI implements Listener {

    private final StockMarket stockMarket;
    private final Map<UUID, Integer> playerPage = new HashMap<>();
    private static final int ITEMS_PER_PAGE = 27;

    public MarketGUI(StockMarket stockMarket) {
        this.stockMarket = stockMarket;
    }

    public void open(Player player, int page) {
        playerPage.put(player.getUniqueId(), page);

        List<String> symbols = new ArrayList<>(stockMarket.getStockPriceMap().keySet());
        int total = symbols.size();
        int start = page * ITEMS_PER_PAGE;
        int end   = Math.min(start + ITEMS_PER_PAGE, total);
        int totalPages = (int) Math.ceil((double) total / ITEMS_PER_PAGE);

        Inventory inv = Bukkit.createInventory(null, 36,
                ChatColor.GOLD + "Stock Market | Page " + (page + 1));

        // Remplit les actions
        for (int i = start; i < end; i++) {
            String symbol = symbols.get(i);
            StockMarket.StockPrice price = stockMarket.getStockPriceMap().get(symbol);
            if (price == null) continue;

            ItemStack item = new ItemStack(Material.GOLD_INGOT);
            ItemMeta meta = item.getItemMeta();
            if (meta == null) continue;

            double current = price.getC();
            double prev    = price.getPc();
            double change  = ((current - prev) / prev) * 100;
            String trend = change >= 0
                    ? "&a▲ +" + String.format("%.2f", change) + "%"
                    : "&c▼ " + String.format("%.2f", change) + "%";
            meta.setDisplayName(
                    Utils.msg(stockMarket,"stock_item.name").replace("%symbol%", symbol)
            );
            List<String> lore = new ArrayList<>();
            lore.add(Utils.msg(stockMarket, "stock_item.price")
                    .replace("%price%", String.format("%.2f", current)));

            lore.add(Utils.msg(stockMarket, "stock_item.open")
                    .replace("%open%", String.format("%.2f", price.getO())));

            lore.add(Utils.msg(stockMarket, "stock_item.high")
                    .replace("%high%", String.format("%.2f", price.getH())));

            lore.add(Utils.msg(stockMarket, "stock_item.low")
                    .replace("%low%", String.format("%.2f", price.getL())));

            lore.add(Utils.msg(stockMarket, "stock_item.close")
                    .replace("%close%", String.format("%.2f", prev)));
            meta.setLore(lore);
            item.setItemMeta(meta);
            inv.setItem(i - start, item);
        }

        // Rangée de navigation (slots 45-53)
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

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!event.getView().getTitle().startsWith(ChatColor.GOLD + "Stock Market")) return;

        event.setCancelled(true);
        if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) return;

        String itemName = ChatColor.stripColor(
                event.getCurrentItem().getItemMeta().getDisplayName()
        );
        int currentPage = playerPage.getOrDefault(player.getUniqueId(), 0);

        if (itemName.equals("← Page précédente")) {
            open(player, currentPage - 1);
            return;
        }
        if (itemName.equals("Page suivante →")) {
            open(player, currentPage + 1);
            return;
        }

        // Clic sur une action → ouvre BuySellGUI
        StockMarket.StockPrice price = stockMarket.getStockPriceMap().get(itemName);
        if (price != null) {
            stockMarket.getBuySellGUI().open(player, itemName);
        }
    }
}