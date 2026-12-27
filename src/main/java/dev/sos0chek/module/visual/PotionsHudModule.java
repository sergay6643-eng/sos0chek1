package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PotionsHudModule extends HudModule {
    public PotionsHudModule() {
        super("PotionsHud", "Shows active potion effects");
        this.x = 240;
        this.y = 60;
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
        if (ticks < 0) dur = "**:**";
        else {
            int s = ticks / 20;
            dur = String.format("%d:%02d", s / 60, s % 60);
        }
        return name + "  " + dur;
    }

    @Override
    public int getWidth(MinecraftClient client) {
        List<StatusEffectInstance> effects = getEffects(client);
        if (effects.isEmpty()) return 100;
        int max = 0;
        for (StatusEffectInstance e : effects) max = Math.max(max, SmoothFont.getWidth(formatEffect(e)));
        return max + 18;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        List<StatusEffectInstance> effects = getEffects(client);
        return effects.isEmpty() ? 20 : effects.size() * 16 + 8;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        List<StatusEffectInstance> effects = getEffects(client);
        int w = getWidth(client);
        int h = getHeight(client);

        RenderUtils.roundedRect(context, x, y, w, h, 8, 0xC818181E);
        RenderUtils.roundedOutline(context, x, y, w, h, 8, 0x18FFFFFF);

        if (effects.isEmpty()) {
            if (editMode) SmoothFont.drawShadow(context, "PotionsHud", x + 8, y + 6, 0xFF888899);
            return;
        }

        int rowY = y + 5;
        for (StatusEffectInstance e : effects) {
            RenderUtils.roundedRect(context, x + 6, rowY + 2, 4, 4, 2, 0xFF4F6BFF);
            SmoothFont.drawShadow(context, formatEffect(e), x + 14, rowY, 0xFFE4E4E7);
            rowY += 16;
        }
    }
}
