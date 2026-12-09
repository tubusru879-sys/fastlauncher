package fastlauncher.client.gui;

import fastlauncher.client.FastLauncherClient;
import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.config.FogMath;
import fastlauncher.client.config.Presets;
import fastlauncher.client.config.ProfileManager;
import fastlauncher.client.gui.Widgets.*;
import fastlauncher.client.hooks.HookStatus;
import fastlauncher.client.hud.HudEditorScreen;
import fastlauncher.client.render.GlintTextures;
import fastlauncher.client.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;

public final class TabBuilders {
    private TabBuilders() {}

    private static FLConfig c() { return ConfigManager.get(); }
    private static final Function<Float, String> PCT = v -> Math.round(v * 100f) + "%";
    private static final Function<Float, String> X2 = v -> String.format(Locale.ROOT, "%.2fx", v);
    private static final Runnable GLINT = GlintTextures::request;
    private static String t(String en) { return Lang.t(en); }

    private static String pretty(Enum<?> e) {
        String n = e.name();
        return n.charAt(0) + n.substring(1).toLowerCase(Locale.ROOT);
    }

    public static List<UiWidget> build(FLScreen.Tab tab, FLScreen s) {
        List<UiWidget> l = new ArrayList<>();
        switch (tab) {
            case VISUALS -> visuals(l, s);
            case SKY -> sky(l);
            case FOG -> fog(l);
            case ENCHANTMENTS -> enchant(l);
            case PARTICLES -> particles(l);
            case WEAPON -> weapon(l);
            case INTERFACE -> iface(l, s);
            case PROFILES -> profiles(l, s);
            case SETTINGS -> settings(l, s);
        }
        return l;
    }

    // ------------------------------------------------------------------ helpers

    private static void presetButtons(List<UiWidget> l, FLScreen s) {
        for (String name : Presets.ALL.keySet()) {
            l.add(new Button(name, () -> {
                Presets.apply(name, c());
                GlintTextures.request();
                ConfigManager.markDirty();
                s.status(t("Preset applied: ") + name);
                s.rebuild();
            }).primary());
        }
    }

    private static void resetButton(List<UiWidget> l, FLScreen s) {
        Button b = new Button(t("Reset ALL settings to default"), () -> {
            ConfigManager.resetAll();
            s.status(t("All settings reset"));
            s.rebuild();
        }).danger();
        b.span = 2;
        l.add(b);
    }

    // ------------------------------------------------------------------ VISUALS

    private static void visuals(List<UiWidget> l, FLScreen s) {
        l.add(new Header(t("Quick toggles")));
        l.add(new Toggle(t("Custom sky"), () -> c().sky.enabled, v -> c().sky.enabled = v));
        l.add(new Cycle<>(t("Fog"), () -> c().fog.mode, v -> c().fog.mode = v, TabBuilders::pretty,
                FLConfig.FogMode.values()));
        l.add(new Toggle(t("Custom enchant glow"), () -> c().enchant.enabled, v -> { c().enchant.enabled = v; GlintTextures.request(); }));
        l.add(new Toggle(t("Custom particles"), () -> c().particles.enabled, v -> c().particles.enabled = v));
        l.add(new Toggle(t("Potion particles"), () -> c().particles.potionOverride, v -> c().particles.potionOverride = v));
        l.add(new Toggle(t("Vanilla screen tint"), () -> c().ui.tintScreens, v -> c().ui.tintScreens = v));
        l.add(new Header(t("FASTVISUALS presets")));
        presetButtons(l, s);
        l.add(new Header(t("Reset")));
        resetButton(l, s);
    }

    // ------------------------------------------------------------------ SKY

    private static final int[][] STARS = {{8, 6}, {20, 14}, {33, 4}, {45, 18}, {57, 9}, {12, 26}, {39, 30}, {62, 24}, {25, 36}, {50, 38}, {5, 40}, {68, 34}, {30, 20}, {15, 10}};

    private static void skyPreview(DrawContext ctx, int x, int y, int w, int h) {
        FLConfig.Sky s = c().sky;
        boolean on = s.enabled;
        int gw = (w - 32) / 3, gy = y + 8, gh = h - 24;
        String[] names = {"DAY", "SUNSET", "NIGHT"};
        for (int i = 0; i < 3; i++) {
            int gx = x + 8 + i * (gw + 8);
            int top, hor;
            if (!on) {
                top = new int[]{0x78A7FF, 0x3C5A9A, 0x05060F}[i];
                hor = new int[]{0xC0D8FF, 0xFF8A5C, 0x0B0E24}[i];
            } else if (i == 0) {
                top = s.dayColor; hor = s.gradient ? s.dayHorizon : s.dayColor;
            } else if (i == 2) {
                top = s.nightColor; hor = s.gradient ? s.nightHorizon : s.nightColor;
            } else {
                top = Colors.lerp(s.dayColor, s.nightColor, 0.5f);
                hor = s.gradient ? Colors.lerp(s.dayHorizon, s.nightHorizon, 0.5f) : top;
            }
            Gfx.vgrad(ctx, gx, gy, gw, gh, 0xFF000000 | top, 0xFF000000 | hor);
            if (i == 1) {
                int tw = on && s.twilight ? s.sunsetColor : 0xFF8A5C;
                Gfx.vgrad(ctx, gx, gy + (int) (gh * 0.5f), gw, gh - (int) (gh * 0.5f), Colors.argb(tw, 0f), Colors.argb(tw, 0.8f));
            }
            boolean stars = i == 2 || (on && s.starsOverride && s.starsAlways);
            if (stars) {
                float b = on && s.starsOverride ? s.starBrightness : 1f;
                for (int[] st : STARS) {
                    Gfx.rect(ctx, gx + st[0] * (gw - 2) / 72, gy + st[1] * (gh - 12) / 44, 1, 1, Colors.argb(0xFFFFFF, b));
                }
            }
            Gfx.rect(ctx, gx, gy + gh - 8, gw, 8, 0xFF0B0D12);
            Gfx.rect(ctx, gx + gw / 5, gy + gh - 12, gw / 6, 4, 0xFF0B0D12);
            Gfx.rect(ctx, gx + gw * 3 / 5, gy + gh - 14, gw / 5, 6, 0xFF0B0D12);
            Gfx.border(ctx, gx, gy, gw, gh, Theme.BORDER);
            Gfx.centered(ctx, names[i], gx + gw / 2, gy + gh + 3, Theme.textDim());
        }
        if (!on) Gfx.text(ctx, t("Override OFF: showing vanilla-like preview"), x + 10, y + 1, Theme.textDim());
    }

    private static void sky(List<UiWidget> l) {
        l.add(new Header(t("Sky")));
        l.add(new Toggle(t("Override sky"), () -> c().sky.enabled, v -> c().sky.enabled = v));
        l.add(new Toggle(t("Gradient sky"), () -> c().sky.gradient, v -> c().sky.gradient = v));
        l.add(new Custom(76, TabBuilders::skyPreview));
        l.add(new ColorPicker(t("Day sky (zenith)"), () -> c().sky.dayColor, v -> c().sky.dayColor = v, null));
        l.add(new ColorPicker(t("Night sky (zenith)"), () -> c().sky.nightColor, v -> c().sky.nightColor = v, null));
        l.add(new ColorPicker(t("Day horizon (gradient)"), () -> c().sky.dayHorizon, v -> c().sky.dayHorizon = v, null));
        l.add(new ColorPicker(t("Night horizon (gradient)"), () -> c().sky.nightHorizon, v -> c().sky.nightHorizon = v, null));
        l.add(new Header(t("Sunset / sunrise")));
        l.add(new Toggle(t("Custom twilight colours"), () -> c().sky.twilight, v -> c().sky.twilight = v));
        l.add(new ColorPicker(t("Sunset colour"), () -> c().sky.sunsetColor, v -> c().sky.sunsetColor = v, null));
        l.add(new ColorPicker(t("Sunrise colour"), () -> c().sky.sunriseColor, v -> c().sky.sunriseColor = v, null));
        l.add(new Header(t("Stars")));
        l.add(new Toggle(t("Override stars"), () -> c().sky.starsOverride, v -> c().sky.starsOverride = v));
        l.add(new Toggle(t("Stars visible all day"), () -> c().sky.starsAlways, v -> c().sky.starsAlways = v));
        Slider st = new Slider(t("Star brightness"), 0f, 1f, () -> c().sky.starBrightness, v -> c().sky.starBrightness = v, PCT);
        st.span = 2;
        l.add(st);
    }

    // ------------------------------------------------------------------ FOG

    private static void fogPreview(DrawContext ctx, int x, int y, int w, int h) {
        FLConfig.Fog f = c().fog;
        int gx = x + 8, gy = y + 8, gw = w - 16, gh = h - 24;
        Gfx.vgrad(ctx, gx, gy, gw, gh, 0xFF2A4A86, 0xFF86B8F0);
        int[] hs = {14, 22, 11, 26, 16, 30, 13, 20};
        for (int i = 0; i < hs.length; i++) {
            int bw = gw / hs.length;
            Gfx.rect(ctx, gx + i * bw, gy + gh - hs[i] * gh / 40, bw + 1, hs[i] * gh / 40, 0xFF121A24);
        }
        if (f.mode != FLConfig.FogMode.OFF) {
            float[] r = f.mode == FLConfig.FogMode.CUSTOM ? FogMath.range(1f, f) : new float[]{0.85f, 1f};
            int col = f.mode == FLConfig.FogMode.CUSTOM && f.useCustomColor ? f.color : 0xB8D0FF;
            float op = f.mode == FLConfig.FogMode.CUSTOM ? f.opacity : 1f;
            for (int i = 0; i < gw; i += 2) {
                float t = i / (float) gw;
                float a = Math.max(0f, Math.min(1f, (t - r[0]) / Math.max(0.001f, r[1] - r[0]))) * op;
                Gfx.rect(ctx, gx + i, gy, 2, gh, Colors.argb(col, a));
            }
        } else {
            Gfx.text(ctx, "FOG OFF", gx + gw / 2 - 18, gy + 4, 0xFFFFFFFF);
        }
        Gfx.border(ctx, gx, gy, gw, gh, Theme.BORDER);
        Gfx.text(ctx, "near", gx, gy + gh + 3, Theme.textDim());
        Gfx.text(ctx, "far", gx + gw - Gfx.width("far"), gy + gh + 3, Theme.textDim());
    }

    private static void fog(List<UiWidget> l) {
        l.add(new Header(t("Fog")));
        Cycle<FLConfig.FogMode> mode = new Cycle<>(t("Fog mode"), () -> c().fog.mode, v -> c().fog.mode = v,
                TabBuilders::pretty, FLConfig.FogMode.values());
        l.add(mode);
        l.add(new Toggle(t("Custom fog colour"), () -> c().fog.useCustomColor, v -> c().fog.useCustomColor = v));
        l.add(new Custom(70, TabBuilders::fogPreview));
        l.add(new ColorPicker(t("Fog colour"), () -> c().fog.color, v -> c().fog.color = v, null));
        l.add(new Slider(t("Density"), 0f, 1f, () -> c().fog.density, v -> c().fog.density = v, PCT));
        l.add(new Slider(t("Distance"), 0.1f, 2f, () -> c().fog.distance, v -> c().fog.distance = v, X2));
        l.add(new Slider(t("Opacity"), 0f, 1f, () -> c().fog.opacity, v -> c().fog.opacity = v, PCT));
        l.add(new Slider(t("Transition smoothness"), 0f, 1f, () -> c().fog.smoothness, v -> c().fog.smoothness = v, PCT));
        l.add(new Label(t("Density/distance/smoothness apply in Custom mode (terrain fog). Underwater, lava and blindness stay vanilla.")));
    }

    // ------------------------------------------------------------------ ENCHANTMENTS

    private static void glintPreview(DrawContext ctx, int x, int y, int w, int h) {
        FLConfig.Enchant e = c().enchant;
        int gx = x + 8, gy = y + 8, gw = w - 16, gh = h - 16;
        Gfx.rect(ctx, gx, gy, gw, gh, 0xFF0C0E14);
        float t = (System.currentTimeMillis() % 2200L) / 2200f;
        for (int i = 0; i < gw; i += 2) {
            float p = i / (float) gw;
            float d = Math.abs(p - t);
            d = Math.min(d, 1f - d);
            float l = (float) Math.pow(Math.max(0f, 1f - d * 5f), 1.0 / Math.max(0.2f, e.intensity));
            if (e.effect == FLConfig.GlintEffect.INVERTED) l = 1f - l;
            if (e.effect == FLConfig.GlintEffect.SOFT) l = l * l;
            if (e.effect == FLConfig.GlintEffect.SHARP) l = l > 0.5f ? 1f : 0f;
            int rgb = e.effect == FLConfig.GlintEffect.RAINBOW ? Colors.hsv(p * 1.5f, 0.75f, 1f) : e.color;
            Gfx.rect(ctx, gx + i, gy, 2, gh, Colors.argb(rgb, Math.min(1f, l * e.brightness)));
        }
        Gfx.border(ctx, gx, gy, gw, gh, Theme.BORDER);
        if (!e.enabled) Gfx.text(ctx, t("Override OFF"), gx + 6, gy + gh / 2 - 4, Theme.textDim());
    }

    private static void enchant(List<UiWidget> l) {
        l.add(new Header(t("Enchantment glow")));
        l.add(new Toggle(t("Override glow"), () -> c().enchant.enabled, v -> { c().enchant.enabled = v; GlintTextures.request(); }));
        l.add(new Cycle<>(t("Visual effect"), () -> c().enchant.effect, v -> { c().enchant.effect = v; GlintTextures.request(); },
                TabBuilders::pretty, FLConfig.GlintEffect.values()));
        l.add(new Custom(42, TabBuilders::glintPreview));
        int[] cols = {0x3FE0FF, 0x9B5CFF, 0xFF4D4D, 0x3DDC84, 0xFFFFFF};
        String[] names = {t("Cyan"), t("Purple"), t("Red"), t("Green"), t("White")};
        Button[] bs = new Button[5];
        for (int i = 0; i < 5; i++) {
            final int col = cols[i];
            bs[i] = new Button(names[i], () -> { c().enchant.color = col; c().enchant.enabled = true; GlintTextures.request(); }).tint(col);
        }
        l.add(new ButtonRow(new float[]{1, 1, 1, 1, 1}, bs));
        l.add(new ColorPicker(t("Custom glow colour"), () -> c().enchant.color, v -> c().enchant.color = v, GLINT));
        l.add(new Slider(t("Brightness"), 0.2f, 2f, () -> c().enchant.brightness, v -> { c().enchant.brightness = v; GlintTextures.request(); }, X2));
        l.add(new Slider(t("Glow intensity"), 0.2f, 2.5f, () -> c().enchant.intensity, v -> { c().enchant.intensity = v; GlintTextures.request(); }, X2));
        l.add(new Label(t("Enchant an item (or hold one) to see the new glow on items and armor.")));
    }

    // ------------------------------------------------------------------ PARTICLES

    private static void spawnTest() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        Random r = new Random();
        Vec3d base = mc.player.getEyePos().add(mc.player.getRotationVec(1f).multiply(2.5));
        for (int i = 0; i < 40; i++) {
            mc.world.addParticle(ParticleTypes.END_ROD, base.x + r.nextGaussian() * 0.5, base.y + r.nextGaussian() * 0.4,
                    base.z + r.nextGaussian() * 0.5, r.nextGaussian() * 0.03, 0.02 + r.nextDouble() * 0.04, r.nextGaussian() * 0.03);
        }
        for (int i = 0; i < 25; i++) {
            mc.world.addParticle(ParticleTypes.WITCH, base.x + r.nextGaussian() * 0.5, base.y + r.nextGaussian() * 0.4,
                    base.z + r.nextGaussian() * 0.5, 0.0, 0.05, 0.0);
        }
    }

    private static void particles(List<UiWidget> l) {
        l.add(new Header(t("Particles")));
        l.add(new Toggle(t("Custom particles"), () -> c().particles.enabled, v -> c().particles.enabled = v));
        l.add(new Cycle<>(t("Colour effect"), () -> c().particles.mode, v -> c().particles.mode = v, TabBuilders::pretty,
                FLConfig.ColorMode.values()));
        l.add(new ColorPicker(t("Particle colour (A)"), () -> c().particles.colorA, v -> c().particles.colorA = v, null));
        l.add(new ColorPicker(t("Gradient end colour (B)"), () -> c().particles.colorB, v -> c().particles.colorB = v, null));
        l.add(new Slider(t("Size"), 0.2f, 3f, () -> c().particles.size, v -> c().particles.size = v, X2));
        l.add(new Slider(t("Brightness"), 0.2f, 2f, () -> c().particles.brightness, v -> c().particles.brightness = v, X2));
        Slider amt = new Slider(t("Amount shown"), 0f, 1f, () -> c().particles.amount, v -> c().particles.amount = v, PCT);
        amt.span = 2;
        l.add(amt);
        l.add(new Header(t("Potion particles")));
        l.add(new Toggle(t("Override potion particles"), () -> c().particles.potionOverride, v -> c().particles.potionOverride = v));
        l.add(new Cycle<>(t("Potion colour effect"), () -> c().particles.potionMode, v -> c().particles.potionMode = v,
                TabBuilders::pretty, FLConfig.ColorMode.SOLID, FLConfig.ColorMode.RAINBOW));
        l.add(new ColorPicker(t("Potion particle colour"), () -> c().particles.potionColor, v -> c().particles.potionColor = v, null));
        l.add(new Slider(t("Potion size"), 0.2f, 3f, () -> c().particles.potionSize, v -> c().particles.potionSize = v, X2));
        l.add(new Slider(t("Potion amount"), 0f, 1f, () -> c().particles.potionAmount, v -> c().particles.potionAmount = v, PCT));
        Button test = new Button(t("Spawn test particles in front of me"), TabBuilders::spawnTest).primary();
        test.span = 2;
        l.add(test);
    }

    // ------------------------------------------------------------------ WEAPON

    private static void weaponPreview(DrawContext ctx, int x, int y, int w, int h) {
        FLConfig.Weapon wc = c().weapon;
        int gx = x + 8, gy = y + h / 2 - 2, gw = w - 16;
        Gfx.rect(ctx, gx, gy, gw, 4, 0xFF2A2F42);
        if (wc.trail) {
            float tt = (System.currentTimeMillis() % 1400L) / 1400f;
            for (int i = 0; i < gw; i += 2) {
                float p = i / (float) gw;
                float d = Math.abs(p - tt);
                d = Math.min(d, 1f - d);
                float lum = Math.max(0f, 1f - d * 4f);
                int rgb = switch (wc.trailMode) {
                    case SOLID -> wc.trailColorA;
                    case RAINBOW -> Colors.hsv(p, 0.8f, 1f);
                    case GRADIENT -> Colors.lerp(wc.trailColorA, wc.trailColorB, p);
                };
                Gfx.rect(ctx, gx + i, gy - 3, 2, 10, Colors.argb(rgb, lum * wc.trailAmount));
            }
        }
        Gfx.centered(ctx, wc.forceGlow ? "GLOW ON" : "GLOW OFF", x + w / 2, gy - 16, wc.forceGlow ? Theme.accent() : Theme.textDim());
    }

    private static void weapon(List<UiWidget> l) {
        l.add(new Header(t("Weapon in hand")));
        l.add(new Toggle(t("Force glow on sword"), () -> c().weapon.forceGlow, v -> c().weapon.forceGlow = v));
        l.add(new Label(t("Uses the colour and effect from the Enchantments tab.")));
        l.add(new Custom(46, TabBuilders::weaponPreview));
        l.add(new Header(t("Swing trail")));
        l.add(new Toggle(t("Trail on sword swing"), () -> c().weapon.trail, v -> c().weapon.trail = v));
        l.add(new Cycle<>(t("Trail colour effect"), () -> c().weapon.trailMode, v -> c().weapon.trailMode = v, TabBuilders::pretty,
                FLConfig.ColorMode.values()));
        l.add(new ColorPicker(t("Trail colour (A)"), () -> c().weapon.trailColorA, v -> c().weapon.trailColorA = v, null));
        l.add(new ColorPicker(t("Trail gradient end (B)"), () -> c().weapon.trailColorB, v -> c().weapon.trailColorB = v, null));
        Slider dens = new Slider(t("Trail density"), 0f, 1f, () -> c().weapon.trailAmount, v -> c().weapon.trailAmount = v, PCT);
        dens.span = 2;
        l.add(dens);
        l.add(new Label(t("Only swords and axes leave a trail. Swing your weapon to test.")));
    }

    // ------------------------------------------------------------------ INTERFACE

    private static void iface(List<UiWidget> l, FLScreen s) {
        l.add(new Header(t("Menu look")));
        l.add(new ColorPicker(t("Accent colour"), () -> c().ui.accent, v -> c().ui.accent = v, null));
        l.add(new ColorPicker(t("Secondary accent"), () -> c().ui.accent2, v -> c().ui.accent2 = v, null));
        l.add(new ColorPicker(t("Text colour"), () -> c().ui.textColor, v -> c().ui.textColor = v, null));
        l.add(new Slider(t("Menu opacity"), 0.3f, 1f, () -> c().ui.menuOpacity, v -> c().ui.menuOpacity = v, PCT));
        l.add(new Slider(t("Menu scale"), 0.6f, 1.6f, () -> c().ui.menuScale, v -> c().ui.menuScale = v, X2));
        l.add(new Cycle<>(t("Language"), () -> c().ui.language, v -> { c().ui.language = v; Lang.override = Lang.Language.valueOf(v); },
                v -> switch (v) { case "RU" -> "Русский"; case "EN" -> "English"; default -> "Auto"; },
                "AUTO", "EN", "RU"));
        Toggle anim = new Toggle(t("Animations"), () -> c().ui.animations, v -> c().ui.animations = v);
        l.add(anim);
        l.add(new Header(t("Vanilla screens tint")));
        l.add(new Toggle(t("Tint Minecraft menus"), () -> c().ui.tintScreens, v -> c().ui.tintScreens = v));
        l.add(new Slider(t("Tint strength"), 0f, 0.8f, () -> c().ui.tintAlpha, v -> c().ui.tintAlpha = v, PCT));
        l.add(new ColorPicker(t("Tint colour"), () -> c().ui.tintColor, v -> c().ui.tintColor = v, null));
        l.add(new Header(t("HUD elements")));
        l.add(new Toggle(t("FPS counter"), () -> c().ui.fps.enabled, v -> c().ui.fps.enabled = v));
        l.add(new Toggle(t("Coordinates"), () -> c().ui.coords.enabled, v -> c().ui.coords.enabled = v));
        l.add(new Toggle(t("Watermark"), () -> c().ui.watermark.enabled, v -> c().ui.watermark.enabled = v));
        l.add(new Toggle(t("Show distance on player nametags"), () -> c().ui.playerTags, v -> c().ui.playerTags = v));
        Label tip = new Label(t("Only adds a number to nametags the game already shows you - no new visibility."));
        l.add(tip);
        l.add(new Button(t("Move HUD elements..."), () -> MinecraftClient.getInstance().setScreen(new HudEditorScreen(s))).primary());
        Button reset = new Button(t("Reset HUD positions"), () -> {
            c().ui.fps.x = 6; c().ui.fps.y = 6;
            c().ui.coords.x = 6; c().ui.coords.y = 24;
            c().ui.watermark.x = 6; c().ui.watermark.y = 42;
            s.status(t("HUD positions reset"));
        });
        l.add(reset);
    }

    // ------------------------------------------------------------------ PROFILES

    private static void profiles(List<UiWidget> l, FLScreen s) {
        MinecraftClient mc = MinecraftClient.getInstance();
        l.add(new Header(t("Save current settings")));
        TextInput name = new TextInput(t("Profile name..."), 32);
        name.text = s.profileDraft;
        name.onChange = txt -> s.profileDraft = txt;
        name.filter = ch -> Character.isLetterOrDigit(ch) || ch == ' ' || ch == '-' || ch == '_';
        name.span = 1;
        l.add(name);
        l.add(new Button(t("Save as profile"), () -> {
            if (ProfileManager.save(s.profileDraft)) {
                s.status(t("Saved profile: ") + ProfileManager.cleanName(s.profileDraft));
                s.profileDraft = "";
                s.rebuild();
            } else {
                s.status(t("Enter a valid profile name first"));
            }
        }).primary());

        l.add(new Header(t("Your profiles")));
        List<String> names = ProfileManager.list();
        if (names.isEmpty()) l.add(new Label(t("No saved profiles yet.")));
        for (String n : names) {
            l.add(new ButtonRow(new float[]{3f, 1.2f, 1.3f, 1.2f},
                    new Button(n, null),
                    new Button(t("Load"), () -> {
                        s.status(ProfileManager.load(n) ? t("Loaded: ") + n : t("Could not load ") + n);
                        s.rebuild();
                    }).primary(),
                    new Button(t("Export"), () -> {
                        String code = ProfileManager.export(n);
                        if (code != null) { mc.keyboard.setClipboard(code); s.status(t("Copied '") + n + t("' to clipboard")); }
                        else s.status(t("Export failed"));
                    }),
                    new Button(t("Delete"), () -> {
                        ProfileManager.delete(n);
                        s.status(t("Deleted: ") + n);
                        s.rebuild();
                    }).danger()));
        }

        l.add(new Header(t("Import / export")));
        l.add(new Button(t("Export current to clipboard"), () -> {
            mc.keyboard.setClipboard(ProfileManager.exportCurrent());
            s.status(t("Current settings copied to clipboard"));
        }));
        l.add(new Button(t("Import from clipboard"), () -> {
            String imported = ProfileManager.importFrom(mc.keyboard.getClipboard());
            s.status(imported != null ? t("Imported as: ") + imported : t("Clipboard does not contain a valid profile"));
            s.rebuild();
        }));

        l.add(new Header(t("FASTVISUALS presets")));
        presetButtons(l, s);
        l.add(new Header(t("Reset")));
        resetButton(l, s);
    }

    // ------------------------------------------------------------------ SETTINGS

    private static void settings(List<UiWidget> l, FLScreen s) {
        l.add(new Header(t("Controls")));
        Button key = new Button(() -> s.capturingKey ? t("Press a key... (ESC cancels)")
                : t("Menu key: ") + FastLauncherClient.OPEN_KEY.getBoundKeyLocalizedText().getString() + t("  (click to change)"),
                () -> s.capturingKey = true).primary();
        key.span = 2;
        l.add(key);
        l.add(new Header(t("Config")));
        l.add(new Button(t("Save config now"), () -> { ConfigManager.saveNow(); s.status(t("Config saved")); }));
        l.add(new Button(t("Open config folder"), () -> Util.getOperatingSystem().open(ConfigManager.baseDir())));
        Label path = new Label(() -> t("File: ") + ConfigManager.file(), Theme::textDim);
        l.add(path);
        resetButton(l, s);
        l.add(new Header(t("Render hook diagnostics")));
        String[][] hooks = {
                {"sky", "Sky colour (ClientWorld.getSkyColor)"},
                {"stars", "Star brightness (ClientWorld.getStarBrightness)"},
                {"twilight", "Sunset/sunrise (DimensionEffects)"},
                {"fogcolor", "Horizon / fog colour (BackgroundRenderer)"},
                {"fog", "Fog range (BackgroundRenderer.applyFog)"},
                {"particles", "Particles (ParticleManager.addParticle)"},
                {"weaponglow", "Weapon glow (ItemStack.hasGlint)"},
                {"weapontrail", "Swing trail (client tick)"},
                {"playertags", "Player tags (EntityRenderer.renderLabelIfPresent)"}
        };
        for (String[] h : hooks) {
            l.add(new Label(() -> (HookStatus.isActive(h[0]) ? "[ACTIVE]  " : "[waiting] ") + h[1],
                    () -> HookStatus.isActive(h[0]) ? Theme.GREEN : Theme.textDim()));
        }
        l.add(new Label(t("Hooks turn ACTIVE once the game calls them (join a world; spawn particles). A hook that stays")));
        l.add(new Label(t("[waiting] in a world means that Minecraft method was renamed: send me latest.log.")));
    }
}
