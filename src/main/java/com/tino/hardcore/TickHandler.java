package com.tino.hardcore;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

public class TickHandler {
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(TickHandler::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        // Handle Global Penalty Decay
        HardcoreGlobalState globalState = HardcoreGlobalState.getServerState(server);
        long now = System.currentTimeMillis();
        long lastDecay = globalState.getLastDecayTimestamp();
        long decayRateMillis = ModConfig.get().globalPenaltyDecayRate * 1000L;

        if (now - lastDecay >= decayRateMillis) {
            int intervals = (int) ((now - lastDecay) / decayRateMillis);
            if (globalState.getGlobalPenalty() > 0) {
                int decayAmountTicks = intervals * ModConfig.get().globalPenaltyDecay * 20;
                globalState.setGlobalPenalty(Math.max(0, globalState.getGlobalPenalty() - decayAmountTicks));
                HardcoreTimeBasedLives.LOGGER.info("Global penalty decayed by {} ticks ({} intervals).", decayAmountTicks,
                        intervals);
            }
            globalState.setLastDecayTimestamp(lastDecay + (intervals * decayRateMillis));
        }

        java.util.List<ServerPlayer> toRespawn = new java.util.ArrayList<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayerDevice device = (ServerPlayerDevice) player;

            if (device.isHollowed() && player.isAlive()
                    && player.gameMode.getGameModeForPlayer() != GameType.SPECTATOR) {
                if (!player.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING)
                        || player.getEffect(net.minecraft.world.effect.MobEffects.GLOWING).getDuration() < 100) {
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.GLOWING, 200, 0, false, false, true));
                }
                if (!player.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS)
                        || player.getEffect(net.minecraft.world.effect.MobEffects.WEAKNESS).getDuration() < 100) {
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.WEAKNESS, 200, 9, false, false, true));
                }
            }

            if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                long respawnTime = device.getRespawnTime();

                if (respawnTime > 0) {
                    long remainingMillis = respawnTime - now;

                    if (remainingMillis > 0) {
                        // Send Action Bar
                        long seconds = remainingMillis / 1000;
                        long minutes = seconds / 60;
                        long secs = seconds % 60;
                        long hours = minutes / 60;
                        minutes = minutes % 60;

                        String timeString;
                        if (hours > 0) {
                            timeString = String.format("%02d:%02d:%02d", hours, minutes, secs);
                        } else {
                            timeString = String.format("%02d:%02d", minutes, secs);
                        }

                        player.sendSystemMessage(
                                Component.literal("Respawns in: " + timeString).withStyle(ChatFormatting.RED), true);
                    } else {
                        // Ready to Respawn
                        device.setRespawnTime(0); // Reset
                        toRespawn.add(player);
                    }
                }
            }
        }

        for (ServerPlayer player : toRespawn) {
            respawnPlayer(player, server);
        }
    }

    private static void respawnPlayer(ServerPlayer player, MinecraftServer server) {
        // Retrieve the accurate vanilla respawn location (bed, anchor, or world spawn
        // bounds)
        net.minecraft.world.level.portal.TeleportTransition transition = player.findRespawnPositionAndUseSpawnBlock(
                false, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING);

        // Safely teleport the existing player entity without destroying them (fixes
        // ghost blocks & desyncs)
        ServerPlayer freshPlayer = player.teleport(transition);
        if (freshPlayer == null) {
            freshPlayer = player;
        }

        freshPlayer.setGameMode(GameType.SURVIVAL);
        if (ModConfig.get().wipeDataOnDeath) {
            PlayerDataManager.wipePlayerData(freshPlayer);
        }
        freshPlayer.sendSystemMessage(Component.literal("§aRespawned!"), false);
    }
}
