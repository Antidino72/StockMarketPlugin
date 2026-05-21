package fr.antidino.stockMarket.commands;

import fr.antidino.stockMarket.StockMarket;
import fr.antidino.stockMarket.gui.MarketGUI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;



public class StockCommand implements CommandExecutor {
    StockMarket stockMarket;
    public StockCommand(StockMarket stockMarket) {
        this.stockMarket = stockMarket;
    }

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if(commandSender instanceof Player){
            Player player = (Player) commandSender;
            MarketGUI marketGUI = new MarketGUI(player,stockMarket);
        }
        else {
            commandSender.sendMessage(ChatColor.DARK_RED + "Sorry, players only!");
        }
        return false;
    }




}
