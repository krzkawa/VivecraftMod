package org.vivecraft.client_vr.render.helpers.graphics.opengl;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.backend.opengl.FrameBufferCache;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import com.mojang.renderpearl.api.textures.GpuTexture;

public class ExternalGlTexture extends GlTexture {

    public final int layer;

    public ExternalGlTexture(
        String label, GpuFormat format, int width, int height, int glId, int layer, FrameBufferCache frameBufferCache)
    {
        super(GpuTexture.USAGE_RENDER_ATTACHMENT, label, format, width, height, 1, 1, glId, frameBufferCache);
        this.layer = layer;
    }
}
