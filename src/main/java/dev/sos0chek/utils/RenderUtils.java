package dev.sos0chek.utils;

import net.minecraft.client.gui.DrawContext;

public final class RenderUtils {
    private RenderUtils() {}

    public static void roundedRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        if (w < 4 || h < 4 || r <= 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        // 5 непересекающихся полос — без двоения полупрозрачности и быстро
        ctx.fill(x + 2, y, x + w - 2, y + 1, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        ctx.fill(x, y + 2, x + w, y + h - 2, color);
        ctx.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        ctx.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    public static void roundedOutline(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        if (w < 4 || h < 4 || r <= 0) {
            ctx.fill(x, y, x + w, y + 1, color);
            ctx.fill(x, y + h - 1, x + w, y + h, color);
            ctx.fill(x, y, x + 1, y + h, color);
            ctx.fill(x + w - 1, y, x + w, y + h, color);
            return;
        }
        ctx.fill(x + 2, y, x + w - 2, y + 1, color);
        ctx.fill(x + 1, y + 1, x + 2, y + 2, color);
        ctx.fill(x + w - 2, y + 1, x + w - 1, y + 2, color);
        ctx.fill(x, y + 2, x + 1, y + h - 2, color);
        ctx.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
        ctx.fill(x + 1, y + h - 2, x + 2, y + h - 1, color);
        ctx.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, color);
        ctx.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    public static void shadow(DrawContext ctx, int x, int y, int w, int h, int r, int strength) {
        // Отключено для FPS: тёмный фон + рамка уже дают нужный контраст
    }

    public static void toggle(DrawContext ctx, int x, int y, float progress, int accent) {
        int w = 22;
        int h = 11;
        int bg = lerpColor(0xFF2E2E38, accent, progress);
        roundedRect(ctx, x, y, w, h, 5, bg);

        int knob = 7;
        int kx = x + 2 + Math.round((w - knob - 4) * progress);
        roundedRect(ctx, kx, y + 2, knob, knob, 3, 0xFFFFFFFF);
    }

    public static void sliderTrack(DrawContext ctx, int x, int y, int w, float pct, int accent) {
        pct = Math.max(0f, Math.min(1f, pct));
        int h = 3;
        ctx.fill(x, y, x + w, y + h, 0xFF2A2A34);
        int fw = Math.round(w * pct);
        if (fw > 0) {
            ctx.fill(x, y, x + fw, y + h, accent);
        }
        int kx = Math.max(x, Math.min(x + w - 3, x + fw - 1));
        ctx.fill(kx, y - 2, kx + 3, y + h + 2, 0xFFFFFFFF);
    }

    public static int lerpColor(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a1 = (c1 >>> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int color, int alpha) {
        return ((alpha & 0xFF) << 24) | (color & 0xFFFFFF);
    }
}
