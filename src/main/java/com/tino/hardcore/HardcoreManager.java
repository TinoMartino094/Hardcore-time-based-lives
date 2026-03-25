package com.tino.hardcore;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;

public class HardcoreManager {
    public static void register() {
        ServerPlayerEvents.ALLOW_DEATH.register(HardcoreManager::onAllowDeath);
        ServerPlayerEvents.COPY_FROM.register(HardcoreManager::copyFrom);
        ServerPlayerEvents.AFTER_RESPAWN.register(HardcoreManager::onRespawn);
    }

    private static boolean onAllowDeath(ServerPlayer player, DamageSource source, float amount) {
        if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR || player.isCreative()) {
            return true;
        }

        // We allow death now, but we prepare the data "pre-death"
        ServerPlayerDevice device = (ServerPlayerDevice) player;

        // 1. Calculate Time
        int baseTime = ModConfig.get().baseDeathTime * 20;

        // True Global Penalty from Server Overworld SavedData
        HardcoreGlobalState globalState = HardcoreGlobalState
                .getServerState(((net.minecraft.server.level.ServerLevel) player.level()).getServer());
        int globalPenalty = globalState.getGlobalPenalty();

        int personalPenalty = device.getPersonalPenalty();

        // Hollowed Logic (Placeholder for future balance)
        if (device.isHollowed()) {
            // Logic for hollowed death penalty if different
        }

        int totalTicks = baseTime + globalPenalty + personalPenalty;
        long totalMillis = totalTicks * 50L;
        long respawnTime = System.currentTimeMillis() + totalMillis;

        // 2. Set Device Data (This is set on the DYING player entity)
        device.setRespawnTime(respawnTime);

        // Apply Global Penalty to the Server State
        int addedTicks = ModConfig.get().globalPenaltyAdd * 20;
        globalState.addGlobalPenalty(addedTicks);

        // 3. Handle Kill (Hollowed)
        Entity attacker = source.getEntity();
        if (attacker instanceof ServerPlayer killer && killer != player) {
            HollowedManager.handleKill(player, killer);
        }

        // 4. Message
        // Vanilla handles the death message if we return true.

        return true; // ALLOW STANDARD DEATH (Shows Screen)
    }

    private static void copyFrom(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        // Copy data from the dead player entity to the new fresh one
        ServerPlayerDevice oldDevice = (ServerPlayerDevice) oldPlayer;
        ServerPlayerDevice newDevice = (ServerPlayerDevice) newPlayer;

        newDevice.setRespawnTime(oldDevice.getRespawnTime());
        newDevice.setPersonalPenalty(oldDevice.getPersonalPenalty());

        // If they died and were hollowed, their status resets upon death.
        if (oldDevice.isHollowed() && !alive) {
            newDevice.setHollowed(false);
            HollowedManager.setHollowedStatus(newPlayer, false);
        } else {
            newDevice.setHollowed(oldDevice.isHollowed());
        }
    }

    private static void onRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        // This runs AFTER "Respawn" is clicked and player is in the world.
        ServerPlayerDevice device = (ServerPlayerDevice) newPlayer;
        long respawnTime = device.getRespawnTime();

        // Timer Logic: Check if time remains.
        // Key: respawnTime was set at moment of death. System.currentTimeMillis() has
        // advanced since then.
        // So this effectively counts down while they were on the death screen / logged
        // out.
        if (respawnTime > System.currentTimeMillis()) {
            // Still Banned
            newPlayer.setGameMode(GameType.SPECTATOR);

            long remaining = respawnTime - System.currentTimeMillis();
            newPlayer.sendSystemMessage(
                    Component.literal("§cYou died. You an start a new live in " + (remaining / 1000) + "s"), false);

            // Wipe Data
            // If gamerule keepInventory is true, they have items. We wipe them.
            // If keepInventory is false, they dropped them. We ensure they are empty.
            if (ModConfig.get().wipeDataOnDeath) {
                PlayerDataManager.wipePlayerData(newPlayer);
            }
        } else {
            // Timer expired while they were dead/offline, or an admin pardoned them.

            // Only execute survival regeneration IF THEY WERE ACTUALLY DEAD.
            // onRespawn also triggers when a living player crosses dimensions (alive =
            // true).
            // We do not want to wipe their inventory just for walking into the Nether!
            if (!alive || respawnTime != 0) {
                // We wipe their data NOW, so that their bed spawn point is deleted.
                if (ModConfig.get().wipeDataOnDeath) {
                    PlayerDataManager.wipePlayerData(newPlayer);
                }

                // We intentionally do NOT apply SURVIVAL mode here, because Vanilla Hardcore
                // client packets will immediately override it back to Spectator.
                // Instead, we set their timer to 1 millisecond.
                // On the very next tick, TickHandler will catch them out-of-band, calculate
                // their brand new random world spawn (since bed is wiped), teleport them,
                // and perfectly sync SURVIVAL mode to the client!
                device.setRespawnTime(1);
            }
        }
    }
}
