package com.randommarket;

import com.randommarket.commands.RandomMarketCommand;
import com.randommarket.config.ConfigManager;
import com.randommarket.gui.MarketGUI;
import com.randommarket.market.MarketManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class RandomMarketPlugin extends JavaPlugin {

    private static RandomMarketPlugin instance;
    private Economy economy;
    private ConfigManager configManager;
    private MarketManager marketManager;

    @Override
    public void onEnable() {
        instance = this;
        configManager = new ConfigManager(this);

        if (!setupEconomy()) {
            getLogger().warning(configManager.getPrefix() + "Vault or economy plugin not found! Economy disabled.");
        }

        marketManager = new MarketManager(this);
        marketManager.startPriceUpdateTask();

        if (getCommand("randommarket") != null) {
            getCommand("randommarket").setExecutor(new RandomMarketCommand(this));
        } else {
            getLogger().severe("randommarket command not found in plugin.yml!");
        }

        getServer().getPluginManager().registerEvents(new MarketGUI(), this);
        getLogger().info(configManager.getPrefix() + "Plugin loaded successfully!");
    }

    @Override
    public void onDisable() {
        if (marketManager != null) {
            marketManager.stopPriceUpdateTask();
        }
        getLogger().info("RandomMarket disabled.");
    }

    public void reloadPlugin() {
        configManager.loadConfig();

        if (marketManager != null) {
            marketManager.stopPriceUpdateTask();
            marketManager.startPriceUpdateTask();
        }

        getLogger().info(configManager.getPrefix() + "Reload completed!");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }

        RegisteredServiceProvider<Economy> provider = getServer().getServicesManager().getRegistration(Economy.class);
        if (provider == null) {
            return false;
        }

        economy = provider.getProvider();
        return true;
    }

    public static RandomMarketPlugin getInstance() {
        return instance;
    }

    public Economy getEconomy() {
        return economy;
    }

    public MarketManager getMarketManager() {
        return marketManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}