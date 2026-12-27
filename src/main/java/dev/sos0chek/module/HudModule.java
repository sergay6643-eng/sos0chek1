package dev.sos0chek.module;

import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudModule extends Module {
    protected int x = 8;
    protected int y = 8;
    protected final Slider scaleSlider;

    public HudModule(String name, String description) {
        super(name, description, Category.HUD);
        this.scaleSlider = addSlider("Scale", 0.5f, 2.0f, 0.1f, 1.0f);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    public float getScale() {
        return scaleSlider.getValue();
    }

    public int getVisualWidth(MinecraftClient client) {
        return Math.max(1, Math.round(getWidth(client) * getScale()));
    }

    public int getVisualHeight(MinecraftClient client) {
        return Math.max(1, Math.round(getHeight(client) * getScale()));
    }

    public abstract int getWidth(MinecraftClient client);
    public abstract int getHeight(MinecraftClient client);
    public abstract void renderContent(DrawContext context, float tickDelta, boolean editMode);

    private void applyScale(DrawContext context, float scale) {
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(x, y);
        context.getMatrices().scale(scale, scale);
        context.getMatrices().translate(-x, -y);
    }

    @Override
    public void onRender(DrawContext context, float tickDelta) {
        float scale = getScale();
        if (Math.abs(scale - 1.0f) > 0.001f) {
            applyScale(context, scale);
            renderContent(context, tickDelta, false);
            context.getMatrices().popMatrix();
        } else {
            renderContent(context, tickDelta, false);
        }
    }

    public void renderHudEdit(DrawContext context, float tickDelta, boolean hovered, boolean dragging) {
        MinecraftClient client = MinecraftClient.getInstance();
        int vw = getVisualWidth(client);
        int vh = getVisualHeight(client);
        float scale = getScale();

        if (Math.abs(scale - 1.0f) > 0.001f) {
            applyScale(context, scale);
            renderContent(context, tickDelta, true);
            context.getMatrices().popMatrix();
        } else {
            renderContent(context, tickDelta, true);
        }

        int borderColor;
        if (dragging) borderColor = 0xFF4F6BFF;
        else if (hovered) borderColor = 0xFF4ADE80;
        else if (isEnabled()) borderColor = 0xFF4F6BFF;
        else borderColor = 0xFF52525B;

        RenderUtils.roundedOutline(context, x, y, vw, vh, 5, borderColor);

        if (hovered || dragging) {
            String pos = x + ", " + y + "  (" + String.format("%.1fx", scale) + ")";
            int pw = SmoothFont.getWidth(pos) + 8;
            int px = x;
            int py = Math.max(0, y - 13);
            RenderUtils.roundedRect(context, px, py, pw, 12, 3, 0xFF4F6BFF);
            SmoothFont.drawShadow(context, pos, px + 4, py + 2, 0xFFFFFFFF);
        }
    }
}
