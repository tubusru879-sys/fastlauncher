package fastlauncher.client.hooks;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.util.Colors;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;

import java.util.Random;

public final class ParticleHooks {
    private static final Random RNG = new Random();
    private ParticleHooks() {}

    /** Returns false if the particle should be discarded. */
    public static boolean process(Particle p) {
        FLConfig.Particles c = ConfigManager.get().particles;
        if (p instanceof SpellParticle && c.potionOverride) {
            if (c.potionAmount < 0.999f && RNG.nextFloat() > c.potionAmount) return false;
            paint(p, c.potionMode, c.potionColor, c.colorB, 1f);
            if (Math.abs(c.potionSize - 1f) > 0.01f) p.scale(c.potionSize);
            return true;
        }
        if (!c.enabled) return true;
        if (c.amount < 0.999f && RNG.nextFloat() > c.amount) return false;
        paint(p, c.mode, c.colorA, c.colorB, c.brightness);
        if (Math.abs(c.size - 1f) > 0.01f) p.scale(c.size);
        return true;
    }

    private static void paint(Particle p, FLConfig.ColorMode mode, int a, int b, float bright) {
        int rgb = switch (mode) {
            case SOLID -> a;
            case RAINBOW -> Colors.hsv((System.currentTimeMillis() % 3000L) / 3000f + RNG.nextFloat() * 0.12f, 0.75f, 1f);
            case GRADIENT -> Colors.lerp(a, b, RNG.nextFloat());
        };
        float k = Math.min(bright, 2f);
        p.setColor(clamp01(Colors.r(rgb) / 255f * k), clamp01(Colors.g(rgb) / 255f * k), clamp01(Colors.b(rgb) / 255f * k));
    }

    private static float clamp01(float v) { return v < 0f ? 0f : Math.min(v, 1f); }
}
