package org.vivecraft.client_vr.render.helpers.graphics.vulkan;

import java.util.Set;
import java.util.IdentityHashMap;
import java.util.Collections;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.vivecraft.client_vr.render.helpers.graphics.GraphicsHelper;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuTexture;

public class ExternalVulkanRenderTarget extends RenderTarget {

    public static long PENDING_IMAGE = 0L;

    public static boolean PENDING_SRGB_VIEW = false;

    /**
     * views that write sRGB, they need render passes with that format
     */
    public static final Set<GpuTextureView> SRGB_VIEWS = Collections.newSetFromMap(new IdentityHashMap<>());

    public final long vkImage;

    public final boolean srgb;

    public ExternalVulkanRenderTarget(String label, int width, int height, long vkImage, boolean srgb) {
        super(label, GpuFormat.RGBA8_UNORM, null);
        RenderSystem.assertOnRenderThread();
        VulkanDevice device = (VulkanDevice) GraphicsHelper.backend();
        this.vkImage = vkImage;
        this.srgb = srgb;
        this.width = width;
        this.height = height;

        PENDING_IMAGE = vkImage;
        try {
            this.colorTexture = new VulkanGpuTexture(device, GpuTexture.USAGE_RENDER_ATTACHMENT, label,
                GpuFormat.RGBA8_UNORM, width, height, 1, 1);
        } finally {
            PENDING_IMAGE = 0L;
        }
        PENDING_SRGB_VIEW = srgb;
        try {
            this.colorTextureView = device.createTextureView(this.colorTexture, 0, 1);
        } finally {
            PENDING_SRGB_VIEW = false;
        }
        if (srgb) {
            SRGB_VIEWS.add(this.colorTextureView);
        }
    }

    @Override
    public void destroyBuffers() {
        SRGB_VIEWS.remove(this.colorTextureView);
        super.destroyBuffers();
    }

    @Override
    public void createBuffers(int width, int height) {
        throw new UnsupportedOperationException("External render targets can't be resized");
    }
}
