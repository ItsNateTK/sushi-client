package dev.sushiclient.ui;

import static dev.sushiclient.ui.SushiTheme.*;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

/** The Sushi Client start-up screen, drawn on top of the vanilla loading overlay. */
public final class SushiLoading {
    private SushiLoading() {}

    private static float smooth = 0f;
    private static long lastNs = 0L;

    private static final String[] STATUS = {
            "Slicing the fish...", "Rinsing the rice...", "Rolling the maki...",
            "Wrapping the nori...", "Plating up..."
    };

    public static void draw(DrawContext ctx, int w, int h, float alpha, float progress, float time) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        MatrixStack m = ctx.getMatrices();

        long now = System.nanoTime();
        float dt = lastNs == 0 ? 0f : (now - lastNs) / 1e9f;
        lastNs = now;
        smooth += (clamp01(progress) - smooth) * (1f - (float) Math.exp(-dt * 5f));

        // background
        ctx.fillGradient(0, 0, w, h, a(0xFF1C0F13, alpha), a(0xFF08080B, alpha));
        SushiParticles.draw(ctx, w, h, time, alpha, 40);

        float in = easeOutCubic(clamp01(time / 0.8f));
        float am = alpha * in;

        // icon (pulsing + gentle wobble)
        int px = 4;
        int size = SushiLogo.ICON_CELLS * px;
        float cy = h / 2f - 34f;
        float pulse = 1f + 0.05f * (float) Math.sin(time * 3f);
        m.push();
        m.translate(w / 2f, cy, 0);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.sin(time * 2f) * 8f));
        m.scale(pulse, pulse, 1f);
        SushiLogo.drawIcon(ctx, -size / 2, -size / 2, px, am, time);
        m.pop();

        // wordmark
        float scale = Math.min(4f, (w * 0.8f) / tr.getWidth(SushiLogo.NAME));
        float ww = tr.getWidth(SushiLogo.NAME) * scale;
        SushiLogo.drawWordmark(ctx, tr, (w - ww) / 2f, cy + size / 2f + 8f, scale, am, time);

        // progress bar (vanilla-style outline, salmon fill)
        int bw = Math.min(180, w - 40);
        int bx = (w - bw) / 2;
        int by = (int) (cy + size / 2f + 8f + 8 * scale + 18f);
        ctx.fill(bx - 2, by - 2, bx + bw + 2, by + 8, a(0xFF000000, am));
        ctx.fill(bx - 1, by - 1, bx + bw + 1, by + 7, a(0xFF3A3A3A, am));
        ctx.fill(bx, by, bx + bw, by + 6, a(0xFF101010, am));
        int fill = Math.round(bw * smooth);
        ctx.fillGradient(bx, by, bx + fill, by + 6, a(ACCENT_LIGHT, am), a(ACCENT, am));
        float sp = (time * 1.1f) % 1.5f;
        int sx = bx + (int) (sp * (bw + 20)) - 10;
        int s0 = Math.max(bx, sx), s1 = Math.min(bx + fill, sx + 8);
        if (s1 > s0) ctx.fill(s0, by, s1, by + 6, a(0x66FFFFFF, am));

        String status = STATUS[Math.min(STATUS.length - 1, (int) (smooth * STATUS.length))];
        ctx.drawCenteredTextWithShadow(tr, status, w / 2, by + 14, a(0xFFB0B0B0, am));
        ctx.drawCenteredTextWithShadow(tr, Math.round(smooth * 100f) + "%", w / 2, by + 25, a(ACCENT, am));
    }
}
