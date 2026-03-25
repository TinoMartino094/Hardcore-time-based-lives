package com.tino.hardcore;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;

public class HardcoreGlobalState extends SavedData {
    private int globalPenalty = 0;
    private long lastDecayTimestamp = System.currentTimeMillis();

    public static final Codec<HardcoreGlobalState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("GlobalPenalty").orElse(0).forGetter(HardcoreGlobalState::getGlobalPenalty),
            Codec.LONG.fieldOf("LastDecayTimestamp").orElse(System.currentTimeMillis()).forGetter(HardcoreGlobalState::getLastDecayTimestamp))
            .apply(instance, (penalty, lastDecay) -> new HardcoreGlobalState(penalty, lastDecay)));

    public HardcoreGlobalState() {
    }

    public HardcoreGlobalState(int penalty, long lastDecayTimestamp) {
        this.globalPenalty = penalty;
        this.lastDecayTimestamp = lastDecayTimestamp;
    }

    public int getGlobalPenalty() {
        return globalPenalty;
    }

    public void setGlobalPenalty(int globalPenalty) {
        this.globalPenalty = globalPenalty;
        this.setDirty();
    }

    public void addGlobalPenalty(int amount) {
        this.globalPenalty += amount;
        this.setDirty();
    }

    public long getLastDecayTimestamp() {
        return lastDecayTimestamp;
    }

    public void setLastDecayTimestamp(long lastDecayTimestamp) {
        this.lastDecayTimestamp = lastDecayTimestamp;
        this.setDirty();
    }

    public static HardcoreGlobalState getServerState(MinecraftServer server) {
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld != null) {
            return overworld.getDataStorage().computeIfAbsent(type());
        }
        return new HardcoreGlobalState();
    }

    public static SavedDataType<HardcoreGlobalState> type() {
        return new SavedDataType<HardcoreGlobalState>(
                Identifier.withDefaultNamespace("hardcore_global_state"),
                HardcoreGlobalState::new,
                CODEC,
                DataFixTypes.SAVED_DATA_MAP_DATA);
    }
}
