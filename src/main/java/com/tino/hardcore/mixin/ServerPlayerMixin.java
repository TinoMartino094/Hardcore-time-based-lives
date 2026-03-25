package com.tino.hardcore.mixin;

import com.tino.hardcore.ServerPlayerDevice;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin implements ServerPlayerDevice {
    @Unique
    private long respawnTime = 0; // 0 means not dead/waiting
    @Unique
    private int personalPenalty = 0;
    @Unique
    private boolean isHollowed = false;

    @Override
    public void setRespawnTime(long timestamp) {
        this.respawnTime = timestamp;
    }

    @Override
    public long getRespawnTime() {
        return this.respawnTime;
    }

    @Override
    public void setPersonalPenalty(int ticks) {
        this.personalPenalty = ticks;
    }

    @Override
    public int getPersonalPenalty() {
        return this.personalPenalty;
    }

    @Override
    public void setHollowed(boolean isHollowed) {
        this.isHollowed = isHollowed;
    }

    @Override
    public boolean isHollowed() {
        return this.isHollowed;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void saveHardcoreData(ValueOutput output, CallbackInfo ci) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("RespawnTime", respawnTime);
        tag.putInt("PersonalPenalty", personalPenalty);
        tag.putBoolean("IsHollowed", isHollowed);
        output.store("hardcore_time_based_lives", CompoundTag.CODEC, tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void loadHardcoreData(ValueInput input, CallbackInfo ci) {
        input.read("hardcore_time_based_lives", CompoundTag.CODEC).ifPresent(tag -> {
            this.respawnTime = tag.getLong("RespawnTime").orElse(0L);
            this.personalPenalty = tag.getInt("PersonalPenalty").orElse(0);
            this.isHollowed = tag.getBoolean("IsHollowed").orElse(false);
        });
    }
}
