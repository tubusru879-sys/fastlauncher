package fastlauncher.client.hooks;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.config.FogMath;
import fastlauncher.client.util.Colors;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.client.render.Fog;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;

public final class FogHooks {
    private FogHooks() {}

    /** Returns a replacement Fog, or null to keep vanilla. */
    public static Fog modify(Camera camera, BackgroundRenderer.FogType type, Fog orig) {
        FLConfig.Fog c = ConfigManager.get().fog;
        if (c.mode == FLConfig.FogMode.VANILLA) return null;
        if (camera.getSubmersionType() != CameraSubmersionType.NONE) return null;
        Entity e = camera.getFocusedEntity();
        if (e instanceof LivingEntity le
                && (le.hasStatusEffect(StatusEffects.BLINDNESS) || le.hasStatusEffect(StatusEffects.DARKNESS))) {
            return null;
        }
        float r = orig.red(), g = orig.green(), b = orig.blue();
        if (c.useCustomColor) {
            r = Colors.r(c.color) / 255f;
            g = Colors.g(c.color) / 255f;
            b = Colors.b(c.color) / 255f;
        }
        if (c.mode == FLConfig.FogMode.OFF) {
            return new Fog(Float.MAX_VALUE, Float.MAX_VALUE, orig.shape(), r, g, b, 0f);
        }
        float start = orig.start(), end = orig.end();
        if (type == BackgroundRenderer.FogType.FOG_TERRAIN) {
            float[] range = FogMath.range(end, c);
            start = range[0];
            end = range[1];
        }
        return new Fog(start, end, orig.shape(), r, g, b, orig.alpha() * c.opacity);
    }
}
