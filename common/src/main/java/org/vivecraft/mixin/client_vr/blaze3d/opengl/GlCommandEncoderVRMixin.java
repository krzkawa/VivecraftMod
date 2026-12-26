package org.vivecraft.mixin.client_vr.blaze3d.opengl;

import net.minecraft.util.ARGB;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.opengl.GlCommandEncoder;
import com.mojang.blaze3d.opengl.GlProgram;
import com.mojang.blaze3d.opengl.GlRenderPass;
import com.mojang.blaze3d.systems.RenderPassBackend;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.jspecify.annotations.Nullable;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.vivecraft.client_vr.VRState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.vivecraft.client_vr.extensions.GlCommandEncoderExtension;
import org.vivecraft.client_vr.extensions.GlRenderPassExtension;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;
import org.vivecraft.client_vr.render.multiview.MVGlTexture;
import org.vivecraft.client_vr.render.multiview.MVGlTextureView;

import java.util.Collection;

@Mixin(GlCommandEncoder.class)
public class GlCommandEncoderVRMixin implements GlCommandEncoderExtension {
    @Shadow
    private @Nullable GlProgram lastProgram;

    @Override
    @Unique
    public void vivecraft$resetLastProgram() {
        this.lastProgram = null;
    }

    @Inject(method = "createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalInt;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalDouble;)Lcom/mojang/blaze3d/systems/RenderPassBackend;", at = @At("RETURN"))
    private void vivecraft$markMultiviewPass(
        CallbackInfoReturnable<RenderPassBackend> cir, @Local(argsOnly = true, ordinal = 0) GpuTextureView colorTexture)
    {
        if (colorTexture instanceof MVGlTextureView) {
            ((GlRenderPassExtension) cir.getReturnValue()).vivecraft$setMultiview(true);
        }
    }

    @WrapWithCondition(method = {"finishRenderPass", "clearColorTexture", "clearColorAndDepthTextures*", "clearDepthTexture"}, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_glBindFramebuffer(II)V"), require = 7)
    private boolean vivecraft$keepFramebufferBound(int target, int framebuffer) {
        return framebuffer != 0 || !VRState.VR_RUNNING;
    }

    @Inject(method = "trySetup", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_glUseProgram(I)V", shift = At.Shift.AFTER))
    private void vivecraft$uploadMultiviewUniforms(
        GlRenderPass renderPass, Collection<String> uniforms, CallbackInfoReturnable<Boolean> cir)
    {
        if (((GlRenderPassExtension) renderPass).vivecraft$isMultiview()) {
            MultiviewHelper.uploadEyeUniforms(renderPass.pipeline.program());
        }
    }

    @Inject(method = "clearColorTexture", at = @At("HEAD"), cancellable = true)
    private void vivecraft$clearMultiviewColor(GpuTexture colorTexture, int clearColor, CallbackInfo ci) {
        if (colorTexture instanceof MVGlTexture mvTexture) {
            mvTexture.clearColor(ARGB.redFloat(clearColor), ARGB.greenFloat(clearColor), ARGB.blueFloat(clearColor),
                ARGB.alphaFloat(clearColor));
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
