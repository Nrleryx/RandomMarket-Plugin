package com.randommarket.market;

import com.randommarket.RandomMarketPlugin;
import com.randommarket.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MarketManager {

    private final RandomMarketPlugin plugin;
    private final ConfigManager configManager;
    private final List<MarketItem> marketItems;
    private final Random random;

    private BukkitTask priceUpdateTask;

    public MarketManager(RandomMarketPlugin plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
        this.marketItems = new ArrayList<>();
        this.random = new Random();

        updateMarketItems();
    }

    public void startPriceUpdateTask() {
        int minutes = configManager.getUpdateInterval();
        long ticks = minutes * 60L * 20L;

        priceUpdateTask = new BukkitRunnable() {
            @Override
            public void run() {
                updateMarketItems();
            }
        }.runTaskTimer(plugin, ticks, ticks);
    }

    public void stopPriceUpdateTask() {
        if (priceUpdateTask != null) {
            priceUpdateTask.cancel();
            priceUpdateTask = null;
        }
    }

    private void updateMarketItems() {
        marketItems.clear();

        List<ConfigManager.ItemConfig> items = new ArrayList<>(configManager.getAvailableItems());

        for (int i = 0; i < 3; i++) {
            if (items.isEmpty()) break;

            int index = random.nextInt(items.size());
            ConfigManager.ItemConfig item = items.remove(index);

            int amount = item.getMinAmount() +
                    random.nextInt(item.getMaxAmount() - item.getMinAmount() + 1);

            double basePrice = item.getBasePrice();
            
            double unitPriceMultiplier = calculateUnitPriceByQuantity(amount, item.getMinAmount(), item.getMaxAmount());
            
            double unitPrice = basePrice * unitPriceMultiplier;
            
            double totalPrice = unitPrice * amount;
            
            totalPrice = Math.round(totalPrice * 100.0) / 100.0;

            totalPrice = Math.max(totalPrice, configManager.getMinPrice());
            totalPrice = Math.min(totalPrice, configManager.getMaxPrice());

            marketItems.add(new MarketItem(
                    item.getMaterial(),
                    amount,
                    totalPrice,
                    item.getDisplayName()
            ));
        }

        plugin.getLogger().info(configManager.getPrefix() + "§aMarket items updated!");
        sendMarketUpdateAnnouncement();
    }

    private double calculateUnitPriceByQuantity(int amount, int minAmount, int maxAmount) {
        double baseVariation = 0.5 + (random.nextDouble() * 1.0);
        
        if (maxAmount <= minAmount) {
            return baseVariation;
        }
        
        double quantityRatio = (double) (amount - minAmount) / (maxAmount - minAmount);
        
        double discount = quantityRatio * 0.4;
        
        double finalMultiplier = baseVariation * (1.0 - discount);
        
        return Math.max(0.3, finalMultiplier);
    }

    private void sendMarketUpdateAnnouncement() {
        String prefix = configManager.getPrefix();
        String message = prefix + "§6§l[Market Updated!] §r§7New items available! Use §e/randommarket §7to open the market!";
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(message);
        }
    }

    public List<MarketItem> getMarketItems() {
        return new ArrayList<>(marketItems);
    }
}