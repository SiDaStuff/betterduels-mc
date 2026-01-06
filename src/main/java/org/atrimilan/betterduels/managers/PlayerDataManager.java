package org.atrimilan.betterduels.managers;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {
    private final Map<UUID, ItemStack[]> savedInventories = new HashMap<>();
    private final Map<UUID, ItemStack[]> savedArmor = new HashMap<>();
    private final Map<UUID, Double> savedHealth = new HashMap<>();
    private final Map<UUID, Integer> savedFoodLevel = new HashMap<>();
    private final Map<UUID, Float> savedSaturation = new HashMap<>();
    private final Map<UUID, Float> savedExhaustion = new HashMap<>();
    private final Map<UUID, GameMode> savedGameMode = new HashMap<>();
    private final Map<UUID, Integer> savedLevel = new HashMap<>();
    private final Map<UUID, Float> savedExp = new HashMap<>();
    private final Map<UUID, org.bukkit.Location> savedLocations = new HashMap<>();

    public void savePlayerData(Player player) {
        UUID uuid = player.getUniqueId();
        
        // Save inventory
        ItemStack[] contents = player.getInventory().getContents();
        savedInventories.put(uuid, contents.clone());
        
        // Save armor
        ItemStack[] armor = player.getInventory().getArmorContents();
        savedArmor.put(uuid, armor.clone());
        
        // Save health and food
        savedHealth.put(uuid, player.getHealth());
        savedFoodLevel.put(uuid, player.getFoodLevel());
        savedSaturation.put(uuid, player.getSaturation());
        savedExhaustion.put(uuid, player.getExhaustion());
        
        // Save game mode
        savedGameMode.put(uuid, player.getGameMode());
        
        // Save experience
        savedLevel.put(uuid, player.getLevel());
        savedExp.put(uuid, player.getExp());
        
        // Save location
        savedLocations.put(uuid, player.getLocation().clone());
    }

    public void restorePlayerData(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (!savedInventories.containsKey(uuid)) {
            return; // No data to restore
        }
        
        // Restore inventory
        ItemStack[] contents = savedInventories.get(uuid);
        player.getInventory().setContents(contents);
        
        // Restore armor
        ItemStack[] armor = savedArmor.get(uuid);
        player.getInventory().setArmorContents(armor);
        
        // Restore health and food
        if (savedHealth.containsKey(uuid)) {
            player.setHealth(Math.min(savedHealth.get(uuid), player.getMaxHealth()));
        }
        if (savedFoodLevel.containsKey(uuid)) {
            player.setFoodLevel(savedFoodLevel.get(uuid));
        }
        if (savedSaturation.containsKey(uuid)) {
            player.setSaturation(savedSaturation.get(uuid));
        }
        if (savedExhaustion.containsKey(uuid)) {
            player.setExhaustion(savedExhaustion.get(uuid));
        }
        
        // Restore game mode
        if (savedGameMode.containsKey(uuid)) {
            player.setGameMode(savedGameMode.get(uuid));
        }
        
        // Restore experience
        if (savedLevel.containsKey(uuid)) {
            player.setLevel(savedLevel.get(uuid));
        }
        if (savedExp.containsKey(uuid)) {
            player.setExp(savedExp.get(uuid));
        }
        
        // Restore location
        if (savedLocations.containsKey(uuid)) {
            player.teleport(savedLocations.get(uuid));
        }
        
        // Clear saved data
        clearPlayerData(uuid);
    }

    public void clearPlayerData(UUID uuid) {
        savedInventories.remove(uuid);
        savedArmor.remove(uuid);
        savedHealth.remove(uuid);
        savedFoodLevel.remove(uuid);
        savedSaturation.remove(uuid);
        savedExhaustion.remove(uuid);
        savedGameMode.remove(uuid);
        savedLevel.remove(uuid);
        savedExp.remove(uuid);
        savedLocations.remove(uuid);
    }

    public boolean hasSavedData(UUID uuid) {
        return savedInventories.containsKey(uuid);
    }
}

