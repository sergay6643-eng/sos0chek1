package dev.sos0chek.mixin;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.utility.ItemCooldownsModule;
import dev.sos0chek.module.utility.ShulkerPreviewModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenOverlayMixin {
    @Shadow protected int x;
    @Shadow protected int y;

    @Inject(method = "render", at = @At("TAIL"))
    private void sos0chek$renderOverlays(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (Sos0chekClient.moduleManager == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        HandledScreen<?> screen = (HandledScreen<?>) (Object) this;

        // 1. Подсветка кулдаунов на слотах
        ItemCooldownsModule cooldowns = Sos0chekClient.moduleManager.getModule(ItemCooldownsModule.class);
        if (cooldowns != null && cooldowns.isEnabled()) {
            for (Slot slot : screen.getScreenHandler().slots) {
                ItemStack stack = slot.getStack();
                if (stack.isEmpty()) continue;

                float progress = client.player.getItemCooldownManager().getCooldownProgress(stack, delta);
                if (progress <= 0.001f) continue;

                int sx = this.x + slot.x;
                int sy = this.y + slot.y;

                int color = RenderUtils.lerpColor(0xFF4ADE80, 0xFFF87171, progress);
                int fillColor = (color & 0xFFFFFF) | 0x88000000;
                context.fill(sx, sy, sx + 16, sy + 16, fillColor);

                int barH = Math.max(1, Math.round(16 * progress));
                context.fill(sx, sy + 16 - barH, sx + 2, sy + 16, (color & 0xFFFFFF) | 0xE0000000);
            }
        }

        // 2. Shulker Preview
        ShulkerPreviewModule shulker = Sos0chekClient.moduleManager.getModule(ShulkerPreviewModule.class);
        if (shulker != null && shulker.isEnabled()) {
            Slot focused = ((HandledScreenMixin) (Object) this).sos0chek$getFocusedSlot();
            if (focused != null) {
                ItemStack stack = focused.getStack();
                if (!stack.isEmpty()) {
                    ContainerComponent container = stack.get(DataComponentTypes.CONTAINER);
                    Block block = Block.getBlockFromItem(stack.getItem());

                    if (container != null && block instanceof ShulkerBoxBlock) {
                        // ИСПРАВЛЕНИЕ: copyTo требует DefaultedList<ItemStack>
                        DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
                        container.copyTo(items);

                        int cols = 9;
                        int rows = 3;
                        int slotSize = 18;
                        int pad = 6;
                        int header = 16;
                        int pw = cols * slotSize + pad * 2;
                        int ph = rows * slotSize + header + pad;

                        int screenW = client.getWindow().getScaledWidth();
                        int screenH = client.getWindow().getScaledHeight();

                        int px = mouseX + 12;
                        int py = mouseY - ph - 12;
                        if (px + pw > screenW - 4) px = screenW - pw - 4;
                        if (px < 4) px = 4;
                        if (py < 4) py = mouseY + 16;
                        if (py + ph > screenH - 4) py = screenH - ph - 4;

                        RenderUtils.roundedRect(context, px, py, pw, ph, 6, 0xF218181E);
                        RenderUtils.roundedOutline(context, px, py, pw, ph, 6, 0xFF4F6BFF);
                        SmoothFont.drawShadow(context, stack.getName().getString(), px + pad, py + 5, 0xFFF4F4F5);

                        for (int i = 0; i < cols * rows; i++) {
                            int sx = px + pad + (i % cols) * slotSize;
                            int sy = py + header + (i / cols) * slotSize;
                            RenderUtils.roundedRect(context, sx, sy, 16, 16, 2, 0xFF14141A);
                            RenderUtils.roundedOutline(context, sx, sy, 16, 16, 2, 0x18FFFFFF);

                            if (i < items.size() && !items.get(i).isEmpty()) {
                                ItemStack s = items.get(i);
                                context.drawItem(s, sx, sy);
                                if (s.getCount() > 1) {
                                    String cnt = String.valueOf(s.getCount());
                                    int cw = SmoothFont.getWidth(cnt);
                                    SmoothFont.drawShadow(context, cnt, sx + 16 - cw - 1, sy + 8, 0xFFFFFFFF);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
