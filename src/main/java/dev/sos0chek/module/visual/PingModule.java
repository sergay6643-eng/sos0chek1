package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class PingModule extends HudModule {
    public PingModule() {
        super("Ping", "Shows server ping");
        this.x = 4;
        this.y = 58;
    }

    private String getText(MinecraftClient client) {
        int ping = 0;
        if (client.player != null && client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        return "Ping: " + ping + "ms";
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
        if (!editMode && (client.player == null || client.getNetworkHandler() == null)) return;
        String text = getText(client);
        int w = getWidth(client);
        context.fill(x, y, x + w, y + 14, 0x80000000);
        context.drawTextWithShadow(client.textRenderer, text, x + 4, y + 3, 0xFFFFFFFF);
    }
}
