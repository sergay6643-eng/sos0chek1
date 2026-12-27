package dev.sos0chek.module.visual;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.HudModule;
import dev.sos0chek.module.Module;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;

public class ArrayListModule extends HudModule {
    public ArrayListModule() {
        super("ArrayList", "Shows enabled modules");
        this.x = 320;
        this.y = 10;
    }

    private List<Module> getActive() {
        return Sos0chekClient.moduleManager.getModules().stream()
                .filter(m -> m.isEnabled() && m != this)
                .sorted(Comparator.comparingInt((Module m) -> -SmoothFont.getWidth(m.getName())))
                .toList();
    }

    @Override
    public int getWidth(MinecraftClient client) {
        List<Module> active = getActive();
        if (active.isEmpty()) return 86;
        int max = 0;
        for (Module m : active) max = Math.max(max, SmoothFont.getWidth(m.getName()));
        return max + 18;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        List<Module> active = getActive();
        return active.isEmpty() ? 20 : active.size() * 15 + 6;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        List<Module> active = getActive();
        int w = getWidth(client);
        int h = getHeight(client);

        RenderUtils.roundedRect(context, x, y, w, h, 7, 0xC818181E);
        RenderUtils.roundedOutline(context, x, y, w, h, 7, 0x18FFFFFF);

        if (active.isEmpty()) {
            if (editMode) SmoothFont.drawShadow(context, "ArrayList", x + 8, y + 6, 0xFF888899);
            return;
        }

        RenderUtils.roundedRect(context, x + w - 3, y + 4, 2, h - 8, 1, 0xFF4F6BFF);
        int rowY = y + 4;
        for (Module m : active) {
            String name = m.getName();
            int tw = SmoothFont.getWidth(name);
            SmoothFont.drawShadow(context, name, x + w - tw - 8, rowY, 0xFFE4E4E7);
            rowY += 15;
        }
    }
}
