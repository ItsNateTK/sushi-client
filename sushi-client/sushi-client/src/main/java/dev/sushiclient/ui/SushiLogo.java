package dev.sushiclient.ui;

import static dev.sushiclient.ui.SushiTheme.*;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/** The Sushi Client logo: a pixel-art maki roll (drawn in code, no textures) + a chunky shimmering wordmark. */
public final class SushiLogo {
    private SushiLogo() {}

    public static final String NAME = "SUSHI CLIENT";
    public static final int ICON_CELLS = 12;

    public static String version() {
        return FabricLoader.getInstance().getModContainer("sushiclient")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");
    }

    /** Pixel-art maki roll. {@code px} = size of one pixel cell. */
    public static void drawIcon(DrawContext ctx, int x, int y, int px, float alphaM, float time) {
        int n = ICON_CELLS;
        float c = (n - 1) / 2f;
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) {
                float dx = i - c, dy = j - c;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                if (d > 6.0f) continue;
                int col;
                if (d > 4.5f) {                                   // nori
                    col = ((i + j) & 1) == 0 ? 0xFF1B2B20 : 0xFF14201A;
                    if (dx < -1.5f && dy < -1.5f && d < 5.4f) col = 0xFF2D4636;
                } else if (d > 2.9f) {                            // rice
                    col = ((i * 7 + j * 13) % 5 == 0) ? 0xFFE4DDD0 : RICE;
                } else if (dx > 0.3f && dy > 0.3f && d > 1.3f) {  // cucumber
                    col = 0xFF7BC96F;
                } else {                                          // salmon
                    col = d < 1.2f ? 0xFFFF9A86 : 0xFFFF7A66;
                }
                ctx.fill(x + i * px, y + j * px, x + (i + 1) * px, y + (j + 1) * px, a(col, alphaM));
            }
        }
        // twinkle
        float tw = 0.5f + 0.5f * (float) Math.sin(time * 3.0);
        int sx = x + n * px - px, sy = y;
        int sc = a(0xFFFFFFFF, tw * alphaM);
        ctx.fill(sx, sy - px, sx + px, sy + 2 * px, sc);
        ctx.fill(sx - px, sy, sx + 2 * px, sy + px, sc);
    }

    /** Chunky extruded wordmark with an animated colour shimmer. (x, y) is the top-left in screen px. */
    public static void drawWordmark(DrawContext ctx, TextRenderer tr, float x, float y, float scale, float alphaM, float time) {
        MatrixStack m = ctx.getMatrices();
        String s = NAME;

        // extrusion layers
        for (int d = 4; d >= 1; d--) {
            m.push();
            m.translate(x + d * scale * 0.30f, y + d * scale * 0.30f, 0);
            m.scale(scale, scale, 1f);
            ctx.drawText(tr, s, 0, 0, a(lerp(0xFF3B1612, 0xFF160808, d / 4f), alphaM), false);
            m.pop();
        }

        // face, per-letter colour
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1f);
        float sweepPos = ((time * 0.45f) % 1.6f) * s.length() - 2f;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == ' ') continue;
            int cx = tr.getWidth(s.substring(0, i));
            int base = i < 5 ? ACCENT : 0xFFFFFFFF;
            float wave = 0.5f + 0.5f * (float) Math.sin(time * 2.2f - i * 0.55f);
            int col = lerp(base, i < 5 ? ACCENT_LIGHT : RICE, wave * 0.6f);
            float sweep = Math.max(0f, 1f - Math.abs(i - sweepPos) / 1.6f);
            col = lerp(col, 0xFFFFFFFF, sweep * 0.85f);
            ctx.drawText(tr, String.valueOf(ch), cx, 0, a(col, alphaM), false);
        }
        m.pop();
    }

    /** Replaces the vanilla Minecraft logo on the title screen. */
    public static void drawTitle(DrawContext ctx, int screenW, float alpha, int y) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        float ms = SushiState.introMs();
        float t = SushiState.time();
        if (ms < 0) return;

        float drop = (1f - easeOutBack(clamp01(ms / 700f))) * -40f;
        float am = clamp01(ms / 350f) * alpha;
        if (am <= 0.01f) return;
        float bob = (float) Math.sin(t * 1.6) * 1.5f;

        float scale = 3f;
        int px = 3;
        int iconW = ICON_CELLS * px;
        int gap = 8;
        float wordW = tr.getWidth(NAME) * scale;
        float total = iconW + gap + wordW;
        float x0 = (screenW - total) / 2f;
        int baseY = Math.round(y + drop + bob);

        drawIcon(ctx, Math.round(x0), baseY - 6, px, am, t);
        float wx = x0 + iconW + gap;
        drawWordmark(ctx, tr, wx, baseY, scale, am, t);

        // animated underline + tagline
        float line = easeOutCubic(clamp01((ms - 300f) / 600f));
        int lw = Math.round(wordW * line);
        int ly = baseY + 29;
        int lx = Math.round(wx);
        ctx.fill(lx, ly + 1, lx + lw, ly + 3, a(0xFF000000, am * 0.6f));
        ctx.fill(lx, ly, lx + lw, ly + 2, a(ACCENT, am));
        ctx.fill(lx, ly, lx + Math.max(0, lw / 3), ly + 1, a(ACCENT_LIGHT, am));

        float tagA = clamp01((ms - 500f) / 500f) * am;
        ctx.drawCenteredTextWithShadow(tr, "THE FRESHEST WAY TO PLAY", screenW / 2, baseY + 35, a(0xFFB8B8B8, tagA));
    }
}
