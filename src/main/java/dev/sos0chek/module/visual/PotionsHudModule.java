package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PotionsHudModule extends HudModule {
    public PotionsHudModule() {
        super("PotionsHud", "Shows active potion effects with duration");
        this.x = 300;
        this.y = 100;
    }

    private List<StatusEffectInstance> getEffects(MinecraftClient client) {
        List<StatusEffectInstance> list = new ArrayList<>();
        if (client.player == null) return list;
        list.addAll(client.player.getStatusEffects());
        list.sort(Comparator.comparingInt(StatusEffectInstance::getDuration));
        return list;
    }

    private String formatEffect(StatusEffectInstance effect) {
        String name = Text.translatable(effect.getTranslationKey()).getString();
        int ticks = effect.getDuration();
        String dur;
        if (ticks < 0) {
            dur = "**:**";
        } else {
            int totalSeconds = ticks / 20;
            dur = String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
        }
        return name + " " + dur;
    }

    @Override
    public int getWidth(MinecraftClient client) {
        List<StatusEffectInstance> effects = getEffects(client);
        if (effects.isEmpty()) return 90;
        int max = 0;
        for (StatusEffectInstance e : effects) {
            max = Math.max(max, client.textRenderer.getWidth(formatEffect(e)));
        }
        return max + 8;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        List<StatusEffectInstance> effects = getEffects(client);
        if (effects.isEmpty()) return 16;
        return effects.size() * 12 + 2;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        List<StatusEffectInstance> effects = getEffects(client);
        int w = getWidth(client);
        int h = getHeight(client);

        context.fill(x, y, x + w, y + h, 0x80000000);

        if (effects.isEmpty()) {
            if (editMode) {
                context.drawTextWithShadow(client.textRenderer, "PotionsHud", x + 4, y + 4, 0xFFAAAAAA);
            }
            return;
        }

        int rowY = y + 1;
        for (StatusEffectInstance effect : effects) {
            String text = formatEffect(effect);
            context.drawTextWithShadow(client.textRenderer, text, x + 4, rowY, 0xFFFFFFFF);
            rowY += 12;
        }
    }
}
