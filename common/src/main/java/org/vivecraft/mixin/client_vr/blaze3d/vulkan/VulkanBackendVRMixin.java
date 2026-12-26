package org.vivecraft.mixin.client_vr.blaze3d.vulkan;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.renderpearl.api.device.BackendCreationException;
import com.mojang.renderpearl.backend.vulkan.VulkanBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanPhysicalDevice;
import com.mojang.renderpearl.backend.vulkan.init.FeatureSet;
import com.mojang.renderpearl.backend.vulkan.init.VulkanFeature;
import com.mojang.renderpearl.backend.vulkan.VulkanFeatureSets;
import org.jspecify.annotations.Nullable;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan11Features;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.vivecraft.client_vr.ClientDataHolderVR;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;
import org.vivecraft.client_vr.render.helpers.graphics.vulkan.VulkanStaticHelper;
import org.vivecraft.client_vr.settings.VRSettings;

import java.util.*;

@Mixin(VulkanBackend.class)
public class VulkanBackendVRMixin {

    @Unique
    private static final FeatureSet vivecraft$MULTIVIEW_FEATURE = new FeatureSet("VR Multiview", Set.of(), Set.of(
        new VulkanFeature(VulkanFeatureSets.VK11_FEATURES_STRUCT, "multiview",
            VkPhysicalDeviceVulkan11Features.MULTIVIEW)));

    @ModifyArg(method = "createDevice(Ljava/lang/String;ILcom/mojang/renderpearl/api/device/GpuDebugOptions;)Lcom/mojang/renderpearl/api/device/GpuDevice;", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/init/FeatureSet;<init>(Ljava/lang/String;Ljava/util/Collection;)V"), index = 1)
    private Collection<FeatureSet> vivecraft$vrDeviceExtensions(
        Collection<FeatureSet> enabledFeatureSets, @Local VulkanPhysicalDevice physicalDevice,
        @Local(ordinal = 0) Set<String> deviceExtensions)
    {
        MultiviewHelper.VULKAN_MULTIVIEW_SUPPORTED = vivecraft$MULTIVIEW_FEATURE.allFeaturesSupported(
            physicalDevice.vkPhysicalDevice());
        if (MultiviewHelper.VULKAN_MULTIVIEW_SUPPORTED) {
            enabledFeatureSets.add(vivecraft$MULTIVIEW_FEATURE);
        }

        if (!ClientDataHolderVR.getInstance().vrSettings.requiredVulkanDeviceExtensions.isEmpty()) {
            // check that all extensions are supported before enabling anything
            String[] neededExtensions = ClientDataHolderVR.getInstance().vrSettings.requiredVulkanDeviceExtensions.trim().split("\\s+");
            List<String> missingExtensions = new ArrayList<>();
            for (String extension : neededExtensions) {
                if (!physicalDevice.hasDeviceExtension(extension)) {
                    missingExtensions.add(extension);
                }
            }
            if (missingExtensions.isEmpty()) {
                // all available, enable them
                enabledFeatureSets.add(
                    new FeatureSet("VR Extensions", new HashSet<>(Arrays.asList(neededExtensions)), Set.of()));
                VRSettings.LOGGER.info("Vivecraft: enabling Vulkan device extensions for VR: {}",
                    String.join(" ", neededExtensions));
            } else {
                VRSettings.LOGGER.warn(
                    "Vivecraft: not enabling Vulkan device extensions for VR, these are not supported: {}",
                    missingExtensions);
            }
        }
        return enabledFeatureSets;
    }

    @WrapOperation(method = "findPhysicalDevice", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanBackend;checkDeviceSuitability(Lorg/lwjgl/vulkan/VkPhysicalDevice;Ljava/util/Set;Ljava/util/Set;)Lcom/mojang/renderpearl/api/device/BackendCreationException;"))
    private static @Nullable BackendCreationException vivecraft$preferVRGpuCapture(
        VkPhysicalDevice vkPhysicalDevice, Set<FeatureSet> requiredFeatureSets,
        Set<FeatureSet> requiredIfExtensionsAvailable, Operation<BackendCreationException> original,
        @Share("vrVkDevice") LocalRef<VkPhysicalDevice> vrVkDevice)
    {
        BackendCreationException failureReason = original.call(vkPhysicalDevice, requiredFeatureSets,
            requiredIfExtensionsAvailable);

        String requiredDevice = ClientDataHolderVR.getInstance().vrSettings.requiredVulkanDeviceUUID;
        if (failureReason == null && !requiredDevice.isEmpty() &&
            VulkanStaticHelper.getDeviceUUID(vkPhysicalDevice).equals(requiredDevice))
        {
            vrVkDevice.set(vkPhysicalDevice);
        }
        return failureReason;
    }

    @ModifyArg(method = "findPhysicalDevice", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/backend/vulkan/VulkanPhysicalDevice;<init>(Lorg/lwjgl/vulkan/VkPhysicalDevice;)V"))
    private static VkPhysicalDevice vivecraft$preferVRGpuSet(
        VkPhysicalDevice vkPhysicalDevice, @Share("vrVkDevice") LocalRef<VkPhysicalDevice> vrVkDevice)
    {
        return vrVkDevice.get() != null ? vrVkDevice.get() : vkPhysicalDevice;
    }
}
