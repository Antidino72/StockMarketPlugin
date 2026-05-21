package fr.antidino.stockMarket.listenners;

import fr.antidino.stockMarket.StockMarket;
import fr.antidino.stockMarket.gui.BuySellGUI;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class SelectAction implements Listener {
    StockMarket stockMarket;

    public SelectAction(StockMarket stockMarket) {
        this.stockMarket = stockMarket;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {

        if (!(e.getWhoClicked() instanceof Player))
            return;

        if (!e.getView().getTitle().equals(ChatColor.GOLD + "Stock Market"))
            return;

        e.setCancelled(true);

        Player player = (Player) e.getWhoClicked();

        ItemStack item = e.getCurrentItem();

        if (item == null
                || item.getType() == Material.AIR
                || item.getType() != Material.GOLD_INGOT)
            return;

        if(item.getItemMeta() == null)
            return;
        String itemName = ChatColor.RESET+ item.getItemMeta().getDisplayName();
        stockMarket.getBuySellGUI().open(player, itemName);
    }
}