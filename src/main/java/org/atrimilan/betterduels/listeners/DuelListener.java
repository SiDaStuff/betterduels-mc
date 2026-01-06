package org.atrimilan.betterduels.listeners;

import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.Duel;
import org.atrimilan.betterduels.models.DuelState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class DuelListener implements Listener {
    private final BetterDuels plugin;

    public DuelListener(BetterDuels plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Duel duel = plugin.getDuelManager().getDuel(player.getUniqueId());

        if (duel != null) {
            Player killer = player.getKiller();
            UUID winnerId;
            UUID loserId = player.getUniqueId();

            if (killer != null && duel.containsPlayer(killer.getUniqueId())) {
                winnerId = killer.getUniqueId();
            } else {
                // If no killer or killer is not the opponent, opponent wins
                winnerId = duel.getOpponent(player.getUniqueId());
            }

            if (winnerId != null) {
                plugin.getDuelManager().endDuel(duel, winnerId, loserId);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        DuelState state = plugin.getDuelManager().getPlayerState(player.getUniqueId());

        if (state == DuelState.IN_DUEL) {
            Duel duel = plugin.getDuelManager().getDuel(player.getUniqueId());
            if (duel != null) {
                UUID opponentId = duel.getOpponent(player.getUniqueId());
                if (opponentId != null) {
                    plugin.getDuelManager().endDuel(duel, opponentId, player.getUniqueId());
                }
            }
        } else if (state == DuelState.IN_QUEUE) {
            plugin.getDuelManager().leaveQueue(player.getUniqueId());
        } else if (state == DuelState.SPECTATING) {
            plugin.getPlayerDataManager().clearPlayerData(player.getUniqueId());
            plugin.getDuelManager().setPlayerState(player.getUniqueId(), DuelState.NONE);
        } else if (state == DuelState.PENDING_CHALLENGE) {
            plugin.getDuelManager().setPlayerState(player.getUniqueId(), DuelState.NONE);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Duel duel = plugin.getDuelManager().getDuel(player.getUniqueId());
        if (duel != null && duel.isCountdownActive()) {
            // Prevent damage during countdown
            event.setCancelled(true);
            return;
        }

        // Only allow PvP damage between duel participants
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            if (event instanceof org.bukkit.event.entity.EntityDamageByEntityEvent damageByEntity) {
                if (damageByEntity.getDamager() instanceof Player attacker) {
                    Duel attackerDuel = plugin.getDuelManager().getDuel(attacker.getUniqueId());
                    Duel defenderDuel = plugin.getDuelManager().getDuel(player.getUniqueId());

                    // If either player is in a duel, they can only damage their opponent
                    if (attackerDuel != null || defenderDuel != null) {
                        if (attackerDuel == null || defenderDuel == null || !attackerDuel.equals(defenderDuel)) {
                            event.setCancelled(true);
                            return;
                        }

                        // Check if they're opponents
                        if (attackerDuel.getOpponent(attacker.getUniqueId()) == null ||
                                !attackerDuel.getOpponent(attacker.getUniqueId()).equals(player.getUniqueId())) {
                            event.setCancelled(true);
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        DuelState state = plugin.getDuelManager().getPlayerState(player.getUniqueId());
        if (state == DuelState.IN_DUEL) {
            Duel duel = plugin.getDuelManager().getDuel(player.getUniqueId());
            if (duel != null && duel.isCountdownActive()) {
                // Prevent inventory changes during countdown
                event.setCancelled(true);
            }
        }
    }
}

