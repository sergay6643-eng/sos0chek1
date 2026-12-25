package dev.sos0chek.module.visual;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
public class FpsModule extends Module {
    public FpsModule() { super("FPS", "Shows FPS counter", Category.HUD); }
    @Override public void onRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        String text = "FPS: " + client.getCurrentFps();
        int x = 4, y = 40, width = client.textRenderer.getWidth(text) + 8;
        context.fill(x, y, x + width, y + 14, 0x80000000);
        context.drawTextWithShadow(client.textRenderer, text, x + 4, y + 3, 0xFF00D4FF);
    }
}