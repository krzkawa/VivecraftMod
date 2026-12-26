package org.vivecraft.mixin.client_vr.blaze3d.frontend;

import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.ShaderSource;
import com.mojang.renderpearl.frontend.FrontendRenderPipeline;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.vivecraft.client_vr.extensions.MultiviewPipelineExtension;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;

@Mixin(FrontendRenderPipeline.class)
public class FrontendRenderPipelineVRMixin implements MultiviewPipelineExtension {

    @Unique
    private @Nullable RenderPipeline vivecraft$source;

    @Unique
    private RenderPassLayout.@Nullable Subpass vivecraft$subpass;

    @Unique
    private @Nullable ShaderSource vivecraft$shaderSource;

    @Unique
    private @Nullable FrontendRenderPipeline vivecraft$multiview;

    @Unique
    private boolean vivecraft$multiviewFailed;

    @Override
    @Unique
    public void vivecraft$setSource(
        RenderPipeline pipeline, RenderPassLayout.Subpass subpass, ShaderSource shaderSource)
    {
        this.vivecraft$source = pipeline;
        this.vivecraft$subpass = subpass;
        this.vivecraft$shaderSource = shaderSource;
    }

    @Override
    @Unique
    public @Nullable FrontendRenderPipeline vivecraft$getOrCompileMultiview() {
        if (this.vivecraft$multiview == null && !this.vivecraft$multiviewFailed) {
            if (this.vivecraft$source != null && this.vivecraft$shaderSource != null) {
                this.vivecraft$multiview = MultiviewHelper.compilePipeline(this.vivecraft$source,
                    this.vivecraft$subpass, this.vivecraft$shaderSource);
            }
            if (this.vivecraft$multiview == null) {
                this.vivecraft$multiviewFailed = true;
                MultiviewHelper.compileFailed(((FrontendRenderPipeline) (Object) this).name());
            }
        }
        return this.vivecraft$multiview;
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void vivecraft$closeMultiview(CallbackInfo ci) {
        if (this.vivecraft$multiview != null) {
            this.vivecraft$multiview.close();
            this.vivecraft$multiview = null;
        }
    }
}
