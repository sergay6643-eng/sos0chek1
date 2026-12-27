package dev.sos0chek.module.visual;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.HudModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class WatermarkModule extends HudModule {
    public WatermarkModule() {
        super("Watermark", "Modern client badge");
        this.x = 8;
        this.y = 8;
    }

    private String getText() {
        return Sos0chekClient.MOD_NAME + " v" + Sos0chekClient.VERSION;
    }

    @Override
    public int getWidth(MinecraftClient client) {
        return SmoothFont.getWidth(getText()) + 18;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return 18;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        int w = getWidth(MinecraftClient.getInstance());
        RenderUtils.roundedRect(context, x, y, w, 18, 5, 0xE618181E);
        RenderUtils.roundedOutline(context, x, y, w, 18, 5, 0x22FFFFFF);
        context.fill(x + 6, y + 6, x + 12, y + 12, 0xFF4F6BFF);
        SmoothFont.drawShadow(context, getText(), x + 16, y + 5, 0xFFFFFFFF);
    }
}
