package fastlauncher.client.gui;

import fastlauncher.client.config.ConfigManager;
import fastlauncher.client.config.FLConfig;
import fastlauncher.client.util.Colors;

public final class Theme {
    public static final int BG = 0xFF0E1016;
    public static final int PANEL = 0xFF151821;
    public static final int PANEL2 = 0xFF1C2030;
    public static final int PANEL_HOVER = 0xFF252B42;
    public static final int BORDER = 0xFF2C3246;
    public static final int RED = 0xFFE5484D;
    public static final int GREEN = 0xFF3DDC84;

    private Theme() {}

    public static FLConfig.Ui ui() { return ConfigManager.get().ui; }
    public static int accent() { return 0xFF000000 | ui().accent; }
    public static int accent2() { return 0xFF000000 | ui().accent2; }
    public static int text() { return 0xFF000000 | ui().textColor; }
    public static int textDim() { return Colors.argb(ui().textColor, 0.55f); }
    public static int withOpacity(int rgbOrArgb) { return Colors.argb(rgbOrArgb & 0xFFFFFF, ui().menuOpacity); }
}
