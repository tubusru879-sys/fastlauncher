package fastlauncher.client.config;

import fastlauncher.client.render.GlintTextures;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public final class ProfileManager {
    private ProfileManager() {}

    public static Path dir() { return ConfigManager.baseDir().resolve("profiles"); }

    public static String cleanName(String n) {
        if (n == null) return "";
        String s = n.trim().replaceAll("[^A-Za-z0-9 _\\-]", "").trim();
        return s.length() > 32 ? s.substring(0, 32).trim() : s;
    }

    public static List<String> list() {
        List<String> out = new ArrayList<>();
        try {
            Files.createDirectories(dir());
            try (Stream<Path> s = Files.list(dir())) {
                s.map(p -> p.getFileName().toString())
                 .filter(f -> f.endsWith(".json"))
                 .forEach(f -> out.add(f.substring(0, f.length() - 5)));
            }
        } catch (Exception ignored) {}
        Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    public static boolean save(String name) {
        name = cleanName(name);
        if (name.isEmpty()) return false;
        try {
            Files.createDirectories(dir());
            Files.writeString(dir().resolve(name + ".json"), ConfigManager.GSON.toJson(ConfigManager.get()), StandardCharsets.UTF_8);
            ConfigManager.get().general.lastProfile = name;
            ConfigManager.markDirty();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean load(String name) {
        try {
            String json = Files.readString(dir().resolve(cleanName(name) + ".json"), StandardCharsets.UTF_8);
            FLConfig parsed = ConfigManager.parse(json);
            if (parsed == null) return false;
            ConfigManager.get().applyVisualsFrom(parsed);
            ConfigManager.get().general.lastProfile = name;
            ConfigManager.markDirty();
            GlintTextures.request();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean delete(String name) {
        try {
            return Files.deleteIfExists(dir().resolve(cleanName(name) + ".json"));
        } catch (Exception e) {
            return false;
        }
    }

    private static String encode(String json) {
        return "FV1:" + Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    public static String exportCurrent() { return encode(ConfigManager.GSON.toJson(ConfigManager.get())); }

    public static String export(String name) {
        try {
            return encode(Files.readString(dir().resolve(cleanName(name) + ".json"), StandardCharsets.UTF_8));
        } catch (Exception e) {
            return null;
        }
    }

    /** Imports a profile string; applies it and saves it as a new profile. Returns the new profile name or null. */
    public static String importFrom(String text) {
        if (text == null) return null;
        text = text.trim();
        try {
            String json = text.startsWith("FV1:")
                    ? new String(Base64.getDecoder().decode(text.substring(4)), StandardCharsets.UTF_8)
                    : text;
            if (!json.startsWith("{")) return null;
            FLConfig parsed = ConfigManager.parse(json);
            if (parsed == null) return null;
            ConfigManager.get().applyVisualsFrom(parsed);
            List<String> existing = list();
            int i = 1;
            while (existing.contains("Imported-" + i)) i++;
            String name = "Imported-" + i;
            save(name);
            GlintTextures.request();
            return name;
        } catch (Exception e) {
            return null;
        }
    }
}
