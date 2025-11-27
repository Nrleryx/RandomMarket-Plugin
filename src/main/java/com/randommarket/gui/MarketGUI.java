package com.randommarket.gui;

import com.randommarket.RandomMarketPlugin;
import com.randommarket.config.ConfigManager;
import com.randommarket.market.MarketItem;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class MarketGUI implements Listener {

    public static void openGUI(Player player) {
        RandomMarketPlugin plugin = RandomMarketPlugin.getInstance();
        ConfigManager config = plugin.getConfigManager();
        
        String guiTitle = config.getGuiTitle();
        int guiSize = config.getGuiSize();
        Material fillerItem = config.getFillerItem();
        List<Integer> guiSlots = config.getGuiSlots();
        
        Inventory gui = Bukkit.createInventory(null, guiSize, guiTitle);

        ItemStack glass = new ItemStack(fillerItem);
        ItemMeta glassMeta = glass.getItemMeta();
        if (glassMeta != null) {
            glassMeta.setDisplayName(" ");
            glass.setItemMeta(glassMeta);
        }

        for (int i = 0; i < guiSize; i++) {
            gui.setItem(i, glass);
        }

        List<MarketItem> items = plugin.getMarketManager().getMarketItems();
        Economy economy = plugin.getEconomy();
        String currencyName = economy != null ? economy.currencyNamePlural() : "";

        for (int i = 0; i < items.size() && i < guiSlots.size(); i++) {
            MarketItem marketItem = items.get(i);
            ItemStack item = marketItem.toItemStack();
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                meta.setDisplayName(marketItem.getDisplayName());

                List<String> lore = new ArrayList<>();
                lore.add("§7─────────────────");
                lore.add("§7Amount: §e" + marketItem.getAmount());
                
                double totalPrice = marketItem.getPrice();
                double unitPrice = totalPrice / marketItem.getAmount();
                unitPrice = Math.round(unitPrice * 100.0) / 100.0;
                
                lore.add("§7Unit Price: §6" + unitPrice + " §7" + currencyName);
                lore.add("§eTotal Price: §6" + totalPrice + " §7" + currencyName);
                lore.add("§7─────────────────");
                lore.add("§a➤ Click to purchase!");
                meta.setLore(lore);

                item.setItemMeta(meta);
            }

            gui.setItem(guiSlots.get(i), item);
        }

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        RandomMarketPlugin plugin = RandomMarketPlugin.getInstance();
        ConfigManager config = plugin.getConfigManager();
        
        if (!event.getView().getTitle().equals(config.getGuiTitle())) return;
        event.setCancelled(true);

        if (event.getClickedInventory() == null || event.getClickedInventory() != event.getView().getTopInventory()) return;

        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        Material fillerItem = config.getFillerItem();
        if (clickedItem.getType() == fillerItem) return;

        Economy economy = plugin.getEconomy();
        if (economy == null) {
            player.sendMessage(config.getPrefix() + "§cEconomy system not found!");
            player.closeInventory();
            return;
        }

        int clickedSlot = event.getSlot();
        List<Integer> guiSlots = config.getGuiSlots();
        
        if (!guiSlots.contains(clickedSlot)) return;

        int slotIndex = guiSlots.indexOf(clickedSlot);
        List<MarketItem> marketItems = plugin.getMarketManager().getMarketItems();
        
        if (slotIndex < 0 || slotIndex >= marketItems.size()) return;

        MarketItem marketItem = marketItems.get(slotIndex);
        double price = marketItem.getPrice();
        String prefix = config.getPrefix();

        if (!economy.has(player, price)) {
            player.sendMessage(prefix + "§cInsufficient funds! Required: §6" + price + " §7" + economy.currencyNamePlural());
            player.closeInventory();
            return;
        }

        economy.withdrawPlayer(player, price);

        ItemStack itemToGive = marketItem.toItemStack();
        player.getInventory().addItem(itemToGive);
        player.sendMessage(prefix + "§a" + marketItem.getDisplayName() + " §7purchased! Price: §6" + price);
        player.closeInventory();
    }
}