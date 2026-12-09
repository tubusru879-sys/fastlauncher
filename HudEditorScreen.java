package fastlauncher.client.hud;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.gui.Gfx;
import fastlauncher.client.gui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudManager.Id dragging;
    private int offX, offY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("FASTLAUNCHER HUD editor"));
        this.parent = parent;
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        Gfx.alpha = 1f;
        HudManager.render(c, true);
        boolean any = false;
        for (HudManager.Id id : HudManager.Id.values()) {
            int[] b = HudManager.bounds(id);
            if (b == null) continue;
            any = true;
            boolean hot = id == dragging || (dragging == null && Gfx.inside(mouseX, mouseY, b[0], b[1], b[2], b[3]));
            Gfx.border(c, b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, hot ? Theme.accent2() : Theme.accent());
        }
        String msg = any ? "Drag HUD elements with the mouse  -  ESC to finish"
                         : "No HUD elements enabled. Enable them in Interface tab, then come back.";
        Gfx.rrect(c, width / 2 - Gfx.width(msg) / 2 - 8, 8, Gfx.width(msg) + 16, 18, 0xCC101218);
        Gfx.centered(c, msg, width / 2, 13, Theme.text());
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        for (HudManager.Id id : HudManager.Id.values()) {
            int[] b = HudManager.bounds(id);
            if (b != null && Gfx.inside(mx, my, b[0], b[1], b[2], b[3])) {
                dragging = id;
                offX = (int) mx - b[0];
                offY = (int) my - b[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return false;
        var e = HudManager.el(dragging);
        e.x = (int) mx - offX;
        e.y = (int) my - offY;
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        ConfigManager.markDirty();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void close() {
        ConfigManager.saveNow();
        if (client != null) client.setScreen(parent);
    }
}
