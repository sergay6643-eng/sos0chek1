package dev.sos0chek.module.visual;

import dev.sos0chek.module.HudModule;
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
        this.x = 200;
        this.y = 120;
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
        if (armor.isEmpty()) return 80;
        return Math.max(80, armor.size() * 18 + 8);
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
        int h = getHeight(client);

        context.fill(x, y, x + w, y + h, 0x80000000);

        if (armor.isEmpty()) {
            if (editMode) {
                context.drawTextWithShadow(client.textRenderer, "ArmorHud", x + 4, y + 6, 0xFFAAAAAA);
            }
            return;
        }

        int startX = x + 4;
        int startY = y + 3;
        for (int i = 0; i < armor.size(); i++) {
            ItemStack stack = armor.get(i);
            context.drawItem(stack, startX + i * 18, startY);
            if (stack.isDamageable()) {
                int max = stack.getMaxDamage();
                int dmg = stack.getDamage();
                float ratio = 1.0f - (float) dmg / max;
                int color = ratio > 0.5f ? 0xFF00FF00 : ratio > 0.25f ? 0xFFFFFF00 : 0xFFFF0000;
                context.fill(startX + i * 18, startY + 17,
                        startX + i * 18 + (int) (16 * ratio), startY + 18, color);
            }
        }
    }
}
