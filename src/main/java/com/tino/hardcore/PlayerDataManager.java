package com.tino.hardcore;

import com.tino.hardcore.mixin.PlayerListAccessor;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class PlayerDataManager {
    public static void wipePlayerData(ServerPlayer player) {
        // 1. Clear Inventory & Equipment
        player.getInventory().clearContent();
        player.getEnderChestInventory().clearContent();

        // 2. Reset Status
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(5.0f);
        player.setExperiencePoints(0);
        player.setExperienceLevels(0);
        player.setScore(0);
        player.removeAllEffects();

        // 3. Reset Spawn Point
        player.setRespawnPosition(null, false);

        // 4. Revoke All Advancements
        // Use a copy to avoid ConcurrentModificationException if revoking triggers
        // changes
        try {
            List<AdvancementHolder> advancements = new ArrayList<>(
                    player.level().getServer().getAdvancements().getAllAdvancements());
            for (AdvancementHolder holder : advancements) {
                AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
                if (progress.hasProgress()) {
                    for (String criterion : progress.getCompletedCriteria()) {
                        player.getAdvancements().revoke(holder, criterion);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Hardcore Lives: Failed to wipe advancements cleanly: " + e.getMessage());
        }

        // 5. Save immediately
        ((PlayerListAccessor) player.level().getServer().getPlayerList()).invokeSave(player);
    }
}
