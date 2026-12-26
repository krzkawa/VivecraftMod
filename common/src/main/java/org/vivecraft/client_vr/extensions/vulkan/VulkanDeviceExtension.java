package org.vivecraft.client_vr.extensions.vulkan;


import com.mojang.renderpearl.backend.vulkan.RenderPassCache;
import java.util.Set;

public interface VulkanDeviceExtension {

    /**
     * @return set of all supported device extensions
     */
    Set<String> vivecraft$getAvailableDeviceExtensions();

    /**
     * the game only knows render passes that draw a single layer in the format of the texture, these are variants of them
     *
     * @param multiview if the render passes draw both eyes at once
     * @param srgb      if RGBA8 attachments are used as sRGB
     * @return cache for that kind of render passes, the regular cache of the device if both are {@code false}
     */
    RenderPassCache vivecraft$getRenderPassCache(boolean multiview, boolean srgb);
}
