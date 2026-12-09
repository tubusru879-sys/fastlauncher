package fastlauncher.client.render;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.hooks.HookStatus;
import fastlauncher.client.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.Random;

/** Spawns a short colored particle burst when the player swings a sword or axe. */
public final class WeaponTrail {
    private static final Random RNG = new Random();
    private static int lastTicks = -1;

    private WeaponTrail() {}

    public static void tick(MinecraftClient mc) {
        FLConfig.Weapon w = ConfigManager.get().weapon;
        HookStatus.mark("weapontrail");
        if (!w.trail || mc.player == null || mc.world == null) { lastTicks = -1; return; }
        ItemStack held = mc.player.getMainHandStack();
        if (!(held.getItem() instanceof SwordItem) && !(held.getItem() instanceof AxeItem)) { lastTicks = -1; return; }
        boolean swinging = mc.player.handSwinging;
        int ticks = mc.player.handSwingTicks;
        if (swinging && ticks <= 2 && ticks != lastTicks) {
            spawn(mc, w);
        }
        lastTicks = swinging ? ticks : -1;
    }

    private static void spawn(MinecraftClient mc, FLConfig.Weapon w) {
        int n = Math.max(1, Math.round(10 * w.trailAmount));
        Vec3d base = mc.player.getEyePos()
                .add(mc.player.getRotationVec(1f).multiply(1.3))
                .add(0, -0.35, 0);
        for (int i = 0; i < n; i++) {
            int rgb = switch (w.trailMode) {
                case SOLID -> w.trailColorA;
                case RAINBOW -> Colors.hsv(RNG.nextFloat(), 0.8f, 1f);
                case GRADIENT -> Colors.lerp(w.trailColorA, w.trailColorB, RNG.nextFloat());
            };
            Vector3f col = new Vector3f(Colors.r(rgb) / 255f, Colors.g(rgb) / 255f, Colors.b(rgb) / 255f);
            mc.world.addParticle(new DustParticleEffect(col, 1.1f),
                    base.x + RNG.nextGaussian() * 0.25, base.y + RNG.nextGaussian() * 0.2, base.z + RNG.nextGaussian() * 0.25,
                    0, 0, 0);
        }
    }
}
