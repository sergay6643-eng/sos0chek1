package dev.sos0chek.module.visual;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
public class PingModule extends Module {
    public PingModule() { super("Ping", "Shows server ping", Category.HUD); }
    @Override public void onRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null) return;
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        int ping = entry != null ? entry.getLatency() : 0;
        String text = "Ping: " + ping + "ms";
        int x = 4, y = 58, width = client.textRenderer.getWidth(text) + 8;
        context.fill(x, y, x + width, y + 14, 0x80000000);
        context.drawTextWithShadow(client.textRenderer, text, x + 4, y + 3, 0xFFFFFFFF);
    }
}