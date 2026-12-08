package fastlauncher.client.render;

import fastlauncher.client.FastLauncherClient;
import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Recolours the enchantment glint by regenerating the vanilla glint textures at runtime
 * (keeps the original pattern, replaces colour/brightness/shape).
 */
public final class GlintTextures {
    private static final Identifier ITEM = Identifier.ofVanilla("textures/misc/enchanted_glint_item.png");
    private static final Identifier ENTITY = Identifier.ofVanilla("textures/misc/enchanted_glint_entity.png");
    private static volatile boolean dirty;
    private static boolean replaced;

    private GlintTextures() {}

    public static void request() { dirty = true; }

    public static void flush() {
        if (dirty) {
            dirty = false;
            refresh();
        }
    }

    public static void refresh() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null) return;
        TextureManager tm = mc.getTextureManager();
        if (tm == null) return;
        FLConfig.Enchant e = ConfigManager.get().enchant;
        try {
            if (!e.enabled) {
                if (replaced) {
                    tm.registerTexture(ITEM, new ResourceTexture(ITEM));
                    tm.registerTexture(ENTITY, new ResourceTexture(ENTITY));
                    replaced = false;
                }
                return;
            }
            ResourceManager rm = mc.getResourceManager();
            tm.registerTexture(ITEM, build(rm, ITEM, e));
            tm.registerTexture(ENTITY, build(rm, ENTITY, e));
            replaced = true;
        } catch (Exception ex) {
            FastLauncherClient.LOGGER.error("Failed to update glint texture", ex);
        }
    }

    private static float smooth(float a, float b, float x) {
        float t = Math.max(0f, Math.min(1f, (x - a) / (b - a)));
        return t * t * (3f - 2f * t);
    }

    private static NativeImageBackedTexture build(ResourceManager rm, Identifier id, FLConfig.Enchant e) throws Exception {
        BufferedImage src;
        try (InputStream in = rm.getResource(id).orElseThrow().getInputStream()) {
            src = ImageIO.read(in);
        }
        int w = src.getWidth(), h = src.getHeight();
        float[] lum = new float[w * h];
        float max = 0.001f;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int p = src.getRGB(x, y);
                float l = (0.299f * ((p >> 16) & 255) + 0.587f * ((p >> 8) & 255) + 0.114f * (p & 255)) / 255f;
                lum[y * w + x] = l;
                if (l > max) max = l;
            }
        }
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int base = e.color & 0xFFFFFF;
        float inv = 1f / Math.max(0.2f, e.intensity);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float l = lum[y * w + x] / max;
                l = switch (e.effect) {
                    case SOFT -> (float) Math.pow(l, 1.6);
                    case SHARP -> smooth(0.35f, 0.65f, l);
                    case INVERTED -> 1f - l;
                    default -> l;
                };
                l = (float) Math.pow(Math.max(0f, l), inv);
                int rgb = e.effect == FLConfig.GlintEffect.RAINBOW
                        ? Colors.hsv((x + y) / (float) (w + h) * 2f, 0.75f, 1f) : base;
                int a = (src.getRGB(x, y) >>> 24);
                float k = l * e.brightness;
                int r = Colors.clamp8(Math.round(Colors.r(rgb) * k));
                int g = Colors.clamp8(Math.round(Colors.g(rgb) * k));
                int b = Colors.clamp8(Math.round(Colors.b(rgb) * k));
                out.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(out, "png", bos);
        NativeImage ni = NativeImage.read(new ByteArrayInputStream(bos.toByteArray()));
        NativeImageBackedTexture tex = new NativeImageBackedTexture(ni);
        tex.setFilter(true, false);
        return tex;
    }
}
