package fastlauncher.client;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.gui.FLScreen;
import fastlauncher.client.gui.Lang;
import fastlauncher.client.hud.HudEditorScreen;
import fastlauncher.client.hud.HudManager;
import fastlauncher.client.render.GlintTextures;
import fastlauncher.client.render.WeaponTrail;
import fastlauncher.client.util.Colors;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourceReloadListenerKeys;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.List;

public class FastLauncherClient implements ClientModInitializer {
    public static final String MOD_ID = "fastlauncher";
    public static final Logger LOGGER = LoggerFactory.getLogger("FASTLAUNCHER");
    public static KeyBinding OPEN_KEY;

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        try {
            Lang.override = Lang.Language.valueOf(ConfigManager.get().ui.language);
        } catch (Exception ignored) {
            Lang.override = Lang.Language.AUTO;
        }

        OPEN_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fastlauncher.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.fastlauncher"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_KEY.wasPressed()) {
                if (client.currentScreen == null && client.world != null) {
                    client.setScreen(new FLScreen());
                }
            }
            ConfigManager.tick();
            GlintTextures.flush();
            WeaponTrail.tick(client);
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> HudManager.render(ctx, false));

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof FLScreen || screen instanceof HudEditorScreen) return;
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, td) -> {
                FLConfig.Ui ui = ConfigManager.get().ui;
                if (!ui.tintScreens || ui.tintAlpha <= 0f) return;
                ctx.fill(0, 0, s.width, s.height, Colors.argb(ui.tintColor, ui.tintAlpha));
            });
        });

        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() { return Identifier.of(MOD_ID, "glint"); }

            @Override
            public Collection<Identifier> getFabricDependencies() { return List.of(ResourceReloadListenerKeys.TEXTURES); }

            @Override
            public void reload(ResourceManager manager) { GlintTextures.refresh(); }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> ConfigManager.saveNow());
        LOGGER.info("FASTLAUNCHER Client loaded. Press RIGHT SHIFT in a world to open the menu.");
    }
}
