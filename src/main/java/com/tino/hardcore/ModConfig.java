package com.tino.hardcore;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("hardcore-time-based-lives.json").toFile();

    private static ModConfig INSTANCE;

    public int baseDeathTime = 3600 * 4; // Seconds (4 hours default)
    public int globalPenaltyAdd = 3600 * 4; // Seconds
    public int globalPenaltyDecay = 150; // Decay amount
    public int globalPenaltyDecayRate = 3600; // Seconds per decay tick (1 hour)
    public int assassinKillPenalty = 3600 * 8; // Seconds (4.5 hours)
    public int coreReductionValue = 3600 * 4; // Seconds (30 mins)
    public boolean wipeDataOnDeath = false; // Whether to wipe inventory/advancements/bed on death

    public static ModConfig get() {
        if (INSTANCE == null) {
            load();
        }
        return INSTANCE;
    }

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                INSTANCE = GSON.fromJson(reader, ModConfig.class);
            } catch (IOException e) {
                e.printStackTrace();
                INSTANCE = new ModConfig();
            }
        } else {
            INSTANCE = new ModConfig();
            save();
        }
    }

    public static void save() {
        if (INSTANCE == null)
            INSTANCE = new ModConfig();
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(INSTANCE, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String toText() {
        return "BaseTime: " + baseDeathTime + ", GlobalAdd: " + globalPenaltyAdd + ", GlobalDecay: "
                + globalPenaltyDecayRate;
    }
}
