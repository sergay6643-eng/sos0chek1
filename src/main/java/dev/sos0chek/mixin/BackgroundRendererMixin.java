package dev.sos0chek.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.sos0chek.module.visual.WorldVisualsModule;
import net.minecraft.client.render.BackgroundRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void sos0chek$applyFog(CallbackInfo ci) {
        WorldVisualsModule module = WorldVisualsModule.INSTANCE;
        if (module != null && module.isEnabled()) {
            RenderSystem.setShaderFogStart(module.getFogStart());
            RenderSystem.setShaderFogEnd(module.getFogEnd());
        }
    }
}
