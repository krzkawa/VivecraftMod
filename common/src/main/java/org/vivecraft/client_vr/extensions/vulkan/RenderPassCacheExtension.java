package org.vivecraft.client_vr.extensions.vulkan;

public interface RenderPassCacheExtension {
    /**
     * sets which variant of the render passes this cache creates, needs to be called before the first one is created
     */
    void vivecraft$setVariant(boolean multiview, boolean srgb);
}
