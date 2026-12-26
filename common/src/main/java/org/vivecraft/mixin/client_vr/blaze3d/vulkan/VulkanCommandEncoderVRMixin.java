package org.vivecraft.mixin.client_vr.blaze3d.vulkan;

import org.vivecraft.client_vr.render.helpers.graphics.vulkan.ExternalVulkanRenderTarget;
import org.vivecraft.client_vr.extensions.vulkan.VulkanDeviceExtension;
import org.lwjgl.vulkan.VkImageSubresourceLayers;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.RenderPassCache;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;

@Mixin(VulkanCommandEncoder.class)
public class VulkanCommandEncoderVRMixin {

    @WrapOperation(method = "createRenderPass", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanDevice;renderpassCache()Lcom/mojang/renderpearl/backend/vulkan/RenderPassCache;"), require = 1)
    private RenderPassCache vivecraft$renderPassVariant(
        VulkanDevice instance, Operation<RenderPassCache> original,
        @Local(argsOnly = true) RenderPassDescriptor descriptor)
    {
        boolean multiview = MultiviewHelper.isMultiviewPass(descriptor);
        boolean srgb = ExternalVulkanRenderTarget.SRGB_VIEWS.contains(
            descriptor.attachments().getFirst().textureView());
        if (multiview || srgb) {
            return ((VulkanDeviceExtension) instance).vivecraft$getRenderPassCache(multiview, srgb);
        }
        return original.call(instance);
    }

    @WrapOperation(method = {"clearColorTextureUnsynced", "clearDepthTextureUnsynced"}, at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VkImageSubresourceRange;layerCount(I)Lorg/lwjgl/vulkan/VkImageSubresourceRange;"), require = 2)
    private VkImageSubresourceRange vivecraft$clearAllLayers(
        VkImageSubresourceRange instance, int layerCount, Operation<VkImageSubresourceRange> original,
        @Local(argsOnly = true) GpuTexture texture)
    {
        return original.call(instance,
            MultiviewHelper.isMultiviewTexture(texture) ? texture.getDepthOrLayers() : layerCount);
    }

    @WrapOperation(method = "copyTextureToTexture", at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VkImageSubresourceLayers;layerCount(I)Lorg/lwjgl/vulkan/VkImageSubresourceLayers;"), require = 1)
    private VkImageSubresourceLayers vivecraft$copyAllLayers(
        VkImageSubresourceLayers instance, int layerCount,
        Operation<VkImageSubresourceLayers> original,
        @Local(argsOnly = true, ordinal = 0) GpuTexture source, @Local(argsOnly = true, ordinal = 1) GpuTexture destination)
    {
        if (MultiviewHelper.isMultiviewTexture(source) && MultiviewHelper.isMultiviewTexture(destination)) {
            return original.call(instance, Math.min(source.getDepthOrLayers(), destination.getDepthOrLayers()));
        }
        return original.call(instance, layerCount);
    }
}
