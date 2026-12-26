package org.vivecraft.mixin.client_vr.blaze3d.vulkan;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.backend.api.BackendRenderPipeline;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkPipelineRenderingCreateInfoKHR;
import org.vivecraft.client_vr.render.VRShaders;

import java.nio.IntBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;
import org.vivecraft.client_vr.render.multiview.MVGlTexture;

@Mixin(VulkanRenderPipeline.class)
public class VulkanRenderPipelineVRMixin {

    @WrapOperation(method = "compile", at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VkPipelineRenderingCreateInfoKHR;sType$Default()Lorg/lwjgl/vulkan/VkPipelineRenderingCreateInfoKHR;"), require = 1)
    private static VkPipelineRenderingCreateInfoKHR vivecraft$multiviewViewMask(
        VkPipelineRenderingCreateInfoKHR instance, Operation<VkPipelineRenderingCreateInfoKHR> original)
    {
        VkPipelineRenderingCreateInfoKHR info = original.call(instance);
        if (MultiviewHelper.isCompiling()) {
            info.viewMask((1 << MVGlTexture.VIEWS) - 1);
        }
        return info;
    }

    @WrapOperation(method = "compile", at = @At(value = "INVOKE", target = "Ljava/nio/IntBuffer;put(II)Ljava/nio/IntBuffer;"), require = 1)
    private static IntBuffer vivecraft$srgbAttachment(
        IntBuffer instance, int index, int format, Operation<IntBuffer> original,
        @Local(argsOnly = true) BackendRenderPipeline.CreateInfo pipelineInfo)
    {
        boolean srgb = VRShaders.POST_PROCESSING_SRGB_PIPELINE.getLocation().toString().equals(pipelineInfo.name());
        return original.call(instance, index, srgb ? VK10.VK_FORMAT_R8G8B8A8_SRGB : format);
    }
}
