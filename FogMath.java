package fastlauncher.client.config;

public final class FogMath {
    private FogMath() {}

    /** Returns {start, end} for custom terrain fog given vanilla end distance. */
    public static float[] range(float vanillaEnd, FLConfig.Fog c) {
        float end = Math.max(4f, vanillaEnd * c.distance);
        float trans = end * (0.08f + 0.92f * c.smoothness);
        float start = (end - trans) * (1f - c.density);
        end = end * (1f - 0.5f * c.density);
        if (start > end - 1f) start = Math.max(0f, end - 1f);
        return new float[]{start, end};
    }
}
