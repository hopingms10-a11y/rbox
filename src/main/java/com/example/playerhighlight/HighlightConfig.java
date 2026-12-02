package com.example.playerhighlight;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public class HighlightConfig {
    public enum Kind { ENEMY, FRIEND }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("playerhighlight.json");

    public static HighlightConfig INSTANCE = new HighlightConfig();

    // ---- saved settings (you can also edit the JSON file by hand) ----
    public boolean enabled = true;

    public String enemyColor = "#FF2020";   // red
    public int enemyOpacity = 85;            // percent

    public String friendColor = "#808080";  // gray  (use #202020 for black)
    public int friendOpacity = 75;           // percent

    public LinkedHashSet<String> enemies = new LinkedHashSet<>();
    public LinkedHashSet<String> friends = new LinkedHashSet<>();

    // ---- logic ----
    /** Returns ARGB color for this player name, or 0 if the player should not be highlighted. */
    public int getColorFor(String playerName) {
        if (!enabled || playerName == null) return 0;
        String key = playerName.toLowerCase(Locale.ROOT);
        if (enemies.contains(key)) return toArgb(enemyColor, enemyOpacity, 0xFF2020);
        if (friends.contains(key)) return toArgb(friendColor, friendOpacity, 0x808080);
        return 0;
    }

    private static int toArgb(String hex, int opacityPercent, int fallbackRgb) {
        int rgb;
        try {
            rgb = Integer.parseInt(hex.replace("#", "").trim(), 16) & 0xFFFFFF;
        } catch (Exception e) {
            rgb = fallbackRgb;
        }
        int p = Math.max(0, Math.min(100, opacityPercent));
        int alpha = Math.round(p * 255f / 100f);
        return (alpha << 24) | rgb;
    }

    public Set<String> get(Kind kind) {
        return kind == Kind.ENEMY ? enemies : friends;
    }

    /** Adds the name to one list and removes it from the other. Returns false if it was already there. */
    public boolean add(Kind kind, String name) {
        String key = name.toLowerCase(Locale.ROOT);
        get(kind == Kind.ENEMY ? Kind.FRIEND : Kind.ENEMY).remove(key);
        boolean added = get(kind).add(key);
        save();
        return added;
    }

    public boolean remove(Kind kind, String name) {
        boolean removed = get(kind).remove(name.toLowerCase(Locale.ROOT));
        save();
        return removed;
    }

    public void clear(Kind kind) {
        get(kind).clear();
        save();
    }

    // ---- file io ----
    public static void load() {
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                HighlightConfig loaded = GSON.fromJson(r, HighlightConfig.class);
                if (loaded != null) {
                    if (loaded.enemies == null) loaded.enemies = new LinkedHashSet<>();
                    if (loaded.friends == null) loaded.friends = new LinkedHashSet<>();
                    INSTANCE = loaded;
                }
            } catch (Exception e) {
                PlayerHighlightClient.LOGGER.error("Could not read config, using defaults", e);
            }
        }
        INSTANCE.save();
    }

    public void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(this, w);
        } catch (IOException e) {
            PlayerHighlightClient.LOGGER.error("Could not save config", e);
        }
    }
}
