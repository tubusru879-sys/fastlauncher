package fastlauncher.client.mixin;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.hooks.HookStatus;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

/**
 * Appends a distance ("(12m)") to the nametag Minecraft is already about to draw for a player.
 * Does not change which entities are rendered, render distance, or occlusion in any way -
 * it only edits the text of a label the vanilla game has already decided to show.
 */
@Mixin(EntityRenderer.class)
public abstract class PlayerTagMixin {

    @Unique
    private static Entity fastlauncher$currentEntity;

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"), require = 0)
    private void fastlauncher$captureEntity(Entity entity, Text text, MatrixStack matrices,
                                             VertexConsumerProvider vertexConsumers, int light, float tickDelta, CallbackInfo ci) {
        fastlauncher$currentEntity = entity;
    }

    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), argsOnly = true, require = 0)
    private Text fastlauncher$appendDistance(Text text) {
        HookStatus.mark("playertags");
        if (!ConfigManager.get().ui.playerTags) return text;
        MinecraftClient mc = MinecraftClient.getInstance();
        Entity entity = fastlauncher$currentEntity;
        if (mc.player == null || !(entity instanceof PlayerEntity) || entity == mc.player) return text;
        double d = mc.player.distanceTo(entity);
        return text.copy().append(Text.literal(String.format(Locale.ROOT, " (%.0fm)", d)));
    }
}
