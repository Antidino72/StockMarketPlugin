package fr.antidino.stockMarket.gui;

import fr.antidino.stockMarket.StockMarket;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MarketGUI {

    private final Map<ItemStack, String> actions = new HashMap<>();

    public MarketGUI(Player player, StockMarket stockMarket) {

        Inventory inv = Bukkit.createInventory(
                null,                          // ← null, pas player (sinon double inventaire)
                9,
                ChatColor.GOLD + "Stock Market"
        );

        stockMarket.getStockPriceMap().forEach((symbol, stockPrice) -> {

            ItemStack item = new ItemStack(Material.GOLD_INGOT);  // ← nom de variable unique
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                meta.setDisplayName(ChatColor.YELLOW + "" + ChatColor.BOLD + symbol);

                double current = stockPrice.getC();
                double prev    = stockPrice.getPc();
                double change  = ((current - prev) / prev) * 100;
                String trend   = change >= 0
                        ? ChatColor.GREEN + "▲ +" + String.format("%.2f", change) + "%"
                        : ChatColor.RED   + "▼ "  + String.format("%.2f", change) + "%";

                List<String> lore = new ArrayList<>();
                lore.add(ChatColor.BLUE + "Prix actuel : "  + ChatColor.WHITE + String.format("%.2f", current) + "$");
                lore.add(ChatColor.BLUE + "Ouverture : "    + ChatColor.WHITE + String.format("%.2f", stockPrice.getO()) + "$");
                lore.add(ChatColor.BLUE + "Max du jour : "  + ChatColor.WHITE + String.format("%.2f", stockPrice.getH()) + "$");
                lore.add(ChatColor.BLUE + "Min du jour : "  + ChatColor.WHITE + String.format("%.2f", stockPrice.getL()) + "$");
                lore.add(ChatColor.BLUE + "Clôture hier : " + ChatColor.WHITE + String.format("%.2f", prev) + "$");
                lore.add("");
                lore.add(ChatColor.BLUE + "Variation : " + trend);

                meta.setLore(lore);
                item.setItemMeta(meta);
            }

            inv.addItem(item);
            symbol = ChatColor.stripColor(symbol);
            actions.put(item, symbol);
        });                                    // ← ); pour fermer le forEach

        player.openInventory(inv);
    }

    public Map<ItemStack, String> getActions() {
        return actions;
    }
}