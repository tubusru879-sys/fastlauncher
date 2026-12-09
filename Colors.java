package fastlauncher.client.util;

import net.minecraft.util.math.MathHelper;

public final class Colors {
    private Colors() {}

    public static int r(int c) { return (c >> 16) & 255; }
    public static int g(int c) { return (c >> 8) & 255; }
    public static int b(int c) { return c & 255; }
    public static int clamp8(int v) { return v < 0 ? 0 : Math.min(v, 255); }
    public static int pack(int r, int g, int b) { return (clamp8(r) << 16) | (clamp8(g) << 8) | clamp8(b); }

    public static int argb(int rgb, float alpha) {
        return (clamp8(Math.round(alpha * 255f)) << 24) | (rgb & 0xFFFFFF);
    }

    public static int lerp(int a, int b, float t) {
        t = MathHelper.clamp(t, 0f, 1f);
        return pack(Math.round(r(a) + (r(b) - r(a)) * t),
                    Math.round(g(a) + (g(b) - g(a)) * t),
                    Math.round(b(a) + (b(b) - b(a)) * t));
    }

    public static int lerpArgb(int a, int b, float t) {
        t = MathHelper.clamp(t, 0f, 1f);
        int aa = (a >>> 24), ba = (b >>> 24);
        int al = Math.round(aa + (ba - aa) * t);
        return (clamp8(al) << 24) | lerp(a & 0xFFFFFF, b & 0xFFFFFF, t);
    }

    public static int scale(int rgb, float f) {
        return pack(Math.round(r(rgb) * f), Math.round(g(rgb) * f), Math.round(b(rgb) * f));
    }

    public static String hex(int rgb) { return String.format("#%06X", rgb & 0xFFFFFF); }

    public static int hsv(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        float c = v * s;
        float x = c * (1f - Math.abs((h * 6f) % 2f - 1f));
        float m = v - c;
        float r, g, b;
        int sector = (int) (h * 6f);
        switch (sector) {
            case 0 -> { r = c; g = x; b = 0; }
            case 1 -> { r = x; g = c; b = 0; }
            case 2 -> { r = 0; g = c; b = x; }
            case 3 -> { r = 0; g = x; b = c; }
            case 4 -> { r = x; g = 0; b = c; }
            default -> { r = c; g = 0; b = x; }
        }
        return pack(Math.round((r + m) * 255f), Math.round((g + m) * 255f), Math.round((b + m) * 255f));
    }
}
