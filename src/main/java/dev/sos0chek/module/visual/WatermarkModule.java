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
        this.x = 10;
        this.y = 10;
    }

    private String getText() {
        return Sos0chekClient.MOD_NAME + "  v" + Sos0chekClient.VERSION;
    }

    @Override
    public int getWidth(MinecraftClient client) {
        return SmoothFont.getWidth(getText()) + 26;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return 20;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        int w = getWidth(MinecraftClient.getInstance());
        RenderUtils.shadow(context, x, y, w, 20, 7, 0x55000000);
        RenderUtils.roundedRect(context, x, y, w, 20, 7, 0xD818181E);
        RenderUtils.roundedOutline(context, x, y, w, 20, 7, 0x22FFFFFF);

        // Accent dot
        RenderUtils.roundedRect(context, x + 7, y + 7, 6, 6, 3, 0xFF4F6BFF);

        SmoothFont.drawShadow(context, getText(), x + 17, y + 5, 0xFFF4F4F5);
    }
}
