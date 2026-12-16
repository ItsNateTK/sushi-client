package dev.sushiclient.ui;

/** Colours + tiny math helpers shared by every Sushi Client screen. All colours are ARGB. */
public final class SushiTheme {
    private SushiTheme() {}

    public static final int ACCENT       = 0xFFFF6B5E; // salmon
    public static final int ACCENT_LIGHT = 0xFFFFA48F;
    public static final int SAKURA       = 0xFFFFC2D4;
    public static final int RICE         = 0xFFF6F2EA;

    public static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    /** Multiplies the alpha channel of an ARGB colour. */
    public static int a(int argb, float mul) {
        int al = Math.round(((argb >>> 24) & 0xFF) * clamp01(mul));
        return (al << 24) | (argb & 0x00FFFFFF);
    }

    public static int lerp(int c1, int c2, float t) {
        t = clamp01(t);
        int a = (int) (((c1 >>> 24) & 0xFF) + ((((c2 >>> 24) & 0xFF) - ((c1 >>> 24) & 0xFF)) * t));
        int r = (int) (((c1 >> 16) & 0xFF) + ((((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)) * t));
        int g = (int) (((c1 >> 8) & 0xFF) + ((((c2 >> 8) & 0xFF) - ((c1 >> 8) & 0xFF)) * t));
        int b = (int) ((c1 & 0xFF) + (((c2 & 0xFF) - (c1 & 0xFF)) * t));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static float easeOutCubic(float t) {
        t = clamp01(t);
        float u = 1f - t;
        return 1f - u * u * u;
    }

    public static float easeOutBack(float t) {
        t = clamp01(t);
        float c1 = 1.70158f, c3 = c1 + 1f;
        float u = t - 1f;
        return 1f + c3 * u * u * u + c1 * u * u;
    }

    /** Cheap deterministic pseudo random in [0,1). */
    public static float hash(int i, int salt) {
        double s = Math.sin(i * 12.9898 + salt * 78.233) * 43758.5453;
        return (float) (s - Math.floor(s));
    }
}
