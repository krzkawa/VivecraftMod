package org.vivecraft.mixin.client_vr.blaze3d.opengl;

import com.mojang.blaze3d.opengl.DirectStateAccess;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.opengl.GlTextureView;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;

@Mixin(GlTextureView.class)
public class GlTextureViewVRMixin {

    /**
     * views of multiview textures and of single swapchain layers need other attachment calls than a 2D texture
     */
    @Inject(method = "createFbo", at = @At("HEAD"), cancellable = true, require = 1)
    private void vivecraft$createLayeredFbo(
        DirectStateAccess dsa, int depthId, CallbackInfoReturnable<Integer> cir)
    {
        GpuTextureView self = (GpuTextureView) (Object) this;
        int fbo = MultiviewHelper.createLayeredFbo((GlTexture) self.texture(), self.baseMipLevel(), depthId);
        if (fbo != -1) {
            cir.setReturnValue(fbo);
        }
    }
}
