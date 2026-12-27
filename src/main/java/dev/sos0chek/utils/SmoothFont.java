package dev.sos0chek.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class SmoothFont {
    private static final Map<Character, Glyph> CACHE = new ConcurrentHashMap<>();
    private static Font baseFont;
    private static FontMetrics metrics;
    private static boolean available = false;

    static {
        try {
            String[] preferred = {"Inter", "SF Pro Text", "Segoe UI", "Roboto", "Arial", "SansSerif"};
            String chosen = "SansSerif";
            String[] families = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            outer:
            for (String pref : preferred) {
                for (String fam : families) {
                    if (fam.equalsIgnoreCase(pref)) {
                        chosen = fam;
                        break outer;
                    }
                }
            }
            baseFont = new Font(chosen, Font.PLAIN, 12);
            BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setFont(baseFont);
            metrics = g.getFontMetrics();
            g.dispose();
            available = true;
        } catch (Throwable t) {
            available = false;
        }
    }

    private record Span(int x, int y, int len, int alpha) {}

    private static class Glyph {
        int width;
        int height;
        List<Span> spans;
    }

    private static Glyph getGlyph(char c) {
        return CACHE.computeIfAbsent(c, ch -> {
            Glyph glyph = new Glyph();
            try {
                BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = img.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
                g.setFont(baseFont);
                g.setColor(Color.WHITE);
                g.drawString(String.valueOf(ch), 2, 16);
                g.dispose();

                glyph.width = metrics.charWidth(ch);
                glyph.height = 16;
                glyph.spans = new ArrayList<>();

                for (int y = 0; y < 18; y++) {
                    int runStart = -1;
                    int runAlpha = 0;
                    int runLen = 0;
                    for (int x = 0; x < 26; x++) {
                        int argb = img.getRGB(x, y);
                        int a = (argb >>> 24) & 0xFF;
                        if (a > 12) {
                            if (runStart == -1) {
                                runStart = x;
                                runAlpha = a;
                                runLen = 1;
                            } else if (Math.abs(a - runAlpha) < 18) {
                                runAlpha = (runAlpha * runLen + a) / (runLen + 1);
                                runLen++;
                            } else {
                                glyph.spans.add(new Span(runStart - 2, y, runLen, runAlpha));
                                runStart = x;
                                runAlpha = a;
                                runLen = 1;
                            }
                        } else if (runStart != -1) {
                            glyph.spans.add(new Span(runStart - 2, y, runLen, runAlpha));
                            runStart = -1;
                        }
                    }
                    if (runStart != -1) {
                        glyph.spans.add(new Span(runStart - 2, y, runLen, runAlpha));
                    }
                }
            } catch (Throwable ignored) {}
            return glyph;
        });
    }

    public static int getHeight() {
        return 10;
    }

    public static int getWidth(String text) {
        if (!available || text == null || text.isEmpty()) {
            return MinecraftClient.getInstance().textRenderer.getWidth(text == null ? "" : text);
        }
        int w = 0;
        for (int i = 0; i < text.length(); i++) {
            w += metrics.charWidth(text.charAt(i));
        }
        return w;
    }

    public static void draw(DrawContext ctx, String text, int x, int y, int color) {
        draw(ctx, text, x, y, color, false);
    }

    public static void drawShadow(DrawContext ctx, String text, int x, int y, int color) {
        draw(ctx, text, x, y, color, true);
    }

    public static void drawCentered(DrawContext ctx, String text, int centerX, int y, int color) {
        int w = getWidth(text);
        drawShadow(ctx, text, centerX - w / 2, y, color);
    }

    private static void draw(DrawContext ctx, String text, int x, int y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return;
        if (!available) {
            if (shadow) ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x, y, color);
            else ctx.drawText(MinecraftClient.getInstance().textRenderer, text, x, y, color, false);
            return;
        }
        if (shadow) {
            drawRaw(ctx, text, x + 1, y + 1, 0x70000000);
        }
        drawRaw(ctx, text, x, y, color);
    }

    private static void drawRaw(DrawContext ctx, String text, int x, int y, int color) {
        int baseAlpha = (color >>> 24) & 0xFF;
        if (baseAlpha == 0) baseAlpha = 255;
        int rgb = color & 0xFFFFFF;

        int curX = x;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ' ') {
                curX += metrics.charWidth(' ') + 1;
                continue;
            }
            Glyph g = getGlyph(c);
            for (Span s : g.spans) {
                int a = (s.alpha * baseAlpha) / 255;
                if (a <= 2) continue;
                int argb = (a << 24) | rgb;
                ctx.fill(curX + s.x, y + s.y - 2, curX + s.x + s.len, y + s.y - 1, argb);
            }
            curX += g.width + 1;
        }
    }
}
