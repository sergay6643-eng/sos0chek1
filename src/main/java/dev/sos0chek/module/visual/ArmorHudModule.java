package dev.sos0chek.module.visual;

import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArmorHudModule extends Module {
    public ArmorHudModule() {
        super("ArmorHud", "Shows armor durability", Category.HUD);
    }

    @Override
    public void onRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        List<ItemStack> armor = new ArrayList<>();
        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };
        for (EquipmentSlot slot : slots) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (!stack.isEmpty()) armor.add(stack);
        }
        if (armor.isEmpty()) return;

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        int totalWidth = armor.size() * 18;
        int x = (screenW - totalWidth) / 2;
        int y = screenH - 80;

        context.fill(x - 4, y - 4, x + totalWidth + 4, y + 22, 0x80000000);

        for (int i = 0; i < armor.size(); i++) {
            ItemStack stack = armor.get(i);
            context.drawItem(stack, x + i * 18, y);

            if (stack.isDamageable()) {
                int max = stack.getMaxDamage();
                int dmg = stack.getDamage();
                float ratio = 1.0f - (float) dmg / max;
                int color = ratio > 0.5f ? 0xFF00FF00
                        : ratio > 0.25f ? 0xFFFFFF00
                        : 0xFFFF0000;
                context.fill(x + i * 18, y + 18,
                        x + i * 18 + (int) (16 * ratio), y + 19, color);
            }
        }
    }
}
