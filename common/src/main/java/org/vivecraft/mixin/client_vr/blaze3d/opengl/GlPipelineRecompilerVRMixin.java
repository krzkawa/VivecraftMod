package org.vivecraft.mixin.client_vr.blaze3d.opengl;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.backend.opengl.GlPipelineRecompiler;
import org.lwjgl.util.spvc.Spvc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;
import org.vivecraft.client_vr.render.multiview.MVGlTexture;

@Mixin(GlPipelineRecompiler.class)
public class GlPipelineRecompilerVRMixin {

    /**
     * the option turns gl_ViewIndex into gl_ViewID_OVR, and declares the number of views
     */
    @ModifyArg(method = "decompileShader", at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/spvc/Spvc;spvc_compiler_install_compiler_options(JJ)I"), index = 1)
    private long vivecraft$multiviewOptions(long options, @Local(argsOnly = true) SpvModule module) {
        if (MultiviewHelper.isCompiling() && module.type() == ShaderType.VERTEX) {
            Spvc.spvc_compiler_options_set_uint(options, Spvc.SPVC_COMPILER_OPTION_GLSL_OVR_MULTIVIEW_VIEW_COUNT,
                MVGlTexture.VIEWS);
        }
        return options;
    }
}
