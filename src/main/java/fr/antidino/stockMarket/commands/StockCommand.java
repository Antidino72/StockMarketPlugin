package fr.antidino.stockMarket.commands;

import fr.antidino.stockMarket.StockMarket;
import fr.antidino.stockMarket.api.FinnhubClient;
import fr.antidino.stockMarket.gui.MarketGUI;
import fr.antidino.stockMarket.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;


public class StockCommand implements CommandExecutor, TabCompleter {
    StockMarket stockMarket;
    HashMap<String, StockMarket.StockPrice> stockPriceMap = new HashMap<>();

    public StockCommand(StockMarket stockMarket) {
        this.stockMarket = stockMarket;
    }
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if (strings.length == 0){
            if(commandSender instanceof Player){
                Player player = (Player) commandSender;
                stockMarket.getMarketGUI().open(player,0);
            }else {
                commandSender.sendMessage(ChatColor.DARK_RED + stockMarket.getLangConfig().getString("player_command_only"));
            }
        }
        if (strings.length == 1){
                    switch (strings[0]) {
                        case "reload":
                            reload(commandSender);
                            break;
                        case "update":
                            update(commandSender);
                            break;
                        case "menu":
                            if(commandSender instanceof Player){
                                Player player = (Player) commandSender;
                                stockMarket.getMarketGUI().open(player,0);
                            }
                            else {
                                commandSender.sendMessage(ChatColor.DARK_RED + stockMarket.getLangConfig().getString("player_command_only"));
                            }
                            break;
                        case "list":
                            list(commandSender);
                            break;
                        case "help":
                            help(commandSender);
                            break;
                        case "actions":
                            if (commandSender instanceof Player) {
                                stockMarket.getStatGUI().open(((Player) commandSender),0);
                            }else{
                                commandSender.sendMessage(ChatColor.DARK_RED +  stockMarket.getLangConfig().getString("player_command_only"));
                            }
                            break;
                        default:
                            commandSender.sendMessage(ChatColor.RED +  stockMarket.getLangConfig().getString("command_dont_exist"));
                    }

        }
        return false;
    }
    private void help(CommandSender sender){

        sender.sendMessage("§6===== §eStock Market Commands §6=====");
        sender.sendMessage(Utils.msg(stockMarket, "help_command.list"));
        sender.sendMessage(Utils.msg(stockMarket, "help_command.actions"));
        if(sender.hasPermission("stockMarket.reload")) {
            sender.sendMessage(Utils.msg(stockMarket, "help_command.reload"));
        }
        if(sender.hasPermission("stockMarket.update")) {
            sender.sendMessage(Utils.msg(stockMarket, "help_command.update"));
        }
        sender.sendMessage("§6==============================");
    }
    private void list(CommandSender commandSender) {
        commandSender.sendMessage(ChatColor.WHITE + "╔════════════════════╗");
        commandSender.sendMessage(ChatColor.GOLD + "   Stock Market");
        commandSender.sendMessage(ChatColor.WHITE + "╠════════════════════╣");

        stockMarket.getConfig().getStringList("stocks")
                .forEach(stock -> commandSender.sendMessage(
                        ChatColor.WHITE + "▸ " +
                                ChatColor.GREEN + stock
                ));

        commandSender.sendMessage(ChatColor.WHITE + "╚════════════════════╝");
    }
    private void update(CommandSender sender) {
        stockMarket.resetStockPriceMap();

        FinnhubClient finnhubClient =
                new FinnhubClient(stockMarket.getConfig().getString("api-key"));
        for (String stock : stockMarket.getConfig().getStringList("stocks")) {
            StockMarket.StockPrice stockPrice =
                    finnhubClient.getQuote(stock);
            stockPriceMap.put(stock, stockPrice);
        }
        stockMarket.setStockPriceMap(stockPriceMap);
        sender.sendMessage(ChatColor.GREEN + Utils.msg(stockMarket, "price_updated"));
    }
    private void reload(CommandSender sender) {
        stockMarket.reloadConfig();
        stockMarket.getMarketManager().reload();
        sender.sendMessage(ChatColor.GREEN + Utils.msg(stockMarket, "reload"));
    }
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if(sender.hasPermission("stockMarket.reload")){
            completions.add("reload");
        }
        if(sender.hasPermission("stockMarket.update")){
            completions.add("update");
        }

        completions.add("list");
        completions.add("menu");
        completions.add("actions");
        return completions;
    }
}