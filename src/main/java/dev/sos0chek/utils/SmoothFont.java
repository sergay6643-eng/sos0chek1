package dev.sos0chek.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class SmoothFont {
    private SmoothFont() {}

    private static net.minecraft.client.font.TextRenderer tr() {
        return MinecraftClient.getInstance().textRenderer;
    }

    public static int getHeight() {
        return 9;
    }

    public static int getWidth(String text) {
        return text == null ? 0 : tr().getWidth(text);
    }

    public static void draw(DrawContext ctx, String text, int x, int y, int color) {
        if (text == null || text.isEmpty()) return;
        ctx.drawText(tr(), text, x, y, color, false);
    }

    public static void drawShadow(DrawContext ctx, String text, int x, int y, int color) {
        if (text == null || text.isEmpty()) return;
        ctx.drawTextWithShadow(tr(), text, x, y, color);
    }

    public static void drawCentered(DrawContext ctx, String text, int centerX, int y, int color) {
        if (text == null || text.isEmpty()) return;
        int w = tr().getWidth(text);
        ctx.drawTextWithShadow(tr(), text, centerX - w / 2, y, color);
    }
}
