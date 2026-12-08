package fastlauncher.client.hud;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.gui.Gfx;
import fastlauncher.client.gui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public final class HudManager {
    public enum Id { FPS, COORDS, WATERMARK }

    private static final Map<Id, int[]> BOUNDS = new EnumMap<>(Id.class);

    private HudManager() {}

    public static FLConfig.HudEl el(Id id) {
        FLConfig.Ui u = ConfigManager.get().ui;
        return switch (id) {
            case FPS -> u.fps;
            case COORDS -> u.coords;
            case WATERMARK -> u.watermark;
        };
    }

    private static String text(Id id, MinecraftClient mc) {
        return switch (id) {
            case FPS -> mc.getCurrentFps() + " FPS";
            case COORDS -> mc.player == null ? "XYZ" : String.format(Locale.ROOT, "XYZ  %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            case WATERMARK -> "FASTLAUNCHER";
        };
    }

    public static int[] bounds(Id id) { return BOUNDS.get(id); }

    public static void render(DrawContext c, boolean editor) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || (!editor && mc.options.hudHidden)) return;
        float prevAlpha = Gfx.alpha;
        Gfx.alpha = 1f;
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        for (Id id : Id.values()) {
            FLConfig.HudEl e = el(id);
            if (!e.enabled) { BOUNDS.remove(id); continue; }
            String t = text(id, mc);
            int w = Gfx.width(t) + 10, h = 14;
            e.x = Math.max(0, Math.min(e.x, sw - w));
            e.y = Math.max(0, Math.min(e.y, sh - h));
            Gfx.rrect(c, e.x, e.y, w, h, 0xB0101218);
            Gfx.rect(c, e.x, e.y + 1, 2, h - 2, id == Id.WATERMARK ? Theme.accent2() : Theme.accent());
            Gfx.text(c, t, e.x + 6, e.y + 3, id == Id.WATERMARK ? Theme.accent() : Theme.text());
            BOUNDS.put(id, new int[]{e.x, e.y, w, h});
        }
        Gfx.alpha = prevAlpha;
    }
}
