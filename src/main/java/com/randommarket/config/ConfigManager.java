package com.randommarket.config;

import com.randommarket.RandomMarketPlugin;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ConfigManager {

    private final RandomMarketPlugin plugin;
    private FileConfiguration config;

    private String prefix;
    private int updateInterval;
    private double minPrice;
    private double maxPrice;

    private List<ItemConfig> availableItems;

    private String guiTitle;
    private int guiSize;
    private Material fillerItem;
    private List<Integer> guiSlots;
    private int bulkBuyAmount;

    public ConfigManager(RandomMarketPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        loadConfig();
    }

    public void loadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        this.prefix = colorize(config.getString("prefix", "&6[&eRandomMarket&6] &r"));
        this.updateInterval = config.getInt("market.update-interval", 5);
        this.minPrice = config.getDouble("market.price.min", 10.0);
        this.maxPrice = config.getDouble("market.price.max", 1000.0);

        this.guiTitle = colorize(config.getString("gui.title", "&6&lRandom Market"));
        this.guiSize = config.getInt("gui.size", 27);

        String fillerName = config.getString("gui.filler", "GRAY_STAINED_GLASS_PANE");
        Material mat = Material.matchMaterial(fillerName);
        this.fillerItem = (mat != null ? mat : Material.GRAY_STAINED_GLASS_PANE);

        this.guiSlots = config.getIntegerList("gui.slots");
        if (guiSlots == null || guiSlots.isEmpty()) {
            this.guiSlots = Arrays.asList(10, 13, 16);
        }

        this.bulkBuyAmount = config.getInt("gui.bulk-buy", 5);

        loadItems();
    }

    private void loadItems() {
        availableItems = new ArrayList<>();

        List<Map<?, ?>> itemList = config.getMapList("market.items");
        if (itemList == null || itemList.isEmpty()) {
            loadDefaultItems();
            return;
        }

        for (Map<?, ?> raw : itemList) {
            try {
                String materialName = (String) raw.get("material");
                if (materialName == null) {
                    plugin.getLogger().warning("Item missing material! Skipped.");
                    continue;
                }

                Material material = Material.matchMaterial(materialName);
                if (material == null) {
                    plugin.getLogger().warning("Invalid material: " + materialName);
                    continue;
                }

                String displayName;
                if (raw.containsKey("display-name")) {
                    displayName = colorize((String) raw.get("display-name"));
                } else {
                    displayName = material.name();
                }

                Object minVal = raw.get("min-amount");
                int minAmount = (minVal instanceof Number) ? ((Number) minVal).intValue() : 1;

                Object maxVal = raw.get("max-amount");
                int maxAmount = (maxVal instanceof Number) ? ((Number) maxVal).intValue() : 1;

                Object priceVal = raw.get("base-price");
                double basePrice = (priceVal instanceof Number) ? ((Number) priceVal).doubleValue() : 10.0;

                availableItems.add(new ItemConfig(material, displayName, minAmount, maxAmount, basePrice));

            } catch (Exception e) {
                plugin.getLogger().warning("Error loading item: " + e.getMessage());
            }
        }

        if (availableItems.isEmpty()) {
            loadDefaultItems();
        }
    }

    private void loadDefaultItems() {
        plugin.getLogger().warning("market.items not found in config, loading default items.");
        availableItems.add(new ItemConfig(Material.DIAMOND, "&bDiamond", 1, 5, 100.0));
        availableItems.add(new ItemConfig(Material.EMERALD, "&aEmerald", 1, 10, 50.0));
        availableItems.add(new ItemConfig(Material.GOLD_INGOT, "&6Gold Ingot", 5, 20, 30.0));
    }

    public String getPrefix() { return prefix; }
    public int getUpdateInterval() { return updateInterval; }
    public double getMinPrice() { return minPrice; }
    public double getMaxPrice() { return maxPrice; }
    public List<ItemConfig> getAvailableItems() { return availableItems; }

    public String getGuiTitle() { return guiTitle; }
    public int getGuiSize() { return guiSize; }
    public Material getFillerItem() { return fillerItem; }
    public List<Integer> getGuiSlots() { return guiSlots; }
    public int getBulkBuyAmount() { return bulkBuyAmount; }

    public ItemConfig getRandomItem(Random random) {
        if (availableItems.isEmpty()) return null;
        return availableItems.get(random.nextInt(availableItems.size()));
    }

    private String colorize(String text) {
        return text == null ? "" : text.replace("&", "§");
    }

    public static class ItemConfig {
        private final Material material;
        private final String displayName;
        private final int minAmount;
        private final int maxAmount;
        private final double basePrice;

        public ItemConfig(Material material, String displayName, int minAmount, int maxAmount, double basePrice) {
            this.material = material;
            this.displayName = displayName;
            this.minAmount = minAmount;
            this.maxAmount = maxAmount;
            this.basePrice = basePrice;
        }

        public Material getMaterial() { return material; }
        public String getDisplayName() { return displayName; }
        public int getMinAmount() { return minAmount; }
        public int getMaxAmount() { return maxAmount; }
        public double getBasePrice() { return basePrice; }
    }
}