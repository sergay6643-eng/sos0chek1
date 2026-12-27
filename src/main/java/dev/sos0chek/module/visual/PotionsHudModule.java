package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.StatusEffectSpriteManager;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PotionsHudModule extends HudModule {
    private static final int LOW_TIME_TICKS = 200; // 10 секунд
    private static final int ICON_SIZE = 16;
    private static final int ROW_HEIGHT = 18;
    private static final int PADDING = 6;

    private static StatusEffectSpriteManager spriteManager;

    public PotionsHudModule() {
        super("PotionsHud", "Shows active potion effects with icons");
        this.x = 8;
        this.y = 130;
    }

    private static StatusEffectSpriteManager getSpriteManager(MinecraftClient client) {
        if (spriteManager == null) {
            spriteManager = new StatusEffectSpriteManager(client.getTextureManager());
        }
        return spriteManager;
    }

    private List<StatusEffectInstance> getEffects(MinecraftClient client) {
        List<StatusEffectInstance> list = new ArrayList<>();
        if (client.player == null) return list;
        list.addAll(client.player.getStatusEffects());
        list.sort(Comparator.comparingInt(StatusEffectInstance::getDuration));
        return list;
    }

    private String getEffectName(StatusEffectInstance effect) {
        return Text.translatable(effect.getTranslationKey()).getString();
    }

    private String getDurationText(StatusEffectInstance effect) {
        int ticks = effect.getDuration();
        if (ticks < 0) return "**:**";
        int totalSeconds = ticks / 20;
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    @Override
    public int getWidth(MinecraftClient client) {
        List<StatusEffectInstance> effects = getEffects(client);
        if (effects.isEmpty()) return 90;

        int maxWidth = 0;
        for (StatusEffectInstance effect : effects) {
            int nameW = SmoothFont.getWidth(getEffectName(effect));
            int durW = SmoothFont.getWidth(getDurationText(effect));
            int total = PADDING + ICON_SIZE + 4 + nameW + 6 + durW + PADDING;
            maxWidth = Math.max(maxWidth, total);
        }
        return Math.max(90, maxWidth);
    }

    @Override
    public int getHeight(MinecraftClient client) {
        List<StatusEffectInstance> effects = getEffects(client);
        return effects.isEmpty() ? 18 : effects.size() * ROW_HEIGHT + 4;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;

        List<StatusEffectInstance> effects = getEffects(client);
        int w = getWidth(client);
        int h = getHeight(client);

        RenderUtils.roundedRect(context, x, y, w, h, 5, 0xC818181E);
        RenderUtils.roundedOutline(context, x, y, w, h, 5, 0x18FFFFFF);

        if (effects.isEmpty()) {
            if (editMode) SmoothFont.drawShadow(context, "Potions", x + 6, y + 5, 0xFF888899);
            return;
        }

        StatusEffectSpriteManager manager = getSpriteManager(client);
        int rowY = y + 2;

        for (StatusEffectInstance effect : effects) {
            int ticks = effect.getDuration();
            boolean lowTime = ticks > 0 && ticks <= LOW_TIME_TICKS;

            int textColor = lowTime ? 0xFFFF5555 : 0xFFE4E4E7;
            int durColor = lowTime ? 0xFFFF5555 : 0xFFA1A1AA;

            // Yarn 1.21.11: getSprite принимает StatusEffect, а не RegistryEntry
            StatusEffect effectType = effect.getEffectType().value();
            Sprite sprite = manager.getSprite(effectType);
            if (sprite != null) {
                context.drawSpriteStretched(
                        RenderPipelines.GUI_TEXTURED,
                        sprite,
                        x + PADDING,
                        rowY + 1,
                        ICON_SIZE,
                        ICON_SIZE
                );
            }

            String name = getEffectName(effect);
            String dur = getDurationText(effect);

            int nameX = x + PADDING + ICON_SIZE + 4;
            int nameY = rowY + 4;
            SmoothFont.drawShadow(context, name, nameX, nameY, textColor);

            int durW = SmoothFont.getWidth(dur);
            int durX = x + w - PADDING - durW;
            SmoothFont.drawShadow(context, dur, durX, nameY, durColor);

            int barColor = lowTime ? 0xFFFF5555 : 0xFF4F6BFF;
            context.fill(x + 2, rowY + 4, x + 4, rowY + ROW_HEIGHT - 3, barColor);

            rowY += ROW_HEIGHT;
        }
    }
}
