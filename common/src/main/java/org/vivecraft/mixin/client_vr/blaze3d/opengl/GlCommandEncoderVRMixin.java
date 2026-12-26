package org.vivecraft.mixin.client_vr.blaze3d.opengl;

import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.renderpearl.backend.opengl.GlCommandEncoder;
import com.mojang.renderpearl.api.textures.GpuTexture;
import org.joml.Vector4fc;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.vivecraft.client_vr.VRState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vivecraft.client_vr.render.multiview.MVGlTexture;


@Mixin(GlCommandEncoder.class)
public class GlCommandEncoderVRMixin {
    @WrapWithCondition(method = {"submitRenderPass", "clearColorTexture", "clearColorAndDepthTextures", "clearDepthTexture", "clearStencilTexture"}, at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;_glBindFramebuffer(II)V"), require = 6)
    private boolean vivecraft$keepFramebufferBound(GlStateManager instance, int target, int framebuffer) {
        return framebuffer != 0 || !VRState.VR_RUNNING;
    }

    @Inject(method = "clearColorTexture", at = @At("HEAD"), cancellable = true)
    private void vivecraft$clearMultiviewColor(GpuTexture colorTexture, Vector4fc clearColor, CallbackInfo ci) {
        if (colorTexture instanceof MVGlTexture mvTexture) {
            mvTexture.clearColor(clearColor.get(0), clearColor.get(1), clearColor.get(2), clearColor.get(3));
            ci.cancel();
        }
    }

    @Inject(method = "clearDepthTexture", at = @At("HEAD"), cancellable = true)
    private void vivecraft$clearMultiviewDepth(GpuTexture texture, double depth, CallbackInfo ci) {
        if (texture instanceof MVGlTexture mvTexture) {
            mvTexture.clearDepth(depth);
            ci.cancel();
        }
    }
}
