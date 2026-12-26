package org.vivecraft.client_vr.render.multiview;

import com.mojang.renderpearl.backend.opengl.GlDevice;
import com.mojang.renderpearl.backend.opengl.GlTextureView;

public class MVGlTextureView extends GlTextureView {

    public MVGlTextureView(MVGlTexture texture, GlDevice device) {
        super(device, texture, 0, 1, device.frameBufferCache());
    }
}
