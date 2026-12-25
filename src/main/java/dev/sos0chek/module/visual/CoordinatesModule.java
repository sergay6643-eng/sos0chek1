package dev.sos0chek.module.visual;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
public class CoordinatesModule extends Module {
    public CoordinatesModule() { super("Coordinates", "Shows XYZ coordinates", Category.HUD); }
    @Override public void onRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        String text = String.format("XYZ: %d / %d / %d", client.player.getBlockX(), client.player.getBlockY(), client.player.getBlockZ());
        int x = 4, y = 22, width = client.textRenderer.getWidth(text) + 8;
        context.fill(x, y, x + width, y + 14, 0x80000000);
        context.drawTextWithShadow(client.textRenderer, text, x + 4, y + 3, 0xFFFFFFFF);
    }
}