package org.atrimilan.betterduels.managers;

import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.Arena;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ArenaManager {
    private final BetterDuels plugin;
    private final Map<String, Arena> arenas = new HashMap<>();
    private File arenasFile;
    private FileConfiguration arenasConfig;

    public ArenaManager(BetterDuels plugin) {
        this.plugin = plugin;
        loadArenas();
    }

    public void loadArenas() {
        arenasFile = new File(plugin.getDataFolder(), "arenas.yml");
        if (!arenasFile.exists()) {
            try {
                arenasFile.getParentFile().mkdirs();
                arenasFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create arenas.yml: " + e.getMessage());
                return;
            }
        }

        arenasConfig = YamlConfiguration.loadConfiguration(arenasFile);
        arenas.clear();

        if (arenasConfig.contains("arenas")) {
            Set<String> arenaNames = arenasConfig.getConfigurationSection("arenas").getKeys(false);
            for (String name : arenaNames) {
                String path = "arenas." + name;
                
                Location spawn1 = (Location) arenasConfig.get(path + ".spawn1");
                Location spawn2 = (Location) arenasConfig.get(path + ".spawn2");
                Location middle = (Location) arenasConfig.get(path + ".middle");
                
                Arena arena = new Arena(name, spawn1, spawn2, middle);
                arenas.put(name.toLowerCase(), arena);
            }
        }

        plugin.getLogger().info("Loaded " + arenas.size() + " arenas.");
    }

    public void saveArenas() {
        if (arenasConfig == null || arenasFile == null) {
            return;
        }

        arenasConfig.set("arenas", null); // Clear existing

        for (Arena arena : arenas.values()) {
            String path = "arenas." + arena.getName();
            arenasConfig.set(path + ".spawn1", arena.getSpawn1());
            arenasConfig.set(path + ".spawn2", arena.getSpawn2());
            arenasConfig.set(path + ".middle", arena.getMiddle());
        }

        try {
            arenasConfig.save(arenasFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save arenas.yml: " + e.getMessage());
        }
    }

    public boolean createArena(String name) {
        if (arenas.containsKey(name.toLowerCase())) {
            return false; // Arena already exists
        }

        Arena arena = new Arena(name);
        arenas.put(name.toLowerCase(), arena);
        saveArenas();
        return true;
    }

    public Arena getArena(String name) {
        return arenas.get(name.toLowerCase());
    }

    public List<Arena> getAvailableArenas() {
        List<Arena> available = new ArrayList<>();
        for (Arena arena : arenas.values()) {
            if (arena.isComplete() && !arena.isInUse()) {
                available.add(arena);
            }
        }
        return available;
    }

    public Arena getRandomAvailableArena() {
        List<Arena> available = getAvailableArenas();
        if (available.isEmpty()) {
            return null;
        }
        return available.get((int) (Math.random() * available.size()));
    }

    public Set<String> getArenaNames() {
        return arenas.keySet();
    }

    public boolean deleteArena(String name) {
        if (arenas.remove(name.toLowerCase()) != null) {
            saveArenas();
            return true;
        }
        return false;
    }

    public boolean arenaExists(String name) {
        return arenas.containsKey(name.toLowerCase());
    }
}

