package dev.sos0chek.module.visual;

import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class PotionsHudModule extends Module {
    public PotionsHudModule() {
        super("PotionsHud", "Shows active potion effects with duration", Category.HUD);
    }

    @Override
    public void onRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        Collection<StatusEffectInstance> activeEffects = client.player.getStatusEffects();
        if (activeEffects.isEmpty()) return;

        List<StatusEffectInstance> effects = new ArrayList<>(activeEffects);
        effects.sort(Comparator.comparingInt(StatusEffectInstance::getDuration));

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        int y = screenH - 80 - effects.size() * 12;
        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString();
            Text duration = StatusEffectUtil.getDurationText(effect, 1.0f, 20.0f);
            String text = name + " " + duration.getString();

            int textWidth = client.textRenderer.getWidth(text);
            int x = screenW - textWidth - 4;

            context.fill(x - 2, y - 2, x + textWidth + 2, y + 10, 0x80000000);
            context.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFFFFFF);
            y += 12;
        }
    }
}
