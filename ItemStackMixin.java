package fastlauncher.client.mixin;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.hooks.HookStatus;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forces the (optionally recoloured) enchantment glint onto swords/axes in Weapon tab "Force glow" mode. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "hasGlint", at = @At("RETURN"), cancellable = true, require = 0)
    private void fastlauncher$forceGlow(CallbackInfoReturnable<Boolean> cir) {
        HookStatus.mark("weaponglow");
        if (cir.getReturnValue()) return;
        if (!ConfigManager.get().weapon.forceGlow) return;
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof SwordItem || self.getItem() instanceof AxeItem) {
            cir.setReturnValue(true);
        }
    }
}
