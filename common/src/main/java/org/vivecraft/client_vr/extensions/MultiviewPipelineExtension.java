package org.vivecraft.client_vr.extensions;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.ShaderSource;
import com.mojang.renderpearl.frontend.FrontendRenderPipeline;
import org.jspecify.annotations.Nullable;

/**
 * a compiled pipeline that can compile a second variant of itself, that draws both eyes at once
 */
public interface MultiviewPipelineExtension {
    /**
     * stores what this pipeline was compiled from
     */
    void vivecraft$setSource(RenderPipeline pipeline, ShaderSource shaderSource);

    /**
     * @return the multiview variant of this pipeline, it is compiled on the first call. {@code null} if that failed
     */
    @Nullable
    FrontendRenderPipeline vivecraft$getOrCompileMultiview();
}
