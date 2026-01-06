package org.atrimilan.betterduels.managers;

import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.Duel;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;

public class WinHandler {
    private final BetterDuels plugin;

    public WinHandler(BetterDuels plugin) {
        this.plugin = plugin;
    }

    public void handleWin(Duel duel, UUID winnerId, UUID loserId) {
        Player winner = Bukkit.getPlayer(winnerId);
        Player loser = Bukkit.getPlayer(loserId);

        // Show win/loss messages
        if (winner != null) {
            winner.sendTitle("§a§lVICTORY!", "§7You won the duel!", 10, 60, 20);
            winner.playSound(winner.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }

        if (loser != null) {
            loser.sendTitle("§c§lDEFEAT", "§7You lost the duel!", 10, 60, 20);
            loser.playSound(loser.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
        }

        // Restore player data and teleport back
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (winner != null) {
                plugin.getPlayerDataManager().restorePlayerData(winner);
                winner.sendMessage("§aYou have been restored to your previous state.");
            }
            if (loser != null) {
                plugin.getPlayerDataManager().restorePlayerData(loser);
                loser.sendMessage("§aYou have been restored to your previous state.");
            }
        }, 60L); // Wait 3 seconds before restoring
    }
}

