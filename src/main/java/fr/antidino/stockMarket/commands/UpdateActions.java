package fr.antidino.stockMarket.commands;

import fr.antidino.stockMarket.StockMarket;
import fr.antidino.stockMarket.api.FinnhubClient;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.HashMap;

public class UpdateActions implements CommandExecutor {
    StockMarket stockMarket;
    HashMap<String, StockMarket.StockPrice> stockPriceMap = new HashMap<>();
    public UpdateActions(StockMarket stockMarket) {
        this.stockMarket = stockMarket;
    }
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        stockMarket.resetStockPriceMap();
        for (String stock : stockMarket.getConfig().getStringList("stocks")) {
            FinnhubClient finnhubClient = new FinnhubClient(stockMarket.getConfig().getString("api-key"));
            StockMarket.StockPrice stockPrice = finnhubClient.getQuote(stock);
            stockPriceMap.put(stock, stockPrice);
        }
        stockMarket.setStockPriceMap(stockPriceMap);
        commandSender.sendMessage(ChatColor.GREEN + "Stock Price Updated");
        return true;
    }
}
