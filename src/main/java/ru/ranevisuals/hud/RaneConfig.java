package ru.ranevisuals.hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class RaneConfig {
    public boolean hudEnabled = true;
    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showDirection = true;
    public boolean showServer = true;
    public boolean showClock = true;
    public boolean showHealth = true;
    public boolean showKeystrokes = true;
    public boolean showCps = true;

    public int accentColor = 0xFF00E5FF;
    public int x = 8;
    public int y = 8;
    public int keysX = 8;
    public int keysY = 90;
    public int cpsX = 8;
    public int cpsY = 150;
    public int activePos = 0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("ranevisuals.json");

    private static RaneConfig instance;

    public static RaneConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static RaneConfig load() {
        try {
            if (Files.exists(PATH)) {
                RaneConfig cfg = GSON.fromJson(Files.readString(PATH), RaneConfig.class);
                if (cfg != null) {
                    return cfg;
                }
            }
        } catch (Exception ignored) {
        }
        return new RaneConfig();
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }
}
