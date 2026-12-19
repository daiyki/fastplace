package com.example.fastplace.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Holds every setting of the mod and saves/loads them from config/fastplace.json.
 *
 * Other classes always read values through FastPlaceConfig.get(), so a change made in the
 * settings screen is used on the very next tick - no restart needed.
 */
public final class FastPlaceConfig {

    // One game tick is 50 ms. Minecraft reads the mouse once per tick, so 1 tick is the
    // fastest possible rate (20 placements per second). Going lower is not possible.
    public static final int MIN_DELAY_TICKS = 1;
    public static final int MAX_DELAY_TICKS = 20;
    public static final int DEFAULT_DELAY_TICKS = 2;
    public static final int MS_PER_TICK = 50;

    /** HOLD: faster placement while you hold right-click. TOGGLE: the key starts/stops auto-placing. */
    public enum Mode { HOLD, TOGGLE }

    /** Ready-made speeds. "Custom" is any delay that does not match one of these. */
    public enum Preset {
        VANILLA("fastplace.config.preset.vanilla", 4),
        NORMAL("fastplace.config.preset.normal", 3),
        FAST("fastplace.config.preset.fast", 2),
        TURBO("fastplace.config.preset.turbo", 1);

        public final String translationKey;
        public final int ticks;

        Preset(String translationKey, int ticks) {
            this.translationKey = translationKey;
            this.ticks = ticks;
        }

        /** Returns the preset matching this delay, or null if the delay is custom. */
        public static Preset fromTicks(int ticks) {
            for (Preset preset : values()) {
                if (preset.ticks == ticks) return preset;
            }
            return null;
        }
    }

    // ---- The saved settings (public so Gson can read/write them) ----
    public boolean enabled = true;
    public Mode mode = Mode.HOLD;
    public int delayTicks = DEFAULT_DELAY_TICKS;
    public boolean showMessages = true;

    // ---- Loading / saving ----
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static FastPlaceConfig instance = new FastPlaceConfig();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("fastplace.json");
    }

    public static FastPlaceConfig get() {
        return instance;
    }

    /** Reads the file. If it is missing or broken, safe defaults are used and the file is rewritten. */
    public static void load() {
        Path path = file();
        FastPlaceConfig loaded = null;
        if (Files.exists(path)) {
            try {
                loaded = GSON.fromJson(Files.readString(path), FastPlaceConfig.class);
            } catch (Exception e) { // unreadable or invalid JSON
                System.err.println("[fastplace] Could not read config, using defaults: " + e);
            }
        }
        instance = loaded != null ? loaded : new FastPlaceConfig();
        instance.validate();
        save();
    }

    public static void save() {
        instance.validate();
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[fastplace] Could not save config: " + e);
        }
    }

    public static void resetToDefaults() {
        instance = new FastPlaceConfig();
        save();
    }

    /** Fixes any invalid value (for example if someone hand-edited the file). */
    public void validate() {
        if (mode == null) mode = Mode.HOLD;
        delayTicks = Math.max(MIN_DELAY_TICKS, Math.min(MAX_DELAY_TICKS, delayTicks));
    }
}
