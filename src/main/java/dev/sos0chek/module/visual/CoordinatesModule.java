package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class CoordinatesModule extends HudModule {
    public CoordinatesModule() {
        super("Coordinates", "Shows XYZ coordinates");
        this.x = 4;
        this.y = 22;
    }

    private String getText(MinecraftClient client) {
        if (client.player == null) return "XYZ: 0 / 0 / 0";
        return String.format("XYZ: %d / %d / %d",
                client.player.getBlockX(),
                client.player.getBlockY(),
                client.player.getBlockZ());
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
        context.drawTextWithShadow(client.textRenderer, text, x + 4, y + 3, 0xFFFFFFFF);
    }
}
