package dev.sos0chek.mixin;

import dev.sos0chek.module.utility.InventoryPresetModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class InventoryButtonMixin {
    @Shadow protected int x;
    @Shadow protected int y;
    @Shadow protected int backgroundWidth;

    @Inject(method = "init", at = @At("TAIL"))
    private void sos0chek$addButtons(CallbackInfo ci) {
        HandledScreen<?> screen = (HandledScreen<?>) (Object) this;
        ScreenInvoker invoker = (ScreenInvoker) screen;
        MinecraftClient client = MinecraftClient.getInstance();

        int btnW = 78;
        int btnH = 18;
        int bx = this.x + this.backgroundWidth + 6;
        if (bx + btnW > client.getWindow().getScaledWidth() - 4) {
            bx = Math.max(4, this.x - btnW - 6);
        }
        int by = this.y + 6;

        invoker.sos0chek$addDrawableChild(ButtonWidget.builder(
                Text.literal("Save Preset"),
                button -> {
                    if (InventoryPresetModule.INSTANCE != null) {
                        InventoryPresetModule.INSTANCE.savePreset();
                    }
                }
        ).dimensions(bx, by, btnW, btnH).build());

        invoker.sos0chek$addDrawableChild(ButtonWidget.builder(
                Text.literal("Load Preset"),
                button -> {
                    if (InventoryPresetModule.INSTANCE != null) {
                        InventoryPresetModule.INSTANCE.loadPreset();
                    }
                }
        ).dimensions(bx, by + btnH + 4, btnW, btnH).build());
    }
}
