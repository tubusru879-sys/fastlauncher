package fastlauncher.client.gui;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class Widgets {
    private Widgets() {}

    // ---------------------------------------------------------------- Header / Label

    public static class Header extends UiWidget {
        private final String text;
        public Header(String text) { this.text = text; this.h = 20; this.span = 2; }
        @Override public void render(DrawContext c, int mx, int my) {
            Gfx.text(c, text.toUpperCase(), x + 2, y + 4, Theme.accent());
            Gfx.hgrad(c, x, y + h - 3, w, 1, Theme.accent(), 0x00000000 | (Theme.accent2() & 0xFFFFFF));
        }
    }

    public static class Label extends UiWidget {
        private final Supplier<String> text;
        private final IntSupplier color;
        public Label(Supplier<String> text, IntSupplier color) { this.text = text; this.color = color; this.h = 12; this.span = 2; }
        public Label(String text) { this(() -> text, Theme::textDim); }
        @Override public void render(DrawContext c, int mx, int my) { Gfx.text(c, text.get(), x + 2, y + 2, color.getAsInt()); }
    }

    // ---------------------------------------------------------------- Toggle

    public static class Toggle extends UiWidget {
        private final String label;
        private final BooleanSupplier get;
        private final Consumer<Boolean> set;
        private float anim = -1f;

        public Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
            this.label = label; this.get = get; this.set = set; this.h = 20;
        }

        @Override public void render(DrawContext c, int mx, int my) {
            float target = get.getAsBoolean() ? 1f : 0f;
            if (anim < 0f || !Theme.ui().animations) anim = target;
            else anim += (target - anim) * Math.min(1f, Gfx.dt * 16f);
            Gfx.rrect(c, x, y, w, h, hit(mx, my) ? Theme.PANEL_HOVER : Theme.PANEL2);
            Gfx.text(c, label, x + 8, y + 6, Theme.text());
            int sx = x + w - 34, sy = y + 4;
            Gfx.rrect(c, sx, sy, 26, 12, Colors.lerpArgb(0xFF3A4058, Theme.accent(), anim));
            Gfx.rect(c, sx + 2 + Math.round(anim * 14), sy + 2, 8, 8, 0xFFFFFFFF);
        }

        @Override public boolean mouseClicked(double mx, double my, int button) {
            if (!hit(mx, my) || button != 0) return false;
            set.accept(!get.getAsBoolean());
            return true;
        }
    }

    // ---------------------------------------------------------------- Slider

    public static class Slider extends UiWidget {
        private final String label;
        private final float min, max;
        private final Supplier<Float> get;
        private final Consumer<Float> set;
        private final Function<Float, String> fmt;
        private boolean drag;

        public Slider(String label, float min, float max, Supplier<Float> get, Consumer<Float> set, Function<Float, String> fmt) {
            this.label = label; this.min = min; this.max = max; this.get = get; this.set = set; this.fmt = fmt; this.h = 28;
        }

        @Override public void render(DrawContext c, int mx, int my) {
            float v = get.get();
            float t = Math.max(0f, Math.min(1f, (v - min) / (max - min)));
            Gfx.rrect(c, x, y, w, h, hit(mx, my) || drag ? Theme.PANEL_HOVER : Theme.PANEL2);
            Gfx.text(c, label, x + 8, y + 5, Theme.text());
            String val = fmt.apply(v);
            Gfx.text(c, val, x + w - 8 - Gfx.width(val), y + 5, Theme.textDim());
            int tx = x + 8, tw = w - 16, ty = y + h - 9;
            Gfx.rect(c, tx, ty, tw, 4, 0xFF2A2F42);
            Gfx.hgrad(c, tx, ty, Math.round(tw * t), 4, Theme.accent(), Colors.lerpArgb(Theme.accent(), Theme.accent2(), t));
            Gfx.rect(c, tx + Math.round((tw - 4) * t), ty - 3, 4, 10, 0xFFFFFFFF);
        }

        private void setFromMouse(double mx) {
            float t = (float) ((mx - (x + 8)) / (double) (w - 16));
            t = Math.max(0f, Math.min(1f, t));
            set.accept(min + t * (max - min));
        }

        @Override public boolean mouseClicked(double mx, double my, int button) {
            if (!hit(mx, my) || button != 0) return false;
            drag = true;
            setFromMouse(mx);
            return true;
        }
        @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
            if (!drag) return false;
            setFromMouse(mx);
            return true;
        }
        @Override public boolean mouseReleased(double mx, double my, int button) {
            boolean was = drag;
            drag = false;
            return was;
        }
    }

    // ---------------------------------------------------------------- Cycle

    public static class Cycle<T> extends UiWidget {
        private final String label;
        private final List<T> values;
        private final Supplier<T> get;
        private final Consumer<T> set;
        private final Function<T, String> name;

        @SafeVarargs
        public Cycle(String label, Supplier<T> get, Consumer<T> set, Function<T, String> name, T... values) {
            this.label = label; this.get = get; this.set = set; this.name = name; this.values = Arrays.asList(values); this.h = 20;
        }

        @Override public void render(DrawContext c, int mx, int my) {
            Gfx.rrect(c, x, y, w, h, hit(mx, my) ? Theme.PANEL_HOVER : Theme.PANEL2);
            Gfx.text(c, label, x + 8, y + 6, Theme.text());
            String v = "< " + name.apply(get.get()) + " >";
            Gfx.text(c, v, x + w - 8 - Gfx.width(v), y + 6, Theme.accent2());
        }

        @Override public boolean mouseClicked(double mx, double my, int button) {
            if (!hit(mx, my) || (button != 0 && button != 1)) return false;
            int n = values.size();
            int i = Math.max(0, values.indexOf(get.get()));
            i = (i + (button == 1 ? -1 : 1) + n) % n;
            set.accept(values.get(i));
            return true;
        }
    }

    // ---------------------------------------------------------------- Button

    public static class Button extends UiWidget {
        private final Supplier<String> label;
        private final Runnable action;
        private boolean primary, danger;
        private int tint = -1;

        public Button(String label, Runnable action) { this(() -> label, action); }
        public Button(Supplier<String> label, Runnable action) { this.label = label; this.action = action; this.h = 20; }

        public Button primary() { primary = true; return this; }
        public Button danger() { danger = true; return this; }
        public Button tint(int rgb) { tint = rgb & 0xFFFFFF; return this; }

        @Override public void render(DrawContext c, int mx, int my) {
            boolean hov = hit(mx, my);
            int textCol = Theme.text();
            if (primary) {
                Gfx.rrect(c, x, y, w, h, 0xFF000000);
                Gfx.hgrad(c, x + 1, y + 1, w - 2, h - 2,
                        Colors.argb(Theme.accent() & 0xFFFFFF, hov ? 1f : 0.8f), Colors.argb(Theme.accent2() & 0xFFFFFF, hov ? 1f : 0.8f));
            } else if (tint >= 0) {
                Gfx.rrect(c, x, y, w, h, Colors.argb(tint, hov ? 0.45f : 0.28f));
                Gfx.border(c, x, y, w, h, Colors.argb(tint, 0.9f));
            } else if (danger) {
                Gfx.rrect(c, x, y, w, h, hov ? 0xFF3A1C24 : Theme.PANEL2);
                Gfx.border(c, x, y, w, h, Theme.RED);
                textCol = 0xFFFF8A8F;
            } else {
                Gfx.rrect(c, x, y, w, h, hov ? Theme.PANEL_HOVER : Theme.PANEL2);
                if (hov) Gfx.border(c, x, y, w, h, Theme.accent());
            }
            Gfx.centered(c, label.get(), x + w / 2, y + (h - 8) / 2, textCol);
        }

        @Override public boolean mouseClicked(double mx, double my, int button) {
            if (!hit(mx, my) || button != 0) return false;
            if (action != null) action.run();
            return true;
        }
    }

    public static class ButtonRow extends UiWidget {
        private final Button[] buttons;
        private final float[] weights;

        public ButtonRow(float[] weights, Button... buttons) {
            this.weights = weights; this.buttons = buttons; this.h = 20; this.span = 2;
        }

        private void layout() {
            int gap = 4, n = buttons.length;
            float total = 0;
            for (float f : weights) total += f;
            int cx = x;
            for (int i = 0; i < n; i++) {
                int bw = i == n - 1 ? x + w - cx : Math.round((w - gap * (n - 1)) * weights[i] / total);
                buttons[i].x = cx; buttons[i].y = y; buttons[i].w = bw; buttons[i].h = h;
                cx += bw + gap;
            }
        }

        @Override public void render(DrawContext c, int mx, int my) {
            layout();
            for (Button b : buttons) b.render(c, mx, my);
        }

        @Override public boolean mouseClicked(double mx, double my, int button) {
            layout();
            for (Button b : buttons) if (b.mouseClicked(mx, my, button)) return true;
            return false;
        }
    }

    // ---------------------------------------------------------------- Text input

    public static class TextInput extends UiWidget {
        public String text = "";
        public boolean focused;
        public Predicate<Character> filter = ch -> ch >= 32 && ch != 127;
        public Consumer<String> onChange;
        public Runnable onSubmit;
        private final String placeholder;
        private final int maxLen;

        public TextInput(String placeholder, int maxLen) { this.placeholder = placeholder; this.maxLen = maxLen; this.h = 18; }

        private void changed() { if (onChange != null) onChange.accept(text); }

        @Override public void render(DrawContext c, int mx, int my) {
            Gfx.rrect(c, x, y, w, h, 0xFF10121A);
            Gfx.border(c, x, y, w, h, focused ? Theme.accent() : Theme.BORDER);
            int ty = y + (h - 8) / 2;
            if (text.isEmpty() && !focused) {
                Gfx.text(c, placeholder, x + 5, ty, Theme.textDim());
            } else {
                Gfx.text(c, text, x + 5, ty, Theme.text());
                if (focused && (System.currentTimeMillis() / 500) % 2 == 0) {
                    Gfx.rect(c, x + 6 + Gfx.width(text), ty - 1, 1, 10, Theme.text());
                }
            }
        }

        @Override public boolean mouseClicked(double mx, double my, int button) {
            focused = hit(mx, my) && button == 0;
            return focused;
        }
        @Override public void unfocus() { focused = false; }

        @Override public boolean keyPressed(int key, int scan, int mods) {
            if (!focused) return false;
            if (key == GLFW.GLFW_KEY_ESCAPE) { focused = false; return true; }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                focused = false;
                if (onSubmit != null) onSubmit.run();
                return true;
            }
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!text.isEmpty()) { text = text.substring(0, text.length() - 1); changed(); }
                return true;
            }
            if (Screen.isPaste(key)) {
                String clip = MinecraftClient.getInstance().keyboard.getClipboard();
                if (clip != null) {
                    for (char ch : clip.toCharArray()) {
                        if (text.length() < maxLen && filter.test(ch)) text += ch;
                    }
                    changed();
                }
                return true;
            }
            if (Screen.isCopy(key)) {
                MinecraftClient.getInstance().keyboard.setClipboard(text);
                return true;
            }
            return true; // swallow everything else while typing
        }

        @Override public boolean charTyped(char chr, int mods) {
            if (!focused) return false;
            if (text.length() < maxLen && filter.test(chr)) { text += chr; changed(); }
            return true;
        }
    }

    // ---------------------------------------------------------------- Colour picker (RGB sliders + HEX + palette)

    public static class ColorPicker extends UiWidget {
        private static final int[] PALETTE = {
            0x66E0FF, 0x3FC8FF, 0x4FA8FF, 0x7C5CFF, 0xB06BFF, 0xFF5FA8, 0xFF4D4D, 0xFF9A3D,
            0xFFD54A, 0x7DFF8A, 0x3DDC84, 0xFFFFFF, 0xBFC5D6, 0x6B7186, 0x20222B, 0x000000
        };
        private final String label;
        private final IntSupplier get;
        private final IntConsumer set;
        private final Runnable after;
        private final TextInput hex = new TextInput("#RRGGBB", 7);
        private int drag = -1;

        public ColorPicker(String label, IntSupplier get, IntConsumer set, Runnable after) {
            this.label = label; this.get = get; this.set = set; this.after = after;
            this.h = 90; this.span = 2;
            hex.filter = ch -> (ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'f') || (ch >= 'A' && ch <= 'F') || ch == '#';
            hex.onChange = t -> {
                String s = t.startsWith("#") ? t.substring(1) : t;
                if (s.length() == 6) {
                    try { apply(Integer.parseInt(s, 16)); } catch (NumberFormatException ignored) {}
                }
            };
        }

        private void apply(int rgb) {
            set.accept(rgb & 0xFFFFFF);
            if (after != null) after.run();
            ConfigManager.markDirty();
        }

        private int trackX() { return x + 24; }
        private int trackW() { return w - 24 - 40; }

        @Override public void render(DrawContext c, int mx, int my) {
            int col = get.getAsInt() & 0xFFFFFF;
            Gfx.rrect(c, x, y, w, h, Theme.PANEL2);
            Gfx.text(c, label, x + 8, y + 6, Theme.text());
            hex.x = x + w - 74; hex.y = y + 3; hex.w = 66; hex.h = 14;
            if (!hex.focused) hex.text = Colors.hex(col);
            hex.render(c, mx, my);
            int sx = hex.x - 20;
            Gfx.rect(c, sx, y + 3, 14, 14, 0xFF000000 | col);
            Gfx.border(c, sx, y + 3, 14, 14, Theme.BORDER);

            String[] names = {"R", "G", "B"};
            for (int i = 0; i < 3; i++) {
                int ry = y + 24 + i * 14;
                int shift = 16 - 8 * i;
                int val = (col >> shift) & 255;
                int lo = col & ~(255 << shift);
                int hi = lo | (255 << shift);
                Gfx.text(c, names[i], x + 10, ry, Theme.textDim());
                Gfx.hgrad(c, trackX(), ry + 2, trackW(), 5, 0xFF000000 | lo, 0xFF000000 | hi);
                Gfx.rect(c, trackX() + Math.round(val / 255f * (trackW() - 4)), ry, 4, 9, 0xFFFFFFFF);
                Gfx.text(c, String.valueOf(val), x + w - 34, ry, Theme.text());
            }
            int py = y + 24 + 42 + 6;
            int cell = (w - 16) / PALETTE.length;
            for (int i = 0; i < PALETTE.length; i++) {
                int px = x + 8 + i * cell;
                Gfx.rect(c, px, py, cell - 2, 12, 0xFF000000 | PALETTE[i]);
                if (PALETTE[i] == col) Gfx.border(c, px - 1, py - 1, cell, 14, 0xFFFFFFFF);
            }
        }

        private void setChannel(int i, double mx) {
            int shift = 16 - 8 * i;
            int v = (int) Math.round((mx - trackX()) / (double) (trackW() - 4) * 255.0);
            v = Math.max(0, Math.min(255, v));
            int col = get.getAsInt() & 0xFFFFFF;
            apply((col & ~(255 << shift)) | (v << shift));
        }

        @Override public boolean mouseClicked(double mx, double my, int button) {
            if (!hit(mx, my) || button != 0) return false;
            if (hex.mouseClicked(mx, my, button)) return true;
            for (int i = 0; i < 3; i++) {
                int ry = y + 24 + i * 14;
                if (mx >= trackX() - 4 && mx <= trackX() + trackW() + 4 && my >= ry - 2 && my <= ry + 11) {
                    drag = i;
                    setChannel(i, mx);
                    return true;
                }
            }
            int py = y + 24 + 42 + 6;
            int cell = (w - 16) / PALETTE.length;
            for (int i = 0; i < PALETTE.length; i++) {
                if (Gfx.inside(mx, my, x + 8 + i * cell, py, cell - 2, 12)) {
                    apply(PALETTE[i]);
                    return true;
                }
            }
            return true;
        }
        @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
            if (drag < 0) return false;
            setChannel(drag, mx);
            return true;
        }
        @Override public boolean mouseReleased(double mx, double my, int button) {
            boolean was = drag >= 0;
            drag = -1;
            return was;
        }
        @Override public boolean keyPressed(int key, int scan, int mods) { return hex.keyPressed(key, scan, mods); }
        @Override public boolean charTyped(char chr, int mods) { return hex.charTyped(chr, mods); }
        @Override public void unfocus() { hex.unfocus(); }
    }

    // ---------------------------------------------------------------- Custom painter (previews)

    public interface Painter { void paint(DrawContext c, int x, int y, int w, int h); }

    public static class Custom extends UiWidget {
        private final Painter painter;
        public Custom(int height, Painter painter) { this.h = height; this.painter = painter; this.span = 2; }
        @Override public void render(DrawContext c, int mx, int my) {
            Gfx.rrect(c, x, y, w, h, Theme.PANEL2);
            painter.paint(c, x, y, w, h);
        }
    }
}
