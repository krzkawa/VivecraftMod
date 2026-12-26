package org.vivecraft.mixin.client_vr.blaze3d.vulkan;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.vivecraft.client_vr.extensions.vulkan.RenderPassCacheExtension;
import com.mojang.renderpearl.backend.vulkan.RenderPassCache;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanPhysicalDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.vivecraft.client_vr.extensions.vulkan.VulkanDeviceExtension;
import org.vivecraft.client_vr.extensions.vulkan.VulkanPhysicalDeviceExtension;

import java.util.Set;

@Mixin(VulkanDevice.class)
public class VulkanDeviceVRMixin implements VulkanDeviceExtension {

    @Shadow
    @Final
    private RenderPassCache renderPassCache;

    @Unique
    private final RenderPassCache[] vivecraft$renderPassCaches = new RenderPassCache[4];

    @Unique
    private Set<String> vivecraft$availableDeviceExtensions;

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanPhysicalDevice;close()V"))
    private void vivecraft$storeAvailableExtensions(VulkanPhysicalDevice instance, Operation<Void> original) {
        this.vivecraft$availableDeviceExtensions = ((VulkanPhysicalDeviceExtension) instance).vivecraft$getAvailableExtensions();
        original.call(instance);
    }

    @Override
    public Set<String> vivecraft$getAvailableDeviceExtensions() {
        return this.vivecraft$availableDeviceExtensions;
    }

    @Override
    @Unique
    public synchronized RenderPassCache vivecraft$getRenderPassCache(boolean multiview, boolean srgb) {
        if (!multiview && !srgb) {
            return this.renderPassCache;
        }
        // pipelines are also compiled on background threads
        int index = (multiview ? 1 : 0) | (srgb ? 2 : 0);
        if (this.vivecraft$renderPassCaches[index] == null) {
            RenderPassCache cache = new RenderPassCache((VulkanDevice) (Object) this);
            ((RenderPassCacheExtension) cache).vivecraft$setVariant(multiview, srgb);
            this.vivecraft$renderPassCaches[index] = cache;
        }
        return this.vivecraft$renderPassCaches[index];
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void vivecraft$destroyRenderPasses(CallbackInfo ci) {
        for (int i = 0; i < this.vivecraft$renderPassCaches.length; i++) {
            if (this.vivecraft$renderPassCaches[i] != null) {
                this.vivecraft$renderPassCaches[i].destroy();
                this.vivecraft$renderPassCaches[i] = null;
            }
        }
    }
}
