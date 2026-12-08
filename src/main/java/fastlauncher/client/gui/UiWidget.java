package fastlauncher.client.gui;

import net.minecraft.client.gui.DrawContext;

public abstract class UiWidget {
    public int x, y, w, h = 20;
    /** 1 = half width (two per row), 2 = full width. */
    public int span = 1;

    public abstract void render(DrawContext c, int mx, int my);

    public boolean mouseClicked(double mx, double my, int button) { return false; }
    public boolean mouseReleased(double mx, double my, int button) { return false; }
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) { return false; }
    public boolean keyPressed(int key, int scan, int mods) { return false; }
    public boolean charTyped(char chr, int mods) { return false; }
    public void unfocus() {}

    public boolean hit(double mx, double my) { return Gfx.inside(mx, my, x, y, w, h); }
}
