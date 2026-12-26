package org.vivecraft.client_vr;

import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.opengl.GlDevice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;

import org.vivecraft.client_vr.render.multiview.MVGlTexture;
import org.vivecraft.client_vr.render.multiview.MVGlTextureView;

public class MVTextureTarget extends RenderTarget {

    public MVTextureTarget(String name, int width, int height) {
        super(name, true);
        RenderSystem.assertOnRenderThread();
        this.createBuffers(width, height);
    }

    @Override
    public void createBuffers(int width, int height) {
        RenderSystem.assertOnRenderThread();
        this.width = width;
        this.height = height;

        GpuDevice device = RenderSystem.getDevice();

        if (device.backend instanceof GlDevice) {
            MVGlTexture depth = MVGlTexture.create(this.label + " / Depth", TextureFormat.DEPTH32, width, height);
            this.depthTexture = depth;
            this.depthTextureView = new MVGlTextureView(depth);

            MVGlTexture color = MVGlTexture.create(this.label + " / Color", TextureFormat.RGBA8, width, height);
            this.colorTexture = color;
            this.colorTextureView = new MVGlTextureView(color);
        } else {
            throw new IllegalStateException("Multiview is not supported on " + device.getBackendName());
        }
    }

    public void copyLayerTo(int layer, RenderTarget dest) {
        RenderSystem.assertOnRenderThread();
        ((MVGlTexture) this.colorTexture).blitLayer(layer, dest.getColorTextureView(), dest.width, dest.height);
    }

    @Override
    public String toString() {
        return """
            Vivecraft Multiview RenderTarget: %s
            Size: %s x %s x %s
            Color: %s"""
            .formatted(
                this.label,
                this.width, this.height, MVGlTexture.VIEWS,
                this.colorTexture == null ? "none" : this.colorTexture.getLabel());
    }
}
