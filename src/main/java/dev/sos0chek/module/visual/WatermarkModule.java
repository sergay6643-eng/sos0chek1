package dev.sos0chek.module.visual;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class WatermarkModule extends HudModule {
    public WatermarkModule() {
        super("Watermark", "Shows client watermark");
        this.x = 4;
        this.y = 4;
    }

    private String getText() {
        return Sos0chekClient.MOD_NAME + " v" + Sos0chekClient.VERSION;
    }

    @Override
    public int getWidth(MinecraftClient client) {
        return client.textRenderer.getWidth(getText()) + 8;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return 14;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        String text = getText();
        int w = getWidth(client);
        context.fill(x, y, x + w, y + 14, 0x80000000);
        context.fill(x, y, x + 2, y + 14, 0xFF00D4FF);
        context.drawTextWithShadow(client.textRenderer, text, x + 5, y + 3, 0xFF00D4FF);
    }
}
