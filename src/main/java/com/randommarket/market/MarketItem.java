package com.randommarket.market;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class MarketItem {

    private final Material material;
    private final int amount;
    private double price;
    private final String displayName;

    public MarketItem(Material material, int amount, double price, String displayName) {
        this.material = material;
        this.amount = amount;
        this.price = price;
        this.displayName = displayName;
    }

    public Material getMaterial() {
        return material;
    }

    public int getAmount() {
        return amount;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ItemStack toItemStack() {
        ItemStack item = new ItemStack(material, amount);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(color(displayName));

            List<String> lore = new ArrayList<>();
            lore.add("§7Amount: §e" + amount);
            lore.add("§7Price: §a" + price);
            lore.add("");
            lore.add("§eClick to purchase!");

            meta.setLore(lore);
            item.setItemMeta(meta);
        }

        return item;
    }

    private String color(String text) {
        return text.replace("&", "§");
    }
}