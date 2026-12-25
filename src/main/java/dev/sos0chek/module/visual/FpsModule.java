package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsModule extends HudModule {
    public FpsModule() {
        super("FPS", "Shows FPS counter");
        this.x = 4;
        this.y = 40;
    }

    private String getText(MinecraftClient client) {
        return "FPS: " + client.getCurrentFps();
    }

    @Override
    public int getWidth(MinecraftClient client) {
        return client.textRenderer.getWidth(getText(client)) + 8;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return 14;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        String text = getText(client);
        int w = getWidth(client);
        context.fill(x, y, x + w, y + 14, 0x80000000);
        context.drawTextWithShadow(client.textRenderer, text, x + 4, y + 3, 0xFF00D4FF);
    }
}
