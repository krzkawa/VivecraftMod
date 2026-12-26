package org.vivecraft.mixin.client_vr.blaze3d.frontend;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.frontend.FrontendRenderPass;
import com.mojang.renderpearl.frontend.FrontendRenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.vivecraft.client_vr.extensions.MultiviewPassExtension;
import org.vivecraft.client_vr.extensions.MultiviewPipelineExtension;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;

@Mixin(FrontendRenderPass.class)
public class FrontendRenderPassVRMixin implements MultiviewPassExtension {

    @Unique
    private boolean vivecraft$multiview;

    @Override
    @Unique
    public void vivecraft$enableMultiview() {
        this.vivecraft$multiview = true;
        ((RenderPass) this).setUniform(MultiviewHelper.UNIFORM_BLOCK, MultiviewHelper.getEyeUniformBuffer());
    }

    @ModifyVariable(method = "setPipeline", at = @At("HEAD"), argsOnly = true)
    private CompiledRenderPipeline vivecraft$multiviewPipeline(CompiledRenderPipeline pipeline) {
        if (this.vivecraft$multiview && pipeline instanceof MultiviewPipelineExtension extension) {
            FrontendRenderPipeline multiview = extension.vivecraft$getOrCompileMultiview();
            if (multiview != null) {
                return multiview;
            }
        }
        return pipeline;
    }
}
