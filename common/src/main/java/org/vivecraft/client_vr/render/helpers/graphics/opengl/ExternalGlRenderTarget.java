package org.vivecraft.client_vr.render.helpers.graphics.opengl;

import org.vivecraft.client_vr.render.helpers.graphics.GraphicsHelper;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.backend.opengl.GlDevice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;

public class ExternalGlRenderTarget extends RenderTarget {

    public final boolean srgb;

    public ExternalGlRenderTarget(String label, int width, int height, int glId, int layer, boolean srgb) {
        super(label, GpuFormat.RGBA8_UNORM, null);
        RenderSystem.assertOnRenderThread();
        this.srgb = srgb;
        GlDevice device = (GlDevice) GraphicsHelper.backend();
        this.width = width;
        this.height = height;
        this.colorTexture = new ExternalGlTexture(label, GpuFormat.RGBA8_UNORM, width, height, glId, layer,
            device.frameBufferCache());
        this.colorTextureView = device.createTextureView(this.colorTexture, 0, 1);
    }

    @Override
    public void createBuffers(int width, int height) {
        throw new UnsupportedOperationException("External render targets can't be resized");
    }
}
