package fastlauncher.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fastlauncher.client.FastLauncherClient;
import fastlauncher.client.render.GlintTextures;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static FLConfig cfg = new FLConfig();
    private static boolean dirty;
    private static long lastChange;

    private ConfigManager() {}

    public static FLConfig get() { return cfg; }
    public static Path baseDir() { return FabricLoader.getInstance().getConfigDir().resolve("fastlauncher"); }
    public static Path file() { return baseDir().resolve("config.json"); }

    public static void load() {
        try {
            Files.createDirectories(baseDir());
            if (Files.exists(file())) {
                FLConfig loaded = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8), FLConfig.class);
                if (loaded != null) cfg = loaded;
            }
        } catch (Exception e) {
            FastLauncherClient.LOGGER.error("Failed to load config, using defaults", e);
        }
        cfg.sanitize();
        saveNow();
    }

    public static void markDirty() { dirty = true; lastChange = System.currentTimeMillis(); }

    public static void tick() {
        if (dirty && System.currentTimeMillis() - lastChange > 500) saveNow();
    }

    public static synchronized void saveNow() {
        try {
            Files.createDirectories(baseDir());
            Files.writeString(file(), GSON.toJson(cfg), StandardCharsets.UTF_8);
            dirty = false;
        } catch (Exception e) {
            FastLauncherClient.LOGGER.error("Failed to save config", e);
        }
    }

    public static void resetAll() {
        cfg = new FLConfig();
        GlintTextures.request();
        markDirty();
    }

    public static FLConfig parse(String json) {
        try {
            FLConfig c = GSON.fromJson(json, FLConfig.class);
            if (c != null) c.sanitize();
            return c;
        } catch (Exception e) {
            return null;
        }
    }
}
