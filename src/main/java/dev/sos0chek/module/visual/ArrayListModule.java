package dev.sos0chek.module.visual;
import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.List;
public class ArrayListModule extends Module {
    public ArrayListModule() { super("ArrayList", "Shows enabled modules", Category.HUD); }
    @Override public void onRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        List<Module> active = Sos0chekClient.moduleManager.getModules().stream()
                .filter(m -> m.isEnabled() && m != this)
                .sorted((a, b) -> Integer.compare(client.textRenderer.getWidth(b.getName()), client.textRenderer.getWidth(a.getName())))
                .toList();
        int y = 4;
        int screenW = client.getWindow().getScaledWidth();
        for (Module m : active) {
            String name = m.getName();
            int w = client.textRenderer.getWidth(name);
            int x = screenW - w - 6;
            context.fill(x - 4, y - 1, screenW - 2, y + 11, 0x80000000);
            context.fill(screenW - 4, y - 1, screenW - 2, y + 11, 0xFF00D4FF);
            context.drawTextWithShadow(client.textRenderer, name, x, y, 0xFF00D4FF);
            y += 12;
        }
    }
}