package dev.sos0chek.utils;

import net.minecraft.client.gui.DrawContext;

public final class RenderUtils {
    private RenderUtils() {}

    public static void roundedRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w / 2, h / 2)));
        if (r == 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        int alpha = (color >>> 24) & 0xFF;
        int rgb = color & 0xFFFFFF;

        // Center body
        ctx.fill(x + r, y, x + w - r, y + h, color);
        ctx.fill(x, y + r, x + r, y + h - r, color);
        ctx.fill(x + w - r, y + r, x + w, y + h - r, color);

        // Rounded corners with subpixel alpha approximation
        for (int dy = 0; dy < r; dy++) {
            double yy = r - dy - 0.5;
            double dx = r - Math.sqrt(Math.max(0, r * r - yy * yy));
            int ix = (int) Math.floor(dx);
            double frac = dx - ix;

            int xLeft = x + ix;
            int xRight = x + w - ix - 1;

            // Top & bottom rows
            int yTop = y + dy;
            int yBot = y + h - 1 - dy;

            ctx.fill(xLeft, yTop, x + r, yTop + 1, color);
            ctx.fill(x + w - r, yTop, xRight + 1, yTop + 1, color);
            ctx.fill(xLeft, yBot, x + r, yBot + 1, color);
            ctx.fill(x + w - r, yBot, xRight + 1, yBot + 1, color);

            if (frac > 0.05 && ix > 0) {
                int aEdge = (int) Math.round(alpha * (1.0 - frac));
                int cEdge = (aEdge << 24) | rgb;
                ctx.fill(x + ix - 1, yTop, x + ix, yTop + 1, cEdge);
                ctx.fill(x + w - ix, yTop, x + w - ix + 1, yTop + 1, cEdge);
                ctx.fill(x + ix - 1, yBot, x + ix, yBot + 1, cEdge);
                ctx.fill(x + w - ix, yBot, x + w - ix + 1, yBot + 1, cEdge);
            }
        }
    }

    public static void roundedOutline(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        int t = 1;
        // Top/bottom
        ctx.fill(x + r, y, x + w - r, y + t, color);
        ctx.fill(x + r, y + h - t, x + w - r, y + h, color);
        // Left/right
        ctx.fill(x, y + r, x + t, y + h - r, color);
        ctx.fill(x + w - t, y + r, x + w, y + h - r, color);
    }

    public static void shadow(DrawContext ctx, int x, int y, int w, int h, int r, int strength) {
        for (int i = 3; i >= 1; i--) {
            int a = Math.max(4, strength / (i + 1));
            roundedRect(ctx, x - i, y - i + 1, w + i * 2, h + i * 2, r + i, (a << 24));
        }
    }

    public static void toggle(DrawContext ctx, int x, int y, float progress, int accent) {
        int w = 24, h = 13, r = 6;
        int offColor = 0xFF32323C;
        int onColor = accent;
        int bg = lerpColor(offColor, onColor, progress);
        roundedRect(ctx, x, y, w, h, r, bg);

        int knobSize = 9;
        int knobX = x + 2 + Math.round((w - knobSize - 4) * progress);
        int knobY = y + 2;
        roundedRect(ctx, knobX, knobY, knobSize, knobSize, 4, 0xFFFFFFFF);
    }

    public static void sliderTrack(DrawContext ctx, int x, int y, int w, float pct, int accent) {
        int h = 4;
        roundedRect(ctx, x, y, w, h, 2, 0xFF15151B);
        int fillW = Math.max(4, Math.round(w * Math.max(0f, Math.min(1f, pct))));
        roundedRect(ctx, x, y, fillW, h, 2, accent);
        // Glow dot
        int knobX = x + fillW - 3;
        roundedRect(ctx, knobX, y - 2, 6, 8, 3, 0xFFFFFFFF);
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
