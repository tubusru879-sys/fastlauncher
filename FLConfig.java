package fastlauncher.client.config;

public class FLConfig {
    public Sky sky = new Sky();
    public Fog fog = new Fog();
    public Enchant enchant = new Enchant();
    public Particles particles = new Particles();
    public Weapon weapon = new Weapon();
    public Ui ui = new Ui();
    public General general = new General();

    public enum FogMode { VANILLA, CUSTOM, OFF }
    public enum GlintEffect { CLASSIC, SOFT, SHARP, RAINBOW, INVERTED }
    public enum ColorMode { SOLID, RAINBOW, GRADIENT }

    public static class Sky {
        public boolean enabled = false;
        public int dayColor = 0x4FA8FF;
        public int nightColor = 0x070B22;
        public boolean gradient = true;
        public int dayHorizon = 0xB58CFF;
        public int nightHorizon = 0x2A1058;
        public boolean twilight = true;
        public int sunsetColor = 0xFF5FA8;
        public int sunriseColor = 0x7AD8FF;
        public boolean starsOverride = false;
        public float starBrightness = 1.0f;
        public boolean starsAlways = false;
    }

    public static class Fog {
        public FogMode mode = FogMode.VANILLA;
        public boolean useCustomColor = true;
        public int color = 0x9A7BFF;
        public float density = 0.15f;
        public float distance = 1.0f;
        public float opacity = 1.0f;
        public float smoothness = 0.3f;
    }

    public static class Enchant {
        public boolean enabled = false;
        public int color = 0x8A5CFF;
        public float brightness = 1.0f;
        public float intensity = 1.0f;
        public GlintEffect effect = GlintEffect.CLASSIC;
    }

    public static class Particles {
        public boolean enabled = false;
        public ColorMode mode = ColorMode.SOLID;
        public int colorA = 0x66E0FF;
        public int colorB = 0xB06BFF;
        public float size = 1.0f;
        public float brightness = 1.0f;
        public float amount = 1.0f;
        public boolean potionOverride = false;
        public ColorMode potionMode = ColorMode.SOLID;
        public int potionColor = 0xFF66E0;
        public float potionSize = 1.0f;
        public float potionAmount = 1.0f;
    }

    public static class Weapon {
        public boolean forceGlow = false;
        public boolean trail = false;
        public ColorMode trailMode = ColorMode.GRADIENT;
        public int trailColorA = 0x66E0FF;
        public int trailColorB = 0xB06BFF;
        public float trailAmount = 0.6f;
    }

    public static class HudEl {
        public boolean enabled;
        public int x, y;
        public HudEl() {}
        public HudEl(boolean enabled, int x, int y) { this.enabled = enabled; this.x = x; this.y = y; }
    }

    public static class Ui {
        public int accent = 0x8B5CFF;
        public int accent2 = 0x3FC8FF;
        public int textColor = 0xF2F4FF;
        public float menuOpacity = 0.94f;
        public float menuScale = 1.0f;
        public boolean animations = true;
        public boolean tintScreens = false;
        public int tintColor = 0x8B5CFF;
        public float tintAlpha = 0.15f;
        public HudEl fps = new HudEl(false, 6, 6);
        public HudEl coords = new HudEl(false, 6, 24);
        public HudEl watermark = new HudEl(false, 6, 42);
        public boolean playerTags = false;
        public String language = "AUTO";
    }

    public static class General {
        public String lastProfile = "";
    }

    private static float cl(float v, float lo, float hi) {
        if (Float.isNaN(v)) return lo;
        return Math.max(lo, Math.min(hi, v));
    }

    public void sanitize() {
        if (sky == null) sky = new Sky();
        if (fog == null) fog = new Fog();
        if (enchant == null) enchant = new Enchant();
        if (particles == null) particles = new Particles();
        if (weapon == null) weapon = new Weapon();
        if (ui == null) ui = new Ui();
        if (general == null) general = new General();
        if (ui.fps == null) ui.fps = new HudEl(false, 6, 6);
        if (ui.coords == null) ui.coords = new HudEl(false, 6, 24);
        if (ui.watermark == null) ui.watermark = new HudEl(false, 6, 42);
        if (ui.language == null) ui.language = "AUTO";
        if (fog.mode == null) fog.mode = FogMode.VANILLA;
        if (enchant.effect == null) enchant.effect = GlintEffect.CLASSIC;
        if (particles.mode == null) particles.mode = ColorMode.SOLID;
        if (particles.potionMode == null) particles.potionMode = ColorMode.SOLID;
        if (weapon.trailMode == null) weapon.trailMode = ColorMode.GRADIENT;
        weapon.trailAmount = cl(weapon.trailAmount, 0f, 1f);
        sky.starBrightness = cl(sky.starBrightness, 0f, 1f);
        fog.density = cl(fog.density, 0f, 1f);
        fog.distance = cl(fog.distance, 0.1f, 2f);
        fog.opacity = cl(fog.opacity, 0f, 1f);
        fog.smoothness = cl(fog.smoothness, 0f, 1f);
        enchant.brightness = cl(enchant.brightness, 0.2f, 2f);
        enchant.intensity = cl(enchant.intensity, 0.2f, 2.5f);
        particles.size = cl(particles.size, 0.2f, 3f);
        particles.brightness = cl(particles.brightness, 0.2f, 2f);
        particles.amount = cl(particles.amount, 0f, 1f);
        particles.potionSize = cl(particles.potionSize, 0.2f, 3f);
        particles.potionAmount = cl(particles.potionAmount, 0f, 1f);
        ui.menuOpacity = cl(ui.menuOpacity, 0.3f, 1f);
        ui.menuScale = cl(ui.menuScale, 0.6f, 1.6f);
        ui.tintAlpha = cl(ui.tintAlpha, 0f, 0.8f);
    }

    /** Copies all visual sections (sky, fog, enchant, particles, ui) from another config. */
    public void applyVisualsFrom(FLConfig other) {
        FLConfig c = ConfigManager.GSON.fromJson(ConfigManager.GSON.toJson(other), FLConfig.class);
        c.sanitize();
        sky = c.sky; fog = c.fog; enchant = c.enchant; particles = c.particles; weapon = c.weapon; ui = c.ui;
    }
}
