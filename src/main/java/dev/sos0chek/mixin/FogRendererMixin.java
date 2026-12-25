package dev.sos0chek.mixin;

import dev.sos0chek.module.visual.WorldVisualsModule;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.render.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {

    @Inject(method = "setupFog", at = @At("RETURN"), cancellable = true)
    private void sos0chek$onSetupFog(CallbackInfoReturnable<FogData> cir) {
        WorldVisualsModule module = WorldVisualsModule.INSTANCE;
        if (module == null || !module.isEnabled()) return;

        FogData fog = cir.getReturnValue();
        if (fog == null) return;

        fog.environmentalStart = module.getFogStart();
        fog.environmentalEnd = module.getFogEnd();
    }
}
