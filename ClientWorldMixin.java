package fastlauncher.client.mixin;

import fastlauncher.client.hooks.HookStatus;
import fastlauncher.client.hooks.SkyHooks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {

    @Inject(method = "getSkyColor(Lnet/minecraft/util/math/Vec3d;F)I", at = @At("RETURN"), cancellable = true, require = 0)
    private void fastlauncher$skyColor(Vec3d cameraPos, float tickProgress, CallbackInfoReturnable<Integer> cir) {
        HookStatus.mark("sky");
        int rgb = SkyHooks.skyColor((ClientWorld) (Object) this, tickProgress);
        if (rgb >= 0) cir.setReturnValue(0xFF000000 | rgb);
    }

    @Inject(method = "getStarBrightness(F)F", at = @At("RETURN"), cancellable = true, require = 0)
    private void fastlauncher$stars(float tickProgress, CallbackInfoReturnable<Float> cir) {
        HookStatus.mark("stars");
        cir.setReturnValue(SkyHooks.starBrightness(cir.getReturnValue()));
    }
}
