package fr.antidino.stockMarket.manager.lang;

import fr.antidino.stockMarket.StockMarket;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class LoadLangFileManager {
    StockMarket plugin;
    File file;
    YamlConfiguration config;

    public LoadLangFileManager(StockMarket plugin) {
        this.plugin = plugin;
}
    public YamlConfiguration getConfig() {
        return config;
    }
    public void load(String language) {

        String path = "lang/" + language + ".yml";

        plugin.saveResource(path, false);

        file = new File(plugin.getDataFolder(), path);
        config = YamlConfiguration.loadConfiguration(file);
    }
}

