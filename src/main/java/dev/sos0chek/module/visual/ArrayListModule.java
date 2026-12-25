package dev.sos0chek.module.visual;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.HudModule;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;

public class ArrayListModule extends HudModule {
    public ArrayListModule() {
        super("ArrayList", "Shows enabled modules");
        this.x = 300;
        this.y = 4;
    }

    private List<Module> getActive(MinecraftClient client) {
        return Sos0chekClient.moduleManager.getModules().stream()
                .filter(m -> m.isEnabled() && m != this)
                .sorted(Comparator.comparingInt((Module m) -> client.textRenderer.getWidth(m.getName())).reversed())
                .toList();
    }

    @Override
    public int getWidth(MinecraftClient client) {
        List<Module> active = getActive(client);
        if (active.isEmpty()) return 80;
        int max = 0;
        for (Module m : active) {
            max = Math.max(max, client.textRenderer.getWidth(m.getName()));
        }
        return max + 10;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        List<Module> active = getActive(client);
        if (active.isEmpty()) return 16;
        return active.size() * 12 + 2;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        List<Module> active = getActive(client);
        int w = getWidth(client);
        int h = getHeight(client);

        context.fill(x, y, x + w, y + h, 0x80000000);

        if (active.isEmpty()) {
            if (editMode) {
                context.drawTextWithShadow(client.textRenderer, "ArrayList", x + 4, y + 4, 0xFFAAAAAA);
            }
            return;
        }

        context.fill(x + w - 2, y, x + w, y + h, 0xFF00D4FF);
        int rowY = y + 1;
        for (Module m : active) {
            context.drawTextWithShadow(client.textRenderer, m.getName(), x + 3, rowY, 0xFF00D4FF);
            rowY += 12;
        }
    }
}
