package org.atrimilan.betterduels.gui;

import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.Arena;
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

public class ArenaManagementGUI implements Listener {
    private final BetterDuels plugin;

    public ArenaManagementGUI(BetterDuels plugin) {
        this.plugin = plugin;
    }

    public void openArenaManagement(Player player) {
        var arenaNames = plugin.getArenaManager().getArenaNames();
        if (arenaNames.isEmpty()) {
            player.sendMessage("§cNo arenas available!");
            return;
        }

        int size = ((arenaNames.size() / 9) + 1) * 9;
        size = Math.min(size, 54);
        Inventory gui = Bukkit.createInventory(null, size, "§6Manage Arenas");

        for (String arenaName : arenaNames) {
            Arena arena = plugin.getArenaManager().getArena(arenaName);
            if (arena != null) {
                ItemStack item = new ItemStack(Material.GOLDEN_SWORD);
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("§e" + arena.getName());
                    List<String> lore = new ArrayList<>();
                    lore.add("§7Status: " + (arena.isInUse() ? "§cIn Use" : "§aAvailable"));
                    lore.add("§7Complete: " + (arena.isComplete() ? "§aYes" : "§cNo"));
                    if (arena.getSpawn1() != null) {
                        lore.add("§7Spawn 1: §aSet");
                    } else {
                        lore.add("§7Spawn 1: §cNot Set");
                    }
                    if (arena.getSpawn2() != null) {
                        lore.add("§7Spawn 2: §aSet");
                    } else {
                        lore.add("§7Spawn 2: §cNot Set");
                    }
                    if (arena.getMiddle() != null) {
                        lore.add("§7Middle: §aSet");
                    } else {
                        lore.add("§7Middle: §cNot Set");
                    }
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
                gui.addItem(item);
            }
        }

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        if (event.getView().getTitle().equals("§6Manage Arenas")) {
            event.setCancelled(true);
            // Could add functionality to select arena for editing
        }
    }
}

