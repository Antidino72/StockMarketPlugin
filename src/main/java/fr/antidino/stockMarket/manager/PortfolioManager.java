package fr.antidino.stockMarket.manager;

import fr.antidino.stockMarket.StockMarket;
import fr.antidino.stockMarket.model.Portfolio;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PortfolioManager {

    private final StockMarket plugin;
    private final Map<UUID, Portfolio> portfolios = new HashMap<>();
    private File file;
    private FileConfiguration data;

    public PortfolioManager(StockMarket plugin) {
        this.plugin = plugin;
        load();
    }

    public Portfolio getPortfolio(UUID uuid) {
        // Crée le portfolio s'il n'existe pas encore
        return portfolios.computeIfAbsent(uuid, Portfolio::new);
    }

    // Achat : retourne false si le joueur n'a pas assez d'argent
    public boolean buy(UUID uuid, String symbol, int quantity, double currentPrice) {
        double total = currentPrice * quantity;

        // Vérifie le solde (Vault ou valeur custom — ici exemple avec Vault)
        Player player = Bukkit.getPlayer(uuid);
        if(!plugin.getEconomy().has(player,total)){
            player.sendMessage(ChatColor.RED + "You don't have enough coins to buy this!");
        }
        plugin.getEconomy().withdrawPlayer(player,total);
        getPortfolio(uuid).buy(symbol, quantity, currentPrice);
        save();
        return true;
    }

    // Vente : retourne false si pas assez d'actions
    public boolean sell(UUID uuid, String symbol, int quantity, double currentPrice) {
        boolean success = getPortfolio(uuid).sell(symbol, quantity);
        if (!success) return false;
        Player player = Bukkit.getPlayer(uuid);
        double total = currentPrice * quantity;
        plugin.getEconomy().depositPlayer(player, total);

        save();
        return true;
    }

    // Sauvegarde dans portfolios.yml
    public void save() {
        portfolios.forEach((uuid, portfolio) -> {
            String path = uuid.toString();
            portfolio.getStocks().forEach((symbol, qty) -> {
                data.set(path + ".stocks." + symbol + ".quantity", qty);
                data.set(path + ".stocks." + symbol + ".buyPrice", portfolio.getBuyPrice(symbol));
            });
        });
        try {
            data.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Charge depuis portfolios.yml
    public void load() {
        file = new File(plugin.getDataFolder(), "portfolios.yml");
        if (!file.exists()) {
            try { file.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        data = YamlConfiguration.loadConfiguration(file);

        for (String uuidStr : data.getKeys(false)) {
            UUID uuid = UUID.fromString(uuidStr);
            Portfolio portfolio = new Portfolio(uuid);
            if (data.contains(uuidStr + ".stocks")) {
                for (String symbol : data.getConfigurationSection(uuidStr + ".stocks").getKeys(false)) {
                    int qty      = data.getInt(uuidStr + ".stocks." + symbol + ".quantity");
                    double price = data.getDouble(uuidStr + ".stocks." + symbol + ".buyPrice");
                    portfolio.buy(symbol, qty, price);
                }
            }
            portfolios.put(uuid, portfolio);
        }
    }
}