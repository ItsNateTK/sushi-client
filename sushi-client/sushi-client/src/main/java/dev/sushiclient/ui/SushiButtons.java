package dev.sushiclient.ui;

import static dev.sushiclient.ui.SushiTheme.*;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.util.Util;

/**
 * Draws a vanilla-flavoured (dark bevelled panel) button with:
 * slide-in intro, smooth hover glow, accent sweep, moving shine and hover/click sounds.
 */
public final class SushiButtons {
    private SushiButtons() {}

    private static final class Anim {
        float hover;
        boolean wasHover;
        long last;
    }

    private static final Map<ClickableWidget, Anim> ANIMS = new WeakHashMap<>();

    public static void render(ClickableWidget w, DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;

        int x = w.getX(), y = w.getY(), wd = w.getWidth(), ht = w.getHeight();
        int sw = ctx.getScaledWindowWidth();

        // ---- intro (staggered slide in from the left)
        float introMs = SushiState.introMs();
        float delay = Math.max(0, y - 60) * 3f + Math.abs(x + wd / 2f - sw / 2f) * 0.4f;
        float t = introMs < 0 ? 0f : clamp01((introMs - delay) / 450f);
        if (t <= 0.001f) return;
        float e = easeOutCubic(t);
        float alphaM = clamp01(t * 1.6f);
        int ox = Math.round((1f - e) * -36f);

        // ---- hover animation
        Anim an = ANIMS.computeIfAbsent(w, k -> new Anim());
        long now = Util.getMeasuringTimeMs();
        float dt = an.last == 0 ? 0f : (now - an.last) / 1000f;
        an.last = now;
        boolean hov = w.active && (w.isHovered() || w.isFocused());
        if (hov && !an.wasHover && t >= 1f) SushiState.hoverSound();
        an.wasHover = hov;
        an.hover += ((hov ? 1f : 0f) - an.hover) * (1f - (float) Math.exp(-dt * 16f));
        float h = clamp01(an.hover);

        int g = Math.round(h * 1.5f);
        int x0 = x + ox - g, y0 = y - g, x1 = x + ox + wd + g, y1 = y + ht + g;

        // drop shadow
        ctx.fill(x0 + 2, y0 + 2, x1 + 2, y1 + 2, a(0x55000000, alphaM));

        // body
        int top = lerp(w.active ? 0xEE303030 : 0xCC222222, 0xEE45231F, h);
        int bot = lerp(w.active ? 0xEE181818 : 0xCC141414, 0xEE220F10, h);
        ctx.fillGradient(x0, y0, x1, y1, a(top, alphaM), a(bot, alphaM));

        // vanilla-style bevel
        ctx.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, a(0x33FFFFFF, alphaM));
        ctx.fill(x0 + 1, y1 - 2, x1 - 1, y1 - 1, a(0x55000000, alphaM));

        if (h > 0.01f) {
            // accent sweep growing from the left
            int sweep = (int) ((x1 - x0 - 2) * h);
            ctx.fill(x0 + 1, y0 + 2, x0 + 1 + sweep, y1 - 2, a(ACCENT, 0.20f * h * alphaM));
            ctx.fill(x0 + sweep, y0 + 2, x0 + 1 + sweep, y1 - 2, a(ACCENT_LIGHT, 0.55f * h * alphaM));

            // moving shine
            float p = (SushiState.time() * 0.9f) % 1.6f;
            int sx = x0 + (int) (p * (x1 - x0 + 24)) - 12;
            int s0 = Math.max(x0 + 1, sx), s1 = Math.min(x1 - 1, sx + 10);
            if (s1 > s0) ctx.fill(s0, y0 + 2, s1, y1 - 2, a(0x22FFFFFF, h * alphaM));
        }

        // border (black -> accent)
        int border = lerp(0xFF050505, ACCENT, h);
        ctx.drawBorder(x0, y0, x1 - x0, y1 - y0, a(border, alphaM));

        // label
        int col = !w.active ? 0xFF707070 : lerp(0xFFE2E2E2, 0xFFFFFFFF, h);
        int cx = (x0 + x1) / 2;
        int ty = y + (ht - 8) / 2;
        ctx.drawCenteredTextWithShadow(tr, w.getMessage(), cx, ty, a(col, alphaM));
    }
}
