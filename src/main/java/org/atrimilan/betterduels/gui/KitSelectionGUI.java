package org.atrimilan.betterduels.gui;

import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.Kit;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class KitSelectionGUI implements Listener {
    private final BetterDuels plugin;

    public KitSelectionGUI(BetterDuels plugin) {
        this.plugin = plugin;
    }

    public void openKitSelection(Player player) {
        var kitNames = plugin.getKitManager().getKitNames();
        if (kitNames.isEmpty()) {
            player.sendMessage("§cNo kits available!");
            return;
        }

        int size = ((kitNames.size() / 9) + 1) * 9;
        size = Math.min(size, 54); // Max 6 rows
        Inventory gui = Bukkit.createInventory(null, size, "§6Select a Kit");

        for (String kitName : kitNames) {
            Kit kit = plugin.getKitManager().getKit(kitName);
            if (kit != null) {
                ItemStack icon = kit.getIcon().clone();
                ItemMeta meta = icon.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("§e" + kit.getName());
                    List<String> lore = new ArrayList<>();
                    lore.add("§7Click to select this kit");
                    meta.setLore(lore);
                    icon.setItemMeta(meta);
                }
                gui.addItem(icon);
            }
        }

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getView().getTitle().equals("§6Select a Kit")) {
            event.setCancelled(true);

            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.AIR) {
                return;
            }

            ItemMeta meta = clicked.getItemMeta();
            if (meta == null || !meta.hasDisplayName()) {
                return;
            }

            String kitName = meta.getDisplayName().replace("§e", "");
            player.closeInventory();

            // Join queue with selected kit
            plugin.getDuelManager().joinQueue(player.getUniqueId(), kitName);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        // Could add cleanup logic here if needed
    }
}

