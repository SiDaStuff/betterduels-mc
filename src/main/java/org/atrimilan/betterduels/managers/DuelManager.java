package org.atrimilan.betterduels.managers;

import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.Arena;
import org.atrimilan.betterduels.models.Duel;
import org.atrimilan.betterduels.models.DuelState;
import org.atrimilan.betterduels.models.Kit;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class DuelManager {
    private final BetterDuels plugin;
    private final Map<UUID, DuelState> playerStates = new HashMap<>();
    private final Map<UUID, Duel> activeDuels = new HashMap<>();
    private final Map<UUID, UUID> pendingChallenges = new HashMap<>(); // challenger -> target
    private final Map<String, Queue<UUID>> queues = new HashMap<>(); // kit name -> queue of players
    private final Map<UUID, String> playerQueues = new HashMap<>(); // player -> kit name

    public DuelManager(BetterDuels plugin) {
        this.plugin = plugin;
    }

    public DuelState getPlayerState(UUID playerId) {
        return playerStates.getOrDefault(playerId, DuelState.NONE);
    }

    public void setPlayerState(UUID playerId, DuelState state) {
        if (state == DuelState.NONE) {
            playerStates.remove(playerId);
        } else {
            playerStates.put(playerId, state);
        }
    }

    public boolean challengePlayer(UUID challenger, UUID target) {
        Player challengerPlayer = Bukkit.getPlayer(challenger);
        Player targetPlayer = Bukkit.getPlayer(target);

        if (challengerPlayer == null || targetPlayer == null) {
            return false;
        }

        if (getPlayerState(challenger) != DuelState.NONE) {
            challengerPlayer.sendMessage("§cYou are already in a duel, queue, or spectating!");
            return false;
        }

        if (getPlayerState(target) != DuelState.NONE) {
            challengerPlayer.sendMessage("§cThat player is already in a duel, queue, or spectating!");
            return false;
        }

        pendingChallenges.put(challenger, target);
        setPlayerState(challenger, DuelState.PENDING_CHALLENGE);
        setPlayerState(target, DuelState.PENDING_CHALLENGE);

        challengerPlayer.sendMessage("§aChallenge sent to " + targetPlayer.getName() + "!");
        targetPlayer.sendMessage("§a" + challengerPlayer.getName() + " has challenged you to a duel! Use §e/duel accept §ato accept.");

        // Auto-expire challenge after 30 seconds
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (pendingChallenges.containsKey(challenger) && pendingChallenges.get(challenger).equals(target)) {
                pendingChallenges.remove(challenger);
                if (getPlayerState(challenger) == DuelState.PENDING_CHALLENGE) {
                    setPlayerState(challenger, DuelState.NONE);
                }
                if (getPlayerState(target) == DuelState.PENDING_CHALLENGE) {
                    setPlayerState(target, DuelState.NONE);
                }
            }
        }, 600L); // 30 seconds

        return true;
    }

    public boolean acceptChallenge(UUID accepter) {
        UUID challenger = null;
        for (Map.Entry<UUID, UUID> entry : pendingChallenges.entrySet()) {
            if (entry.getValue().equals(accepter)) {
                challenger = entry.getKey();
                break;
            }
        }

        if (challenger == null) {
            return false;
        }

        pendingChallenges.remove(challenger);

        // Need to select kit - for now, use first available kit or default
        Kit kit = plugin.getKitManager().getKitNames().isEmpty() ? null :
                plugin.getKitManager().getKit(plugin.getKitManager().getKitNames().iterator().next());

        if (kit == null) {
            Bukkit.getPlayer(challenger).sendMessage("§cNo kits available!");
            Bukkit.getPlayer(accepter).sendMessage("§cNo kits available!");
            setPlayerState(challenger, DuelState.NONE);
            setPlayerState(accepter, DuelState.NONE);
            return false;
        }

        startDuel(challenger, accepter, kit);
        return true;
    }

    public boolean joinQueue(UUID playerId, String kitName) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            return false;
        }

        if (getPlayerState(playerId) != DuelState.NONE) {
            player.sendMessage("§cYou are already in a duel, queue, or spectating!");
            return false;
        }

        Kit kit = plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage("§cKit '" + kitName + "' does not exist!");
            return false;
        }

        Queue<UUID> queue = queues.computeIfAbsent(kitName.toLowerCase(), k -> new LinkedList<>());

        // Check if someone is already waiting
        if (!queue.isEmpty()) {
            UUID opponent = queue.poll();
            Player opponentPlayer = Bukkit.getPlayer(opponent);
            if (opponentPlayer != null && getPlayerState(opponent) == DuelState.IN_QUEUE) {
                playerQueues.remove(opponent);
                setPlayerState(opponent, DuelState.NONE);
                startDuel(opponent, playerId, kit);
                return true;
            }
        }

        queue.offer(playerId);
        playerQueues.put(playerId, kitName.toLowerCase());
        setPlayerState(playerId, DuelState.IN_QUEUE);
        player.sendMessage("§aYou have joined the queue for kit: §e" + kitName);
        return true;
    }

    public boolean leaveQueue(UUID playerId) {
        String kitName = playerQueues.remove(playerId);
        if (kitName != null) {
            Queue<UUID> queue = queues.get(kitName);
            if (queue != null) {
                queue.remove(playerId);
            }
            setPlayerState(playerId, DuelState.NONE);
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                player.sendMessage("§aYou have left the queue.");
            }
            return true;
        }
        return false;
    }

    public void startDuel(UUID player1, UUID player2, Kit kit) {
        Player p1 = Bukkit.getPlayer(player1);
        Player p2 = Bukkit.getPlayer(player2);

        if (p1 == null || p2 == null) {
            return;
        }

        Arena arena = plugin.getArenaManager().getRandomAvailableArena();
        if (arena == null) {
            p1.sendMessage("§cNo available arenas!");
            p2.sendMessage("§cNo available arenas!");
            setPlayerState(player1, DuelState.NONE);
            setPlayerState(player2, DuelState.NONE);
            return;
        }

        arena.setInUse(true);
        Duel duel = new Duel(player1, player2, arena, kit);
        activeDuels.put(player1, duel);
        activeDuels.put(player2, duel);

        setPlayerState(player1, DuelState.IN_DUEL);
        setPlayerState(player2, DuelState.IN_DUEL);

        // Save player data
        plugin.getPlayerDataManager().savePlayerData(p1);
        plugin.getPlayerDataManager().savePlayerData(p2);

        // Save original locations
        duel.setPlayer1OriginalLocation(p1.getLocation());
        duel.setPlayer2OriginalLocation(p2.getLocation());

        // Teleport players
        p1.teleport(arena.getSpawn1());
        p2.teleport(arena.getSpawn2());

        // Give kit items
        giveKitToPlayer(p1, kit);
        giveKitToPlayer(p2, kit);

        // Reset health and food
        p1.setHealth(p1.getMaxHealth());
        p1.setFoodLevel(20);
        p1.setSaturation(20);
        p2.setHealth(p2.getMaxHealth());
        p2.setFoodLevel(20);
        p2.setSaturation(20);

        // Start countdown
        plugin.getCountdownManager().startCountdown(duel);
    }

    private void giveKitToPlayer(Player player, Kit kit) {
        player.getInventory().clear();
        Map<Integer, ItemStack> items = kit.getItems();
        for (Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
            player.getInventory().setItem(entry.getKey(), entry.getValue());
        }
        player.updateInventory();
    }

    public void endDuel(Duel duel, UUID winner, UUID loser) {
        Player winnerPlayer = Bukkit.getPlayer(winner);
        Player loserPlayer = Bukkit.getPlayer(loser);

        if (winnerPlayer != null) {
            setPlayerState(winner, DuelState.NONE);
            activeDuels.remove(winner);
        }
        if (loserPlayer != null) {
            setPlayerState(loser, DuelState.NONE);
            activeDuels.remove(loser);
        }

        if (duel.getArena() != null) {
            duel.getArena().setInUse(false);
        }

        // Restore player data and show win messages
        plugin.getWinHandler().handleWin(duel, winner, loser);
    }

    public Duel getDuel(UUID playerId) {
        return activeDuels.get(playerId);
    }

    public void removeDuel(UUID playerId) {
        Duel duel = activeDuels.remove(playerId);
        if (duel != null) {
            UUID opponent = duel.getOpponent(playerId);
            if (opponent != null) {
                activeDuels.remove(opponent);
            }
            if (duel.getArena() != null) {
                duel.getArena().setInUse(false);
            }
        }
    }

    public Collection<Duel> getActiveDuels() {
        return new HashSet<>(activeDuels.values());
    }
}

