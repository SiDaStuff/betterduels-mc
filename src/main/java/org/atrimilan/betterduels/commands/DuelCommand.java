package org.atrimilan.betterduels.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import org.atrimilan.betterduels.BetterDuels;
import org.atrimilan.betterduels.models.DuelState;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public class DuelCommand {
    public static final String DESCRIPTION = "Better Duels - Challenge players, queue for duels, spectate, and manage kits/arenas";
    public static final Set<String> ALIASES = Set.of("bd", "duels");

    private DuelCommand() {
    }

    public static LiteralCommandNode<CommandSourceStack> createCommand(BetterDuels plugin) {
        return Commands.literal("duel")
                // /duel <player> - Challenge a player
                .then(Commands.argument("player", ArgumentTypes.player())
                        .requires(sender -> sender.getSender() instanceof Player)
                        .executes(ctx -> challengePlayer(ctx, plugin)))

                // /duel accept - Accept a challenge
                .then(Commands.literal("accept")
                        .requires(sender -> sender.getSender() instanceof Player)
                        .executes(ctx -> acceptChallenge(ctx, plugin)))

                // /duel queue <kit> - Join queue for a kit
                .then(Commands.literal("queue")
                        .requires(sender -> sender.getSender() instanceof Player)
                        .then(Commands.argument("kit", StringArgumentType.string())
                                .suggests((ctx, builder) -> {
                                    plugin.getKitManager().getKitNames().forEach(builder::suggest);
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> joinQueue(ctx, plugin))))

                // /duel spectate - Enter spectate mode
                .then(Commands.literal("spectate")
                        .requires(sender -> sender.getSender() instanceof Player)
                        .executes(ctx -> spectate(ctx, plugin)))

                // /duel leave - Leave duel/queue/spectation
                .then(Commands.literal("leave")
                        .requires(sender -> sender.getSender() instanceof Player)
                        .executes(ctx -> leave(ctx, plugin)))

                // /duel kit create <name> - Create kit (operator)
                .then(Commands.literal("kit")
                        .requires(sender -> sender.getSender().hasPermission("betterduels.admin"))
                        .then(Commands.literal("create")
                                .then(Commands.argument("name", StringArgumentType.string())
                                        .executes(ctx -> createKit(ctx, plugin)))))

                // /duel arena create <name> - Create arena (operator)
                .then(Commands.literal("arena")
                        .requires(sender -> sender.getSender().hasPermission("betterduels.admin"))
                        .then(Commands.literal("create")
                                .then(Commands.argument("name", StringArgumentType.string())
                                        .executes(ctx -> createArena(ctx, plugin))))
                        .then(Commands.literal("setspawn1")
                                .executes(ctx -> setSpawn1(ctx, plugin)))
                        .then(Commands.literal("setspawn2")
                                .executes(ctx -> setSpawn2(ctx, plugin)))
                        .then(Commands.literal("setmiddle")
                                .executes(ctx -> setMiddle(ctx, plugin))))

                .build();
    }

    private static int challengePlayer(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player challenger)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
        Player target;
        try {
            target = targetResolver.resolve(ctx.getSource()).getFirst();
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            challenger.sendMessage("§cPlayer not found!");
            return Command.SINGLE_SUCCESS;
        }

        if (target == null) {
            challenger.sendMessage("§cPlayer not found!");
            return Command.SINGLE_SUCCESS;
        }

        if (challenger.equals(target)) {
            challenger.sendMessage("§cYou cannot challenge yourself!");
            return Command.SINGLE_SUCCESS;
        }

        if (plugin.getDuelManager().challengePlayer(challenger.getUniqueId(), target.getUniqueId())) {
            return Command.SINGLE_SUCCESS;
        }

        return 0;
    }

    private static int acceptChallenge(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        if (plugin.getDuelManager().acceptChallenge(player.getUniqueId())) {
            player.sendMessage("§aChallenge accepted!");
            return Command.SINGLE_SUCCESS;
        } else {
            player.sendMessage("§cYou have no pending challenges!");
            return 0;
        }
    }

    private static int joinQueue(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        String kitName = StringArgumentType.getString(ctx, "kit");
        if (plugin.getDuelManager().joinQueue(player.getUniqueId(), kitName)) {
            return Command.SINGLE_SUCCESS;
        }

        return 0;
    }

    private static int spectate(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        DuelState state = plugin.getDuelManager().getPlayerState(player.getUniqueId());
        if (state != DuelState.NONE && state != DuelState.SPECTATING) {
            player.sendMessage("§cYou cannot spectate while in a duel or queue!");
            return 0;
        }

        // Find an active duel to spectate
        var activeDuels = plugin.getDuelManager().getActiveDuels();
        if (activeDuels.isEmpty()) {
            player.sendMessage("§cNo active duels to spectate!");
            return 0;
        }

        var duel = activeDuels.iterator().next();
        if (duel.getArena() == null || duel.getArena().getMiddle() == null) {
            player.sendMessage("§cArena is not properly configured!");
            return 0;
        }

        plugin.getPlayerDataManager().savePlayerData(player);
        player.setGameMode(org.bukkit.GameMode.SPECTATOR);
        player.teleport(duel.getArena().getMiddle());
        plugin.getDuelManager().setPlayerState(player.getUniqueId(), DuelState.SPECTATING);
        player.sendMessage("§aYou are now spectating a duel. Use §e/duel leave §ato exit.");
        return Command.SINGLE_SUCCESS;
    }

    private static int leave(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        DuelState state = plugin.getDuelManager().getPlayerState(player.getUniqueId());
        if (state == DuelState.NONE) {
            player.sendMessage("§cYou are not in a duel, queue, or spectating!");
            return 0;
        }

        if (state == DuelState.IN_QUEUE) {
            plugin.getDuelManager().leaveQueue(player.getUniqueId());
            return Command.SINGLE_SUCCESS;
        } else if (state == DuelState.SPECTATING) {
            plugin.getPlayerDataManager().restorePlayerData(player);
            plugin.getDuelManager().setPlayerState(player.getUniqueId(), DuelState.NONE);
            player.sendMessage("§aYou have left spectation.");
            return Command.SINGLE_SUCCESS;
        } else if (state == DuelState.IN_DUEL) {
            var duel = plugin.getDuelManager().getDuel(player.getUniqueId());
            if (duel != null) {
                var opponentId = duel.getOpponent(player.getUniqueId());
                plugin.getDuelManager().endDuel(duel, opponentId, player.getUniqueId());
                player.sendMessage("§cYou have left the duel!");
            }
            return Command.SINGLE_SUCCESS;
        } else if (state == DuelState.PENDING_CHALLENGE) {
            plugin.getDuelManager().setPlayerState(player.getUniqueId(), DuelState.NONE);
            player.sendMessage("§aChallenge cancelled.");
            return Command.SINGLE_SUCCESS;
        }

        return 0;
    }

    private static int createKit(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        String kitName = StringArgumentType.getString(ctx, "name");
        if (plugin.getKitManager().kitExists(kitName)) {
            player.sendMessage("§cA kit with that name already exists!");
            return 0;
        }

        ItemStack icon = player.getInventory().getItemInMainHand();
        if (icon == null || icon.getType().isAir()) {
            player.sendMessage("§cYou must be holding an item to use as the kit icon!");
            return 0;
        }

        // Save current inventory as kit
        java.util.Map<Integer, org.bukkit.inventory.ItemStack> items = new java.util.HashMap<>();
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            org.bukkit.inventory.ItemStack item = player.getInventory().getItem(i);
            if (item != null && !item.getType().isAir()) {
                items.put(i, item);
            }
        }

        if (plugin.getKitManager().createKit(kitName, icon, items)) {
            player.sendMessage("§aKit '" + kitName + "' created successfully!");
            return Command.SINGLE_SUCCESS;
        } else {
            player.sendMessage("§cFailed to create kit!");
            return 0;
        }
    }

    private static int createArena(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        CommandSender sender = ctx.getSource().getSender();
        String arenaName = StringArgumentType.getString(ctx, "name");

        if (plugin.getArenaManager().createArena(arenaName)) {
            sender.sendPlainMessage("§aArena '" + arenaName + "' created! Now set the spawns:");
            sender.sendPlainMessage("§e/duel arena setspawn1 - Set player 1 spawn");
            sender.sendPlainMessage("§e/duel arena setspawn2 - Set player 2 spawn");
            sender.sendPlainMessage("§e/duel arena setmiddle - Set middle/spectator spawn");
            return Command.SINGLE_SUCCESS;
        } else {
            sender.sendPlainMessage("§cAn arena with that name already exists!");
            return 0;
        }
    }

    private static int setSpawn1(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        // Find the most recently created incomplete arena
        var arenas = plugin.getArenaManager().getArenaNames();
        if (arenas.isEmpty()) {
            player.sendMessage("§cNo arenas exist! Create one first with /duel arena create <name>");
            return 0;
        }

        // For simplicity, set spawn1 for the first arena found
        // In a more advanced version, you could use a selection GUI
        String arenaName = arenas.iterator().next();
        var arena = plugin.getArenaManager().getArena(arenaName);
        if (arena != null) {
            arena.setSpawn1(player.getLocation());
            plugin.getArenaManager().saveArenas();
            player.sendMessage("§aSpawn 1 set for arena '" + arenaName + "'!");
            return Command.SINGLE_SUCCESS;
        }

        return 0;
    }

    private static int setSpawn2(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        var arenas = plugin.getArenaManager().getArenaNames();
        if (arenas.isEmpty()) {
            player.sendMessage("§cNo arenas exist! Create one first with /duel arena create <name>");
            return 0;
        }

        String arenaName = arenas.iterator().next();
        var arena = plugin.getArenaManager().getArena(arenaName);
        if (arena != null) {
            arena.setSpawn2(player.getLocation());
            plugin.getArenaManager().saveArenas();
            player.sendMessage("§aSpawn 2 set for arena '" + arenaName + "'!");
            return Command.SINGLE_SUCCESS;
        }

        return 0;
    }

    private static int setMiddle(CommandContext<CommandSourceStack> ctx, BetterDuels plugin) {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) {
            ctx.getSource().getSender().sendPlainMessage("§cOnly players can use this command!");
            return Command.SINGLE_SUCCESS;
        }

        var arenas = plugin.getArenaManager().getArenaNames();
        if (arenas.isEmpty()) {
            player.sendMessage("§cNo arenas exist! Create one first with /duel arena create <name>");
            return 0;
        }

        String arenaName = arenas.iterator().next();
        var arena = plugin.getArenaManager().getArena(arenaName);
        if (arena != null) {
            arena.setMiddle(player.getLocation());
            plugin.getArenaManager().saveArenas();
            player.sendMessage("§aMiddle spawn set for arena '" + arenaName + "'!");
            return Command.SINGLE_SUCCESS;
        }

        return 0;
    }
}

