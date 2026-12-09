package fastlauncher.client.gui;

import fastlauncher.client.FastLauncherClient;
import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.util.Colors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class FLScreen extends Screen {
    public enum Tab {
        VISUALS("Visuals"), SKY("Sky"), FOG("Fog"), ENCHANTMENTS("Enchantments"),
        PARTICLES("Particles"), WEAPON("Weapon"), INTERFACE("Interface"), PROFILES("Profiles"), SETTINGS("Settings");
        public final String labelKey;
        Tab(String labelKey) { this.labelKey = labelKey; }
        public String label() { return Lang.t(labelKey); }
    }

    private static final int SIDE = 100, TITLE = 28, FOOT = 18;
    private static Tab lastTab = Tab.VISUALS;

    public String profileDraft = "";
    public boolean capturingKey;

    private final List<UiWidget> widgets = new ArrayList<>();
    private boolean rebuildPending = true;
    private float scroll, targetScroll, contentHeight, open, s = 1f, tabAnim = 1f;
    private long lastNano = System.nanoTime();
    private String status = "";
    private long statusUntil;
    private int lw, lh, wx, wy, ww, wh, cx, cy, cw, ch;

    public FLScreen() { super(Text.literal("FASTLAUNCHER")); }

    public void rebuild() { rebuildPending = true; }
    public void status(String msg) { status = msg; statusUntil = System.currentTimeMillis() + 3500L; }

    @Override protected void init() { geometry(); open = 0f; rebuildPending = true; }
    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {}

    private void geometry() {
        s = MathHelper.clamp(Theme.ui().menuScale, 0.6f, 1.6f);
        lw = (int) (width / s);
        lh = (int) (height / s);
        ww = Math.min(640, lw - 16);
        wh = Math.min(404, lh - 16);
        wx = (lw - ww) / 2;
        wy = (lh - wh) / 2;
        cx = wx + SIDE + 10;
        cy = wy + TITLE + 10;
        cw = ww - SIDE - 20 - 6;
        ch = wh - TITLE - FOOT - 20;
    }

    private void layout() {
        int gap = 6, colW = (cw - gap) / 2, rowY = 0, rowH = 0, col = 0;
        int sy = Math.round(scroll);
        for (UiWidget w : widgets) {
            if (w.span == 2) {
                if (col != 0) { rowY += rowH + gap; col = 0; rowH = 0; }
                w.x = cx; w.w = cw; w.y = cy + rowY - sy;
                rowY += w.h + gap;
            } else {
                w.x = cx + col * (colW + gap); w.w = colW; w.y = cy + rowY - sy;
                rowH = Math.max(rowH, w.h);
                if (++col == 2) { rowY += rowH + gap; col = 0; rowH = 0; }
            }
        }
        if (col != 0) rowY += rowH + gap;
        contentHeight = rowY;
        float max = Math.max(0f, contentHeight - ch);
        targetScroll = MathHelper.clamp(targetScroll, 0f, max);
        scroll = MathHelper.clamp(scroll, 0f, max);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastNano) / 1_000_000_000f);
        lastNano = now;
        Gfx.dt = dt;
        geometry();
        if (rebuildPending) {
            rebuildPending = false;
            widgets.clear();
            widgets.addAll(TabBuilders.build(lastTab, this));
        }
        boolean anim = Theme.ui().animations;
        open = anim ? Math.min(1f, open + dt * 5f) : 1f;
        tabAnim = anim ? Math.min(1f, tabAnim + dt * 7f) : 1f;
        Gfx.alpha = 1f - (float) Math.pow(1f - open, 3);
        scroll += (targetScroll - scroll) * (anim ? Math.min(1f, dt * 18f) : 1f);
        layout();
        float tabEase = 1f - (float) Math.pow(1f - tabAnim, 3);
        int slide = anim ? Math.round((1f - tabEase) * 14f) : 0;
        float contentAlpha = Gfx.alpha;
        Gfx.alpha = contentAlpha * tabEase;

        int mx = (int) (mouseX / s), my = (int) (mouseY / s);
        MatrixStack m = c.getMatrices();
        m.push();
        m.scale(s, s, 1f);

        // window
        Gfx.rect(c, wx - 2, wy - 2, ww + 4, wh + 4, 0x55000000);
        Gfx.rrect(c, wx, wy, ww, wh, Theme.withOpacity(Theme.BG));
        Gfx.vgrad(c, wx, wy, ww, TITLE, 0xFF1B1F2C, 0xFF141720);
        Gfx.hgrad(c, wx, wy + TITLE - 1, ww, 1, Theme.accent(), Theme.accent2());
        drawTitle(c);
        String ver = "Client 2.0  |  MC 1.21.4";
        Gfx.text(c, ver, wx + ww - 10 - Gfx.width(ver), wy + 10, Theme.textDim());

        // sidebar
        Gfx.rect(c, wx, wy + TITLE, SIDE, wh - TITLE, Theme.withOpacity(Theme.PANEL));
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            int ty = wy + TITLE + 8 + i * 22;
            boolean act = tabs[i] == lastTab;
            boolean hov = Gfx.inside(mx, my, wx + 6, ty, SIDE - 12, 20);
            if (act) {
                Gfx.rrect(c, wx + 6, ty, SIDE - 12, 20, Colors.argb(Theme.ui().accent, 0.25f));
                Gfx.vgrad(c, wx + 6, ty + 3, 2, 14, Theme.accent(), Theme.accent2());
            } else if (hov) {
                Gfx.rrect(c, wx + 6, ty, SIDE - 12, 20, 0x22FFFFFF);
            }
            Gfx.text(c, tabs[i].label(), wx + 16, ty + 6, act ? Theme.text() : Theme.textDim());
        }

        // content
        Gfx.rrect(c, cx - 5, cy - 5, cw + 10 + 6, ch + 10, Theme.withOpacity(Theme.PANEL));
        c.enableScissor(Math.round(cx * s), Math.round(cy * s), Math.round((cx + cw) * s), Math.round((cy + ch) * s));
        for (UiWidget w : widgets) {
            if (w.y + w.h > cy && w.y < cy + ch) {
                w.x += slide;
                w.render(c, mx, my);
                w.x -= slide;
            }
        }
        c.disableScissor();
        Gfx.alpha = contentAlpha;

        if (contentHeight > ch) {
            int barH = Math.max(16, Math.round(ch * ch / contentHeight));
            float p = scroll / Math.max(1f, contentHeight - ch);
            int by = cy + Math.round((ch - barH) * p);
            Gfx.rect(c, cx + cw + 6, cy, 3, ch, 0x33FFFFFF);
            Gfx.rect(c, cx + cw + 6, by, 3, barH, Theme.accent());
        }

        // footer
        boolean showStatus = System.currentTimeMillis() < statusUntil;
        String foot = showStatus ? status : Lang.t("Changes apply live and auto-save  |  Close: ")
                + FastLauncherClient.OPEN_KEY.getBoundKeyLocalizedText().getString() + Lang.t(" / ESC");
        Gfx.text(c, foot, wx + 10, wy + wh - FOOT + 4, showStatus ? Theme.accent2() : Theme.textDim());

        m.pop();
        Gfx.alpha = 1f;
    }

    private void drawTitle(DrawContext c) {
        String t = "FASTLAUNCHER";
        int x = wx + 12;
        for (int i = 0; i < t.length(); i++) {
            String ch1 = String.valueOf(t.charAt(i));
            Gfx.text(c, ch1, x, wy + 10, Colors.lerpArgb(Theme.accent(), Theme.accent2(), i / (float) (t.length() - 1)));
            x += Gfx.width(ch1);
        }
        Gfx.text(c, "CLIENT", x + 6, wy + 10, Theme.textDim());
    }

    private boolean inContent(double lx, double ly) { return Gfx.inside(lx, ly, cx, cy, cw, ch); }

    private void unfocusAll() { for (UiWidget w : widgets) w.unfocus(); }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double lx = mouseX / s, ly = mouseY / s;
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            if (Gfx.inside(lx, ly, wx + 6, wy + TITLE + 8 + i * 22, SIDE - 12, 20)) {
                if (tabs[i] != lastTab) {
                    lastTab = tabs[i];
                    capturingKey = false;
                    targetScroll = 0f;
                    scroll = 0f;
                    rebuildPending = true;
                    tabAnim = 0f;
                }
                return true;
            }
        }
        unfocusAll();
        if (inContent(lx, ly)) {
            for (UiWidget w : widgets) {
                if (w.mouseClicked(lx, ly, button)) return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        double lx = mouseX / s, ly = mouseY / s;
        for (UiWidget w : widgets) w.mouseDragged(lx, ly, button, dx / s, dy / s);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        double lx = mouseX / s, ly = mouseY / s;
        for (UiWidget w : widgets) w.mouseReleased(lx, ly, button);
        ConfigManager.markDirty();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (inContent(mouseX / s, mouseY / s)) {
            targetScroll = MathHelper.clamp(targetScroll - (float) vertical * 28f, 0f, Math.max(0f, contentHeight - ch));
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (capturingKey) {
            capturingKey = false;
            if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
                KeyBinding kb = FastLauncherClient.OPEN_KEY;
                kb.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
                KeyBinding.updateKeysByCode();
                if (client != null) client.options.write();
                status("Menu key set to " + kb.getBoundKeyLocalizedText().getString());
            }
            return true;
        }
        for (UiWidget w : widgets) {
            if (w.keyPressed(keyCode, scanCode, modifiers)) {
                ConfigManager.markDirty();
                return true;
            }
        }
        if (FastLauncherClient.OPEN_KEY.matchesKey(keyCode, scanCode) || keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        for (UiWidget w : widgets) {
            if (w.charTyped(chr, modifiers)) {
                ConfigManager.markDirty();
                return true;
            }
        }
        return false;
    }

    @Override
    public void removed() { ConfigManager.saveNow(); }
}
