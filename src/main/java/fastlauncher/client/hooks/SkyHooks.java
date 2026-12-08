package fastlauncher.client.hooks;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.util.Colors;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public final class SkyHooks {
    private SkyHooks() {}

    public static float daylight(ClientWorld w, float tp) {
        float angle = w.getSkyAngle(tp);
        float cos = MathHelper.cos(angle * (float) (Math.PI * 2.0));
        return MathHelper.clamp(cos * 2f + 0.5f, 0f, 1f);
    }

    private static float weatherDim(ClientWorld w, float tp) {
        return MathHelper.clamp(1f - w.getRainGradient(tp) * 0.45f - w.getThunderGradient(tp) * 0.25f, 0.3f, 1f);
    }

    /** Returns replacement RGB (no alpha) for the sky colour, or -1 to keep vanilla. */
    public static int skyColor(ClientWorld w, float tp) {
        FLConfig.Sky s = ConfigManager.get().sky;
        if (!s.enabled || w.getRegistryKey() != World.OVERWORLD) return -1;
        int col = Colors.lerp(s.nightColor, s.dayColor, daylight(w, tp));
        return Colors.scale(col, weatherDim(w, tp));
    }

    /** Returns replacement RGB for the horizon/fog colour, or -1 to keep vanilla. */
    public static int horizonColor(ClientWorld w, float tp) {
        FLConfig.Sky s = ConfigManager.get().sky;
        if (!s.enabled || !s.gradient || w.getRegistryKey() != World.OVERWORLD) return -1;
        int col = Colors.lerp(s.nightHorizon, s.dayHorizon, daylight(w, tp));
        return Colors.scale(col, weatherDim(w, tp));
    }

    public static float starBrightness(float original) {
        FLConfig.Sky s = ConfigManager.get().sky;
        if (!s.enabled || !s.starsOverride) return original;
        float base = s.starsAlways ? 1f : original;
        return MathHelper.clamp(base * s.starBrightness, 0f, 1f);
    }
}
