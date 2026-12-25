package dev.sos0chek.mixin;

import dev.sos0chek.module.visual.WorldVisualsModule;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public class BiomeMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void sos0chek$getSkyColor(CallbackInfoReturnable<Integer> cir) {
        WorldVisualsModule module = WorldVisualsModule.INSTANCE;
        if (module != null && module.isEnabled()) {
            cir.setReturnValue(module.getSkyColorInt());
        }
    }
}
