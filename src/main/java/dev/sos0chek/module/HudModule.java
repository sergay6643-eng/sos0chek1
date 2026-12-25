package dev.sos0chek.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudModule extends Module {
    protected int x = 4;
    protected int y = 4;

    public HudModule(String name, String description) {
        super(name, description, Category.HUD);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    public abstract int getWidth(MinecraftClient client);
    public abstract int getHeight(MinecraftClient client);
    public abstract void renderContent(DrawContext context, float tickDelta, boolean editMode);

    @Override
    public void onRender(DrawContext context, float tickDelta) {
        renderContent(context, tickDelta, false);
    }

    public void renderHudEdit(DrawContext context, float tickDelta, boolean hovered, boolean dragging) {
        renderContent(context, tickDelta, true);
        int w = Math.max(1, getWidth(MinecraftClient.getInstance()));
        int h = Math.max(1, getHeight(MinecraftClient.getInstance()));
        int borderColor;
        if (dragging) {
            borderColor = 0xFFFFCC00;
        } else if (hovered) {
            borderColor = 0xFF00FF00;
        } else if (isEnabled()) {
            borderColor = 0xFF00D4FF;
        } else {
            borderColor = 0xFF888888;
        }
        drawBorder(context, x, y, w, h, borderColor);
        if (!isEnabled()) {
            context.fill(x, y, x + w, y + h, 0x55000000);
        }
    }

    protected void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }
}
