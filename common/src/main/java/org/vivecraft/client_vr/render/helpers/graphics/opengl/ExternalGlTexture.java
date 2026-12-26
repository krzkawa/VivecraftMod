package org.vivecraft.client_vr.render.helpers.graphics.opengl;

import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.GpuTexture;

public class ExternalGlTexture extends GlTexture {

    public final int layer;

    public ExternalGlTexture(
        String label, TextureFormat format, int width, int height, int glId, int layer)
    {
        super(GpuTexture.USAGE_RENDER_ATTACHMENT, label, format, width, height, 1, 1, glId);
        this.layer = layer;
    }
}
