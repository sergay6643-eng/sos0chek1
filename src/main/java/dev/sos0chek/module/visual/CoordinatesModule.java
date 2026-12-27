package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class CoordinatesModule extends HudModule {
    public CoordinatesModule() {
        super("Coordinates", "Shows XYZ coordinates");
        this.x = 8;
        this.y = 30;
    }

    private String getText(MinecraftClient client) {
        if (client.player == null) return "XYZ 0 / 0 / 0";
        return "XYZ " + client.player.getBlockX() + " / " + client.player.getBlockY() + " / " + client.player.getBlockZ();
    }

    @Override
    public int getWidth(MinecraftClient client) {
        return SmoothFont.getWidth(getText(client)) + 12;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return 18;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        String text = getText(client);
        int w = getWidth(client);
        RenderUtils.roundedRect(context, x, y, w, 18, 5, 0xC818181E);
        RenderUtils.roundedOutline(context, x, y, w, 18, 5, 0x18FFFFFF);
        SmoothFont.drawShadow(context, text, x + 6, y + 5, 0xFFE4E4E7);
    }
}
