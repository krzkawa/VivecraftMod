package org.vivecraft.mixin.client_vr.blaze3d.systems;

import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;

@Mixin(RenderSystem.class)
public class RenderSystemVRMixin {
    @Inject(method = "setCurrentPipelineCache", at = @At("HEAD"))
    private static void vivecraft$retryMultiview(CallbackInfoReturnable<PipelineCache> cir) {
        // the shaders were reloaded, so the ones that didn't work before might do now
        MultiviewHelper.onPipelinesCleared();
    }
}
