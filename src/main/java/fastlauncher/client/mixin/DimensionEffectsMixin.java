package fastlauncher.client.mixin;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.hooks.HookStatus;
import net.minecraft.client.render.DimensionEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DimensionEffects.class)
public abstract class DimensionEffectsMixin {

    @Inject(method = "getSkyColor(F)I", at = @At("RETURN"), cancellable = true, require = 0)
    private void fastlauncher$twilight(float skyAngle, CallbackInfoReturnable<Integer> cir) {
        HookStatus.mark("twilight");
        int orig = cir.getReturnValue();
        if (orig == 0) return;
        FLConfig.Sky s = ConfigManager.get().sky;
        if (!s.enabled || !s.twilight) return;
        int custom = skyAngle < 0.5f ? s.sunsetColor : s.sunriseColor;
        cir.setReturnValue((orig & 0xFF000000) | (custom & 0xFFFFFF));
    }
}
