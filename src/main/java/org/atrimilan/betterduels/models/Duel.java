package org.atrimilan.betterduels.models;

import org.bukkit.Location;

import java.util.UUID;

public class Duel {
    private UUID player1;
    private UUID player2;
    private Arena arena;
    private Kit kit;
    private long startTime;
    private boolean countdownActive;
    private Location player1OriginalLocation;
    private Location player2OriginalLocation;

    public Duel(UUID player1, UUID player2, Arena arena, Kit kit) {
        this.player1 = player1;
        this.player2 = player2;
        this.arena = arena;
        this.kit = kit;
        this.startTime = System.currentTimeMillis();
        this.countdownActive = true;
    }

    public UUID getPlayer1() {
        return player1;
    }

    public UUID getPlayer2() {
        return player2;
    }

    public Arena getArena() {
        return arena;
    }

    public Kit getKit() {
        return kit;
    }

    public long getStartTime() {
        return startTime;
    }

    public boolean isCountdownActive() {
        return countdownActive;
    }

    public void setCountdownActive(boolean countdownActive) {
        this.countdownActive = countdownActive;
    }

    public Location getPlayer1OriginalLocation() {
        return player1OriginalLocation != null ? player1OriginalLocation.clone() : null;
    }

    public void setPlayer1OriginalLocation(Location location) {
        this.player1OriginalLocation = location != null ? location.clone() : null;
    }

    public Location getPlayer2OriginalLocation() {
        return player2OriginalLocation != null ? player2OriginalLocation.clone() : null;
    }

    public void setPlayer2OriginalLocation(Location location) {
        this.player2OriginalLocation = location != null ? location.clone() : null;
    }

    public boolean containsPlayer(UUID playerId) {
        return player1.equals(playerId) || player2.equals(playerId);
    }

    public UUID getOpponent(UUID playerId) {
        if (player1.equals(playerId)) {
            return player2;
        } else if (player2.equals(playerId)) {
            return player1;
        }
        return null;
    }
}

