package dev.sos0chek.module.visual;
import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
public class WatermarkModule extends Module {
    public WatermarkModule() { super("Watermark", "Shows client watermark", Category.HUD); }
    @Override public void onRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        String text = Sos0chekClient.MOD_NAME + " v" + Sos0chekClient.VERSION;
        int x = 4, y = 4, width = client.textRenderer.getWidth(text) + 8;
        context.fill(x, y, x + width, y + 14, 0x80000000);
        context.fill(x, y, x + 2, y + 14, 0xFF00D4FF);
        context.drawTextWithShadow(client.textRenderer, text, x + 5, y + 3, 0xFF00D4FF);
    }
}