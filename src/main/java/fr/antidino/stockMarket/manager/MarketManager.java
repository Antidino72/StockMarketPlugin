package fr.antidino.stockMarket.manager;

import fr.antidino.stockMarket.StockMarket;
import fr.antidino.stockMarket.api.FinnhubClient;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MarketManager {

    private final StockMarket stockMarket;
    private final FinnhubClient client;


    private final Map<String, StockMarket.StockPrice> cache = new HashMap<>();

    private List<String> symbols;
    private int refreshSeconds;

    public MarketManager(StockMarket plugin, FinnhubClient client) {
        this.stockMarket = plugin;
        this.client = client;
        this.symbols = plugin.getConfig().getStringList("stocks");
        this.refreshSeconds = plugin.getConfig().getInt("refresh-seconds", 60);
    }
    public void reload() {
        client.setApiKey(stockMarket.getConfig().getString("api-key"));
        symbols = stockMarket.getConfig().getStringList("stocks");
        refreshSeconds = stockMarket.getConfig().getInt("refresh-seconds", 60);
    }
    public void start() {
        long ticks = refreshSeconds * 20L; // secondes → ticks Bukkit

        new BukkitRunnable() {
            @Override
            public void run() {
                for (String symbol : symbols) {
                    StockMarket.StockPrice price = client.getQuote(symbol);
                    if (price != null) {
                        cache.put(symbol, price);
                    }
                }
                stockMarket.setStockPriceMap(cache);
                String message = stockMarket.getLangConfig()
                        .getString("price_updated_console")
                        .replace("%stocks%", String.valueOf(cache.size()));
                message = ChatColor.stripColor(
                        ChatColor.translateAlternateColorCodes('&', message)
                );
                Bukkit.getLogger().info("[StockMarket] " + message);
            }

        }.runTaskTimerAsynchronously(stockMarket, 60L, ticks);
    }
}