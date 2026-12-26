package org.vivecraft.mixin.client_vr.blaze3d.vulkan;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.backend.vulkan.RenderPassCache;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkAttachmentDescription2;
import org.lwjgl.vulkan.VkAttachmentReference2;
import org.lwjgl.vulkan.VkSubpassDescription2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.vivecraft.client_vr.extensions.vulkan.RenderPassCacheExtension;
import org.vivecraft.client_vr.render.multiview.MVGlTexture;

@Mixin(RenderPassCache.class)
public class RenderPassCacheVRMixin implements RenderPassCacheExtension {

    @Unique
    private static final String vivecraft$CREATE = "getRenderPass(Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/backend/vulkan/RenderPassCache$PermutationKey;)J";

    @Unique
    private boolean vivecraft$multiview;

    @Unique
    private boolean vivecraft$srgb;

    @Override
    @Unique
    public void vivecraft$setVariant(boolean multiview, boolean srgb) {
        this.vivecraft$multiview = multiview;
        this.vivecraft$srgb = srgb;
    }

    @WrapOperation(method = vivecraft$CREATE, at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VkSubpassDescription2;pInputAttachments(Lorg/lwjgl/vulkan/VkAttachmentReference2$Buffer;)Lorg/lwjgl/vulkan/VkSubpassDescription2;"), require = 1)
    private VkSubpassDescription2 vivecraft$multiviewViewMask(
        VkSubpassDescription2 instance, VkAttachmentReference2.Buffer inputs, Operation<VkSubpassDescription2> original)
    {
        if (this.vivecraft$multiview) {
            instance.viewMask((1 << MVGlTexture.VIEWS) - 1);
        }
        return original.call(instance, inputs);
    }

    @WrapOperation(method = vivecraft$CREATE, at = @At(value = "INVOKE", target = "Lorg/lwjgl/vulkan/VkAttachmentDescription2;format(I)Lorg/lwjgl/vulkan/VkAttachmentDescription2;"), require = 1)
    private VkAttachmentDescription2 vivecraft$srgbAttachment(
        VkAttachmentDescription2 instance, int format, Operation<VkAttachmentDescription2> original)
    {
        boolean srgb = this.vivecraft$srgb && format == VK10.VK_FORMAT_R8G8B8A8_UNORM;
        return original.call(instance, srgb ? VK10.VK_FORMAT_R8G8B8A8_SRGB : format);
    }
}
