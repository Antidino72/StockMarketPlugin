package fr.antidino.stockMarket.model;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Portfolio {

    private final UUID playerUUID;
    // symbole → quantité possédée
    private final Map<String, Integer> stocks = new HashMap<>();
    // symbole → prix moyen d'achat
    private final Map<String, Double> buyPrices = new HashMap<>();

    public Portfolio(UUID playerUUID) {
        this.playerUUID = playerUUID;
    }

    public void buy(String symbol, int quantity, double price) {
        stocks.put(symbol, stocks.getOrDefault(symbol, 0) + quantity);
        buyPrices.put(symbol, price); // prix d'achat pour calculer le profit
    }

    public boolean sell(String symbol, int quantity) {
        int owned = stocks.getOrDefault(symbol, 0);
        if (owned < quantity) return false; // pas assez d'actions
        if (owned - quantity == 0) {
            stocks.remove(symbol);
            buyPrices.remove(symbol);
        } else {
            stocks.put(symbol, owned - quantity);
        }
        return true;
    }

    public int getQuantity(String symbol) {
        return stocks.getOrDefault(symbol, 0);
    }

    public double getBuyPrice(String symbol) {
        return buyPrices.getOrDefault(symbol, 0.0);
    }

    public Map<String, Integer> getStocks() {
        return stocks;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }
}