package fastlauncher.client.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Built-in FASTVISUALS presets. */
public final class Presets {
    private Presets() {}

    public static final Map<String, Consumer<FLConfig>> ALL = new LinkedHashMap<>();

    static {
        ALL.put("Neon Night", c -> make(c, 0x5B6CFF, 0x05030F, 0xC77DFF, 0x2B0F5E, 0xFF3CAC, 0x3FE0FF, 0x7A3CFF, 0x3FE0FF, 0x3FE0FF, 0xB06BFF, 0.2f));
        ALL.put("Aurora", c -> make(c, 0x3DDCA0, 0x03120F, 0x7DFFD8, 0x0B3B4A, 0x3FE0B0, 0x9BFF7A, 0x2FD6B0, 0x7DFF8A, 0x7DFF8A, 0x3FC8FF, 0.15f));
        ALL.put("Sunset Dream", c -> make(c, 0xFF8A5C, 0x1A0A24, 0xFFC46B, 0x4A1650, 0xFF4D7A, 0xFFB35C, 0xFF7A8A, 0xFF5FA8, 0xFFB35C, 0xFF5FA8, 0.25f));
        ALL.put("Crimson Void", c -> make(c, 0x8A1020, 0x000000, 0xFF2A3A, 0x2A0008, 0xFF1030, 0xFF5040, 0x600010, 0xFF3040, 0xFF3040, 0x400010, 0.35f));
        ALL.put("Frozen Ice", c -> make(c, 0xA8E6FF, 0x0A1B30, 0xFFFFFF, 0x1C3C66, 0xCFEFFF, 0xFFFFFF, 0xDDF4FF, 0xFFFFFF, 0xFFFFFF, 0x7AD8FF, 0.2f));
        ALL.put("Clear View", c -> {
            reset(c);
            c.fog.mode = FLConfig.FogMode.OFF;
            c.sky.enabled = true;
            c.sky.dayColor = 0x3F9BFF;
            c.sky.gradient = false;
        });
    }

    private static void reset(FLConfig c) {
        c.sky = new FLConfig.Sky();
        c.fog = new FLConfig.Fog();
        c.enchant = new FLConfig.Enchant();
        c.particles = new FLConfig.Particles();
    }

    private static void make(FLConfig c, int dayTop, int nightTop, int dayHor, int nightHor, int sunset, int sunrise,
                             int fogColor, int glint, int pA, int pB, float fogDensity) {
        reset(c);
        c.sky.enabled = true;
        c.sky.dayColor = dayTop; c.sky.nightColor = nightTop;
        c.sky.gradient = true; c.sky.dayHorizon = dayHor; c.sky.nightHorizon = nightHor;
        c.sky.twilight = true; c.sky.sunsetColor = sunset; c.sky.sunriseColor = sunrise;
        c.sky.starsOverride = true; c.sky.starBrightness = 1f;
        c.fog.mode = FLConfig.FogMode.CUSTOM; c.fog.useCustomColor = true;
        c.fog.color = fogColor; c.fog.density = fogDensity;
        c.enchant.enabled = true; c.enchant.color = glint; c.enchant.brightness = 1.2f; c.enchant.intensity = 1.2f;
        c.particles.enabled = true; c.particles.mode = FLConfig.ColorMode.GRADIENT;
        c.particles.colorA = pA; c.particles.colorB = pB;
        c.particles.potionOverride = true; c.particles.potionMode = FLConfig.ColorMode.SOLID; c.particles.potionColor = pA;
    }

    public static void apply(String name, FLConfig c) {
        Consumer<FLConfig> p = ALL.get(name);
        if (p != null) p.accept(c);
    }
}
