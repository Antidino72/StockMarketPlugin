package fr.antidino.stockMarket;

import fr.antidino.stockMarket.api.FinnhubClient;
import fr.antidino.stockMarket.commands.StockCommand;
import fr.antidino.stockMarket.commands.UpdateActions;
import fr.antidino.stockMarket.gui.BuySellGUI;
import fr.antidino.stockMarket.listenners.SelectAction;
import fr.antidino.stockMarket.manager.MarketManager;
import fr.antidino.stockMarket.manager.PortfolioManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class StockMarket extends JavaPlugin {
    Map<String, StockPrice> stockPriceMap = new HashMap<>();
    private  MarketManager marketManager;
    private final PortfolioManager portfolioManager = new  PortfolioManager(this);
    private final BuySellGUI buySellGUI = new BuySellGUI(this);
    private Economy economy;

    public Map<String, StockPrice> getStockPriceMap() {
        return stockPriceMap;
    }
    public void resetStockPriceMap() {
        this.stockPriceMap = new HashMap<>();
    }
    public void setStockPriceMap(Map<String, StockPrice> stockPriceMap) {
        this.stockPriceMap = stockPriceMap;
    }

    @Override
    public void onEnable() {
        if (!setupEconomy()) {
            getLogger().severe("Vault ou un plugin d'économie introuvable ! Désactivation...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        this.saveDefaultConfig();
        FinnhubClient client = new FinnhubClient(getConfig().getString("api-key"));
        marketManager = new MarketManager(this, client);
        marketManager.start();
        this.getServer().getPluginManager().registerEvents(new SelectAction(this), this);
        this.getServer().getPluginManager().registerEvents(buySellGUI, this);

        Objects.requireNonNull(getCommand("stock")).setExecutor(new StockCommand(this));
        Objects.requireNonNull(getCommand("updateactions")).setExecutor(new UpdateActions(this));
    }

    @Override
    public void onDisable() {
        getLogger().info("[StockMarket] plugin has been disabled!");
    }
    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp =
                getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        economy = rsp.getProvider();
        return economy != null;
    }

    public Economy getEconomy() {
        return economy;
    }
    public MarketManager getMarketManager() { return marketManager; }
    public PortfolioManager getPortfolioManager() { return portfolioManager; }
    public BuySellGUI getBuySellGUI() {
        return buySellGUI;
    }
    public static class StockPrice {
        String symbol;
        double c;
        double h;
        double l;
        double o;
        double pc;
        public StockPrice(String symbol, double c, double h, double l, double o, double pc) {
            this.symbol = symbol;
            this.c = c;
            this.h = h;
            this.l = l;
            this.o = o;
            this.pc = pc;

        }

        public double getL() {
            return l;
        }
        public void setL(double l) {
            this.l = l;
        }
        public double getO() {
            return o;
        }
        public void setO(double o) {
            this.o = o;
        }
        public double getPc() {
            return pc;
        }
        public void setPc(double pc) {
            this.pc = pc;
        }
        public double getH() {
            return h;
        }
        public void setH(double h) {
            this.h = h;
        }
        public  String getSymbol() {
            return symbol;
        }
        public void setSymbol(String symbol) {
            this.symbol = symbol;
        }
        public double getC() {
            return c;
        }
        public void setC(double c) {
            this.c = c;
        }


    }
}
