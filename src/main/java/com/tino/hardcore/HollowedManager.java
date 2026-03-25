package com.tino.hardcore;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public class HollowedManager {

        public static void handleKill(ServerPlayer victim, ServerPlayer killer) {
                ServerPlayerDevice killerDevice = (ServerPlayerDevice) killer;
                ServerPlayerDevice victimDevice = (ServerPlayerDevice) victim;

                boolean killerWasHollowed = killerDevice.isHollowed();
                boolean victimWasHollowed = victimDevice.isHollowed();
                net.minecraft.server.MinecraftServer server = ((net.minecraft.server.level.ServerLevel) killer.level())
                                .getServer();

                if (victimWasHollowed) {
                        // A Hollowed was killed by another player
                        setHollowedStatus(victim, false);

                        killer.sendSystemMessage(Component
                                        .literal(
                                                        "You have purged a Hollowed soul.")
                                        .withStyle(ChatFormatting.GREEN), true);

                        server.getPlayerList().broadcastSystemMessage(
                                        Component
                                                        .literal("The Hollowed soul of " + victim.getName().getString()
                                                                        + " was purged by "
                                                                        + killer.getName().getString() + "!")
                                                        .withStyle(ChatFormatting.GOLD),
                                        false);

                        // Drop Hollowed's Head
                        net.minecraft.world.item.ItemStack head = new net.minecraft.world.item.ItemStack(
                                        net.minecraft.world.item.Items.PLAYER_HEAD);
                        head.set(net.minecraft.core.component.DataComponents.PROFILE,
                                        net.minecraft.world.item.component.ResolvableProfile
                                                        .createResolved(victim.getGameProfile()));
                        net.minecraft.world.entity.item.ItemEntity headEntity = new net.minecraft.world.entity.item.ItemEntity(
                                        victim.level(), victim.getX(), victim.getY(), victim.getZ(), head);
                        victim.level().addFreshEntity(headEntity);
                } else {
                        // An Innocent was killed
                        if (!killerWasHollowed) {
                                setHollowedStatus(killer, true);

                                server.getPlayerList().broadcastSystemMessage(
                                                Component
                                                                .literal(killer.getName().getString()
                                                                                + " has become Hollowed after claiming an innocent life!")
                                                                .withStyle(ChatFormatting.DARK_RED),
                                                false);
                        }

                        // Increase penalty
                        int penaltyIncrease = ModConfig.get().assassinKillPenalty * 20;
                        killerDevice.setPersonalPenalty(killerDevice.getPersonalPenalty() + penaltyIncrease);

                        killer.sendSystemMessage(Component
                                        .literal("You have murdered an innocent! Your time penalty has grown by "
                                                        + (penaltyIncrease / 20 / 60) + " minutes.")
                                        .withStyle(ChatFormatting.DARK_RED), true);
                }
        }

        public static void setHollowedStatus(ServerPlayer player, boolean isHollowed) {
                ServerPlayerDevice device = (ServerPlayerDevice) player;
                device.setHollowed(isHollowed);

                Scoreboard scoreboard = player.level().getScoreboard();
                PlayerTeam team = scoreboard.getPlayerTeam("Hollowed");
                if (team == null) {
                        team = scoreboard.addPlayerTeam("Hollowed");
                        team.setColor(ChatFormatting.RED);
                        team.setDisplayName(Component.literal("Hollowed"));
                }

                if (isHollowed) {
                        scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
                } else {
                        scoreboard.removePlayerFromTeam(player.getScoreboardName(), team);
                }
        }
}
