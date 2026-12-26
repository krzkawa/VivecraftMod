package org.vivecraft.mixin.client_vr.blaze3d.frontend;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.frontend.FrontendCommandEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.vivecraft.client_vr.extensions.MultiviewPassExtension;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;

@Mixin(FrontendCommandEncoder.class)
public class FrontendCommandEncoderVRMixin {
    @WrapOperation(method = {
        "createRenderPass(Lcom/mojang/renderpearl/api/commands/RenderPassDescriptor;)Lcom/mojang/renderpearl/api/commands/RenderPass;",
        "verifyColorTexture", "verifyDepthTexture", "copyTextureToTexture"
    }, at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/textures/GpuTexture;getDepthOrLayers()I"), require = 5)
    private int vivecraft$allowMultiviewTextures(GpuTexture texture, Operation<Integer> original) {
        return MultiviewHelper.isMultiviewTexture(texture) ? 1 : original.call(texture);
    }

    @Inject(method = "createRenderPass(Lcom/mojang/renderpearl/api/commands/RenderPassDescriptor;)Lcom/mojang/renderpearl/api/commands/RenderPass;", at = @At("RETURN"))
    private void vivecraft$markMultiviewPass(
        RenderPassDescriptor descriptor, CallbackInfoReturnable<RenderPass> cir)
    {
        if (MultiviewHelper.isMultiviewPass(descriptor) &&
            cir.getReturnValue() instanceof MultiviewPassExtension extension)
        {
            extension.vivecraft$enableMultiview();
        }
    }
}
