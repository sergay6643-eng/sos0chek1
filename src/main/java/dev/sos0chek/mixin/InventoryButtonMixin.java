package dev.sos0chek.mixin;

import dev.sos0chek.module.utility.InventoryPresetModule;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class InventoryButtonMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void sos0chek$addButtons(CallbackInfo ci) {
        HandledScreen<?> screen = (HandledScreen<?>) (Object) this;
        ScreenInvoker invoker = (ScreenInvoker) screen;

        invoker.sos0chek$addDrawableChild(ButtonWidget.builder(
                Text.literal("Save Preset"),
                button -> {
                    if (InventoryPresetModule.INSTANCE != null) {
                        InventoryPresetModule.INSTANCE.savePreset();
                    }
                }
        ).dimensions(10, 10, 80, 20).build());

        invoker.sos0chek$addDrawableChild(ButtonWidget.builder(
                Text.literal("Load Preset"),
                button -> {
                    if (InventoryPresetModule.INSTANCE != null) {
                        InventoryPresetModule.INSTANCE.loadPreset();
                    }
                }
        ).dimensions(10, 32, 80, 20).build());
    }
}
