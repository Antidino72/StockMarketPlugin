package fr.antidino.stockMarket.utils;

import fr.antidino.stockMarket.StockMarket;
import org.bukkit.ChatColor;

public class Utils {

    public static String msg (StockMarket stockMarket, String path){
        return ChatColor.translateAlternateColorCodes('&',
                    stockMarket.getLangConfig().getString(path, "Missing : " +path)
                );
    }
}
