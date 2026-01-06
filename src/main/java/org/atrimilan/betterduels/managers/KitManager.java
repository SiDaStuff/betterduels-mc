package org.atrimilan.betterduels.managers;

import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.Kit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class KitManager {
    private final BetterDuels plugin;
    private final Map<String, Kit> kits = new HashMap<>();
    private File kitsFile;
    private FileConfiguration kitsConfig;

    public KitManager(BetterDuels plugin) {
        this.plugin = plugin;
        loadKits();
    }

    public void loadKits() {
        kitsFile = new File(plugin.getDataFolder(), "kits.yml");
        if (!kitsFile.exists()) {
            try {
                kitsFile.getParentFile().mkdirs();
                kitsFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create kits.yml: " + e.getMessage());
                return;
            }
        }

        kitsConfig = YamlConfiguration.loadConfiguration(kitsFile);
        kits.clear();

        if (kitsConfig.contains("kits")) {
            Set<String> kitNames = kitsConfig.getConfigurationSection("kits").getKeys(false);
            for (String name : kitNames) {
                String path = "kits." + name;
                
                // Load icon
                ItemStack icon = kitsConfig.getItemStack(path + ".icon");
                if (icon == null) {
                    icon = new ItemStack(Material.DIAMOND_SWORD);
                }
                
                Kit kit = new Kit(name, icon);
                
                // Load items
                if (kitsConfig.contains(path + ".items")) {
                    Set<String> slots = kitsConfig.getConfigurationSection(path + ".items").getKeys(false);
                    for (String slotStr : slots) {
                        try {
                            int slot = Integer.parseInt(slotStr);
                            ItemStack item = kitsConfig.getItemStack(path + ".items." + slot);
                            if (item != null) {
                                kit.setItem(slot, item);
                            }
                        } catch (NumberFormatException e) {
                            plugin.getLogger().warning("Invalid slot number in kit " + name + ": " + slotStr);
                        }
                    }
                }
                
                kits.put(name.toLowerCase(), kit);
            }
        }

        plugin.getLogger().info("Loaded " + kits.size() + " kits.");
    }

    public void saveKits() {
        if (kitsConfig == null || kitsFile == null) {
            return;
        }

        kitsConfig.set("kits", null); // Clear existing

        for (Kit kit : kits.values()) {
            String path = "kits." + kit.getName();
            kitsConfig.set(path + ".icon", kit.getIcon());
            
            Map<Integer, ItemStack> items = kit.getItems();
            for (Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
                kitsConfig.set(path + ".items." + entry.getKey(), entry.getValue());
            }
        }

        try {
            kitsConfig.save(kitsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save kits.yml: " + e.getMessage());
        }
    }

    public boolean createKit(String name, ItemStack icon, Map<Integer, ItemStack> items) {
        if (kits.containsKey(name.toLowerCase())) {
            return false; // Kit already exists
        }

        Kit kit = new Kit(name, icon, items);
        kits.put(name.toLowerCase(), kit);
        saveKits();
        return true;
    }

    public Kit getKit(String name) {
        return kits.get(name.toLowerCase());
    }

    public Set<String> getKitNames() {
        return kits.keySet();
    }

    public boolean deleteKit(String name) {
        if (kits.remove(name.toLowerCase()) != null) {
            saveKits();
            return true;
        }
        return false;
    }

    public boolean kitExists(String name) {
        return kits.containsKey(name.toLowerCase());
    }
}

