package dev.sos0chek.module;

import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudModule extends Module {
    protected int x = 10;
    protected int y = 10;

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
        int w = Math.max(1, getWidth(MinecraftClient.getInstance()));
        int h = Math.max(1, getHeight(MinecraftClient.getInstance()));

        RenderUtils.roundedRect(context, x, y, w, h, 6, 0xAA16161C);
        renderContent(context, tickDelta, true);

        int borderColor;
        if (dragging) borderColor = 0xFF4F6BFF;
        else if (hovered) borderColor = 0xFF4ADE80;
        else if (isEnabled()) borderColor = 0xFF4F6BFF;
        else borderColor = 0xFF52525B;

        RenderUtils.roundedOutline(context, x, y, w, h, 6, borderColor);

        if (hovered || dragging) {
            String pos = x + ", " + y;
            int pw = SmoothFont.getWidth(pos) + 10;
            int px = x + w - pw;
            int py = y - 14;
            RenderUtils.roundedRect(context, px, py, pw, 12, 4, 0xFF4F6BFF);
            SmoothFont.drawShadow(context, pos, px + 5, py + 2, 0xFFFFFFFF);
        }
    }
}
