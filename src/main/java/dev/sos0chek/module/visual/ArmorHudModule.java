package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArmorHudModule extends HudModule {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public ArmorHudModule() {
        super("ArmorHud", "Shows armor durability");
        this.x = 8;
        this.y = 100;
    }

    private List<ItemStack> getArmor(MinecraftClient client) {
        List<ItemStack> list = new ArrayList<>();
        if (client.player == null) return list;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (!stack.isEmpty()) list.add(stack);
        }
        return list;
    }

    @Override
    public int getWidth(MinecraftClient client) {
        List<ItemStack> armor = getArmor(client);
        if (armor.isEmpty()) return 76;
        return Math.max(76, armor.size() * 20 + 10);
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return 24;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;
        List<ItemStack> armor = getArmor(client);
        int w = getWidth(client);

        RenderUtils.roundedRect(context, x, y, w, 24, 5, 0xC818181E);
        RenderUtils.roundedOutline(context, x, y, w, 24, 5, 0x18FFFFFF);

        if (armor.isEmpty()) {
            if (editMode) SmoothFont.drawShadow(context, "Armor", x + 6, y + 7, 0xFF888899);
            return;
        }

        int startX = x + 5;
        int startY = y + 3;
        for (int i = 0; i < armor.size(); i++) {
            ItemStack stack = armor.get(i);
            context.drawItem(stack, startX + i * 20, startY);
            if (stack.isDamageable()) {
                int max = stack.getMaxDamage();
                int dmg = stack.getDamage();
                float ratio = 1.0f - (float) dmg / max;
                int color = ratio > 0.5f ? 0xFF4ADE80 : ratio > 0.25f ? 0xFFFACC15 : 0xFFF87171;
                context.fill(startX + i * 20, startY + 17, startX + i * 20 + Math.max(1, (int) (16 * ratio)), startY + 19, color);
            }
        }
    }
}
