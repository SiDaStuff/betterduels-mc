package org.atrimilan.betterduels;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.atrimilan.betterduels.commands.DuelCommand;
import org.atrimilan.betterduels.gui.ArenaManagementGUI;
import org.atrimilan.betterduels.gui.KitSelectionGUI;
import org.atrimilan.betterduels.listeners.DuelListener;
import org.atrimilan.betterduels.managers.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class BetterDuels extends JavaPlugin {
    private KitManager kitManager;
    private ArenaManager arenaManager;
    private DuelManager duelManager;
    private PlayerDataManager playerDataManager;
    private CountdownManager countdownManager;
    private WinHandler winHandler;

    @Override
    public void onEnable() {
        // Create config.yml with default values
        getConfig().options().copyDefaults(true);
        saveConfig();

        // Initialize managers
        this.kitManager = new KitManager(this);
        this.arenaManager = new ArenaManager(this);
        this.playerDataManager = new PlayerDataManager();
        this.countdownManager = new CountdownManager(this);
        this.winHandler = new WinHandler(this);
        this.duelManager = new DuelManager(this);

        // Register commands
        this.registerPluginCommands();

        // Register event listeners
        this.registerPluginEvents();

        getLogger().info("BetterDuels has been enabled!");
    }

    @Override
    public void onDisable() {
        // Save data
        if (kitManager != null) {
            kitManager.saveKits();
        }
        if (arenaManager != null) {
            arenaManager.saveArenas();
        }

        getLogger().info("BetterDuels has been disabled!");
    }

    private void registerPluginCommands() {
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            commands.registrar().register(
                    DuelCommand.createCommand(this),
                    DuelCommand.DESCRIPTION,
                    DuelCommand.ALIASES
            );
        });
    }

    private void registerPluginEvents() {
        Bukkit.getPluginManager().registerEvents(new DuelListener(this), this);
        Bukkit.getPluginManager().registerEvents(new KitSelectionGUI(this), this);
        Bukkit.getPluginManager().registerEvents(new ArenaManagementGUI(this), this);
    }

    // Getters for managers
    public KitManager getKitManager() {
        return kitManager;
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public DuelManager getDuelManager() {
        return duelManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public CountdownManager getCountdownManager() {
        return countdownManager;
    }

    public WinHandler getWinHandler() {
        return winHandler;
    }
}

