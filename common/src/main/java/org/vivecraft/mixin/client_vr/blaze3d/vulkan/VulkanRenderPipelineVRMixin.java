package org.vivecraft.mixin.client_vr.blaze3d.vulkan;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.backend.vulkan.RenderPassCache;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.vivecraft.client_vr.extensions.vulkan.VulkanDeviceExtension;
import org.vivecraft.client_vr.render.VRShaders;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;

@Mixin(VulkanRenderPipeline.class)
public class VulkanRenderPipelineVRMixin {

    /**
     * a pipeline can only be used in render passes of the same variant
     */
    @WrapOperation(method = "compile", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanDevice;renderpassCache()Lcom/mojang/renderpearl/backend/vulkan/RenderPassCache;"), require = 1)
    private static RenderPassCache vivecraft$renderPassVariant(
        VulkanDevice instance, Operation<RenderPassCache> original,
        @Local(argsOnly = true) CompiledRenderPipeline.CreateInfo pipelineInfo)
    {
        boolean srgb = VRShaders.POST_PROCESSING_SRGB_PIPELINE.getLocation().toString().equals(pipelineInfo.name());
        if (MultiviewHelper.isCompiling() || srgb) {
            return ((VulkanDeviceExtension) instance).vivecraft$getRenderPassCache(MultiviewHelper.isCompiling(), srgb);
        }
        return original.call(instance);
    }
}
