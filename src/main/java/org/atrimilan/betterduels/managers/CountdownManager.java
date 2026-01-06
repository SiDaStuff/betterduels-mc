package org.atrimilan.betterduels.managers;

import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.Duel;
import org.bukkit.*;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class CountdownManager {
    private final BetterDuels plugin;
    private final Random random = new Random();

    public CountdownManager(BetterDuels plugin) {
        this.plugin = plugin;
    }

    public void startCountdown(Duel duel) {
        new CountdownTask(duel).runTaskTimer(plugin, 0L, 20L); // Run every second
    }

    private class CountdownTask extends BukkitRunnable {
        private final Duel duel;
        private int countdown = 3;

        public CountdownTask(Duel duel) {
            this.duel = duel;
        }

        @Override
        public void run() {
            Player player1 = Bukkit.getPlayer(duel.getPlayer1());
            Player player2 = Bukkit.getPlayer(duel.getPlayer2());

            if (player1 == null || player2 == null || !duel.isCountdownActive()) {
                cancel();
                return;
            }

            Location middle = duel.getArena().getMiddle();
            if (middle == null) {
                cancel();
                return;
            }

            // Spawn fireworks
            spawnFirework(middle);

            if (countdown > 0) {
                // Show countdown
                String countdownText = "§e§l" + countdown;
                player1.sendTitle(countdownText, "", 5, 10, 5);
                player2.sendTitle(countdownText, "", 5, 10, 5);

                // Play sound
                player1.playSound(player1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                player2.playSound(player2.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);

                countdown--;
            } else {
                // Start duel
                player1.sendTitle("§a§lFIGHT!", "", 5, 20, 10);
                player2.sendTitle("§a§lFIGHT!", "", 5, 20, 10);

                player1.playSound(player1.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);
                player2.playSound(player2.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);

                duel.setCountdownActive(false);
                cancel();
            }
        }

        private void spawnFirework(Location location) {
            Firework firework = location.getWorld().spawn(location, Firework.class);
            FireworkMeta meta = firework.getFireworkMeta();
            
            FireworkEffect.Builder builder = FireworkEffect.builder();
            builder.with(FireworkEffect.Type.BURST);
            
            // Random colors
            Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.PURPLE, Color.ORANGE, Color.AQUA, Color.WHITE};
            Color color1 = colors[random.nextInt(colors.length)];
            Color color2 = colors[random.nextInt(colors.length)];
            builder.withColor(color1, color2);
            builder.withFade(Color.WHITE);
            builder.withTrail();
            builder.withFlicker();
            
            meta.addEffect(builder.build());
            meta.setPower(1);
            firework.setFireworkMeta(meta);
            
            // Detonate immediately
            Bukkit.getScheduler().runTaskLater(plugin, firework::detonate, 1L);
        }
    }
}

