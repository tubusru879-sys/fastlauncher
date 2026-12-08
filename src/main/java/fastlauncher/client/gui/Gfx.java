package fastlauncher.client.gui;

import fastlauncher.client.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Small drawing helpers with a global alpha multiplier (used for menu fade-in). */
public final class Gfx {
    public static float alpha = 1f;
    public static float dt = 0.016f;

    private Gfx() {}

    public static TextRenderer font() { return MinecraftClient.getInstance().textRenderer; }

    public static int a(int argb) {
        int al = Math.round((argb >>> 24) * alpha);
        return (al << 24) | (argb & 0xFFFFFF);
    }

    public static void rect(DrawContext c, int x, int y, int w, int h, int argb) {
        int col = a(argb);
        if ((col >>> 24) == 0 || w <= 0 || h <= 0) return;
        c.fill(x, y, x + w, y + h, col);
    }

    /** Rectangle with chamfered corners (no overlapping fills, so translucent colours stay even). */
    public static void rrect(DrawContext c, int x, int y, int w, int h, int argb) {
        if (w < 4 || h < 4) { rect(c, x, y, w, h, argb); return; }
        rect(c, x + 1, y, w - 2, 1, argb);
        rect(c, x, y + 1, w, h - 2, argb);
        rect(c, x + 1, y + h - 1, w - 2, 1, argb);
    }

    public static void border(DrawContext c, int x, int y, int w, int h, int argb) {
        rect(c, x, y, w, 1, argb);
        rect(c, x, y + h - 1, w, 1, argb);
        rect(c, x, y + 1, 1, h - 2, argb);
        rect(c, x + w - 1, y + 1, 1, h - 2, argb);
    }

    public static void vgrad(DrawContext c, int x, int y, int w, int h, int top, int bottom) {
        if (w <= 0 || h <= 0) return;
        c.fillGradient(x, y, x + w, y + h, a(top), a(bottom));
    }

    public static void hgrad(DrawContext c, int x, int y, int w, int h, int left, int right) {
        if (w <= 0 || h <= 0) return;
        int step = 2;
        for (int i = 0; i < w; i += step) {
            float t = w <= 1 ? 0f : i / (float) (w - 1);
            rect(c, x + i, y, Math.min(step, w - i), h, Colors.lerpArgb(left, right, t));
        }
    }

    public static void text(DrawContext c, String s, int x, int y, int argb) {
        int col = a(argb);
        if ((col >>> 24) < 10) return;
        c.drawText(font(), s, x, y, col, false);
    }

    public static void centered(DrawContext c, String s, int cx, int y, int argb) {
        text(c, s, cx - width(s) / 2, y, argb);
    }

    public static int width(String s) { return font().getWidth(s); }

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
