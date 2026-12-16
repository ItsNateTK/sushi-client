package dev.sushiclient.ui;

import static dev.sushiclient.ui.SushiTheme.*;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Floating petals / rice sparkles, soft edge vignette and the small brand tag in the corner. */
public final class SushiParticles {
    private SushiParticles() {}

    private static final int[] COLORS = {ACCENT, SAKURA, 0xFFFFFFFF, ACCENT_LIGHT};

    public static void draw(DrawContext ctx, int w, int h, float t, float alphaM, int count) {
        for (int i = 0; i < count; i++) {
            float speed = 4f + hash(i, 1) * 9f;
            float cycle = h + 24f;
            float py = h + 8f - ((t * speed + hash(i, 2) * cycle) % cycle);
            float px = hash(i, 3) * w + (float) Math.sin(t * 0.8f + hash(i, 4) * 6.28f) * 10f;
            int size = hash(i, 5) < 0.3f ? 2 : 1;
            float tw = 0.5f + 0.5f * (float) Math.sin(t * 2f + hash(i, 6) * 6.28f);
            int col = COLORS[(int) (hash(i, 7) * COLORS.length) % COLORS.length];
            int ix = Math.round(px), iy = Math.round(py);
            ctx.fill(ix, iy, ix + size, iy + size, a(col, (0.25f + 0.4f * tw) * alphaM));
        }
    }

    /** Drawn over the title screen. Kept very light so Essential's own UI is never obscured. */
    public static void renderTitleExtras(DrawContext ctx, int w, int h) {
        float ms = SushiState.introMs();
        if (ms < 0) return;
        float in = clamp01(ms / 800f);

        ctx.fillGradient(0, 0, w, 26, a(0x66000000, in), 0x00000000);
        ctx.fillGradient(0, h - 36, w, h, 0x00000000, a(0x66000000, in));

        draw(ctx, w, h, SushiState.time(), in, 28);

        // brand tag, top-left
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        SushiLogo.drawIcon(ctx, 4, 4, 1, in, SushiState.time());
        ctx.drawTextWithShadow(tr, "Sushi Client", 20, 4, a(ACCENT, in));
        ctx.drawTextWithShadow(tr, "v" + SushiLogo.version(), 20, 13, a(0xFF909090, in));
    }
}
