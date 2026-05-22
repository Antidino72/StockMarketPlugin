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

public class BuySellGUI implements Listener {

    private final StockMarket stockMarket;
    private final Set<UUID> cooldown = new HashSet<>();
    // Map pour savoir quel joueur regarde quelle action
    private final Map<UUID, String> playerAction = new HashMap<>();

    public BuySellGUI(StockMarket stockMarket) {
        this.stockMarket = stockMarket;
    }


    public void open(Player player, String action) {
        String actionName =  ChatColor.stripColor(action);
        playerAction.put(player.getUniqueId(), actionName);

        Inventory inventory = Bukkit.createInventory(null, 9, ChatColor.GOLD+actionName + " market");

        // Bouton retour
        ItemStack back = new ItemStack(Material.RED_WOOL);
        ItemMeta backMeta = back.getItemMeta();
        backMeta.setDisplayName(Utils.msg(stockMarket,"back_button"));
        back.setItemMeta(backMeta);
        inventory.setItem(0, back);

        // Bouton achat/vente
        int numberActions = stockMarket.getPortfolioManager()
                .getPortfolio(player.getUniqueId())
                .getQuantity(action);

        ItemStack buyitem = new ItemStack(Material.GOLD_NUGGET);
        ItemMeta buyMeta = buyitem.getItemMeta();
        buyMeta.setDisplayName(Utils.msg(stockMarket,"buy_sell_button"));

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Vous possédez : " + ChatColor.GREEN + numberActions + " action(s)");
        lore.add("");
        lore.add(ChatColor.GREEN + "Clic gauche " + ChatColor.WHITE + "→ Acheter");
        lore.add(ChatColor.RED   + "Clic droit "  + ChatColor.WHITE + "→ Vendre");
        buyMeta.setLore(lore);
        buyitem.setItemMeta(buyMeta);
        inventory.setItem(4, buyitem);

        player.openInventory(inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        String action = playerAction.get(player.getUniqueId());
        if (action == null) {
            return;}
        if (!event.getView().getTitle().equalsIgnoreCase(ChatColor.GOLD+ action + " market")){

            return;}

        event.setCancelled(true);

        if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) {
            return;}

        // Cooldown
        if (cooldown.contains(player.getUniqueId())) {
            player.sendMessage(Utils.msg(stockMarket, "wait_before_click"));
            return;
        }
        cooldown.add(player.getUniqueId());
        Bukkit.getScheduler().runTaskLater(stockMarket, () ->
                cooldown.remove(player.getUniqueId()), 20L
        );

        String itemName = ChatColor.stripColor(event.getCurrentItem().getItemMeta().getDisplayName());

        // Bouton retour
        if (itemName.equalsIgnoreCase(ChatColor.stripColor(Utils.msg(stockMarket, "back_button")))) {
            stockMarket.getMarketGUI().open(player,0);
            playerAction.remove(player.getUniqueId()); // nettoie
            return;
        }

        // Bouton achat/vente
        if (!itemName.equalsIgnoreCase(ChatColor.stripColor(Utils.msg(stockMarket, "buy_sell_button")))) {
            return;
        }
        action = ChatColor.stripColor(action);
        StockMarket.StockPrice price = stockMarket.getStockPriceMap().get(action);
        if (price == null) {
            player.sendMessage(action);
            player.sendMessage(Utils.msg(stockMarket,"price_unavailable"));
            return;
        }

        if (event.isLeftClick()) {
            boolean success = stockMarket.getPortfolioManager().buy(
                    player.getUniqueId(), action, 1, price.getC()
            );
            player.sendMessage(success
                    ? Utils.msg(stockMarket,"stock_buy_success")
                    .replace("%stock%", action)
                    .replace("%price%", String.format("%.2f", price.getC()))
                    : Utils.msg(stockMarket,"not_enough_funds"));


        } else if (event.isRightClick()) {
            boolean success = stockMarket.getPortfolioManager().sell(
                    player.getUniqueId(), action, 1, price.getC()
            );
            player.sendMessage(success
                    ? Utils.msg(stockMarket,"stock_sell_success")
                    .replace("%stock%", action)
                    .replace("%price%", String.format("%.2f", price.getC()))
                    : Utils.msg(stockMarket,"stock_not_owned")
            );

        // Rafraîchit le GUI pour mettre à jour le nombre d'actions
        open(player, action);
    }
}
}