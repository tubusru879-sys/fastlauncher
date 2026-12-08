package fastlauncher.client.mixin;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.hooks.FogHooks;
import fastlauncher.client.hooks.HookStatus;
import fastlauncher.client.hooks.SkyHooks;
import fastlauncher.client.util.Colors;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.client.render.Fog;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {

    @Inject(method = "getFogColor(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/world/ClientWorld;IF)Lorg/joml/Vector4f;",
            at = @At("RETURN"), require = 0)
    private static void fastlauncher$horizon(Camera camera, float tickProgress, ClientWorld world, int viewDistance,
                                             float skyDarkness, CallbackInfoReturnable<Vector4f> cir) {
        HookStatus.mark("fogcolor");
        if (!ConfigManager.get().sky.enabled || camera.getSubmersionType() != CameraSubmersionType.NONE) return;
        int rgb = SkyHooks.horizonColor(world, tickProgress);
        if (rgb < 0) return;
        Vector4f v = cir.getReturnValue();
        v.set(Colors.r(rgb) / 255f, Colors.g(rgb) / 255f, Colors.b(rgb) / 255f, v.w);
    }

    @Inject(method = "applyFog(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/BackgroundRenderer$FogType;Lorg/joml/Vector4f;FZF)Lnet/minecraft/client/render/Fog;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private static void fastlauncher$fog(Camera camera, BackgroundRenderer.FogType type, Vector4f color, float viewDistance,
                                         boolean thick, float tickProgress, CallbackInfoReturnable<Fog> cir) {
        HookStatus.mark("fog");
        Fog f = FogHooks.modify(camera, type, cir.getReturnValue());
        if (f != null) cir.setReturnValue(f);
    }
}
