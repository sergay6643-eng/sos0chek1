package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsModule extends HudModule {
    public FpsModule() {
        super("FPS", "Shows FPS counter");
        this.x = 10;
        this.y = 62;
    }

    private String getText(MinecraftClient client) {
        return "FPS  " + client.getCurrentFps();
    }

    @Override
    public int getWidth(MinecraftClient client) {
        return SmoothFont.getWidth(getText(client)) + 18;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return 20;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        String text = getText(client);
        int w = getWidth(client);

        RenderUtils.roundedRect(context, x, y, w, 20, 6, 0xC818181E);
        RenderUtils.roundedOutline(context, x, y, w, 20, 6, 0x18FFFFFF);
        SmoothFont.drawShadow(context, text, x + 9, y + 5, 0xFF93C5FD);
    }
}
