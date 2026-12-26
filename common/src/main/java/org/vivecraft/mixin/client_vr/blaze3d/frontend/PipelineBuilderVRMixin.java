package org.vivecraft.mixin.client_vr.blaze3d.frontend;

import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.ShaderSource;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.blaze3d.pipeline.PipelineBuilder;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.vivecraft.client_vr.extensions.MultiviewPipelineExtension;
import org.vivecraft.client_vr.render.helpers.MultiviewHelper;
import org.vivecraft.client_vr.settings.VRSettings;

import java.util.ArrayList;
import java.util.List;

@Mixin(PipelineBuilder.class)
public class PipelineBuilderVRMixin {

    @ModifyReturnValue(method = "compilePipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout$Subpass;Lcom/mojang/blaze3d/pipeline/ShaderSource;)Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline$Pending;", at = @At("RETURN"))
    private CompiledRenderPipeline.Pending vivecraft$rememberSource(
        CompiledRenderPipeline.Pending original, @Local(argsOnly = true) RenderPipeline pipeline,
        @Local(argsOnly = true) RenderPassLayout.Subpass subpass, @Local(argsOnly = true) ShaderSource shaderSource)
    {
        if (MultiviewHelper.isCompiling()) {
            return original;
        }
        return () -> {
            CompiledRenderPipeline compiled = original.finishCompile();
            if (compiled instanceof MultiviewPipelineExtension extension) {
                extension.vivecraft$setSource(pipeline, subpass, shaderSource);
            }
            return compiled;
        };
    }

    @WrapOperation(method = "generateBackendCreateInfo", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/PipelineBuilder;loadShaderSource(Lnet/minecraft/resources/Identifier;Lcom/mojang/renderpearl/api/pipeline/ShaderType;Lcom/mojang/blaze3d/pipeline/ShaderSource;)Ljava/lang/String;"))
    private String vivecraft$multiviewVertexShader(
        Identifier id, ShaderType type, ShaderSource shaderSource, Operation<String> original)
    {
        String source = original.call(id, type, shaderSource);
        if (source == null || type != ShaderType.VERTEX || !MultiviewHelper.isCompiling()) {
            return source;
        }
        try {
            return MultiviewHelper.rewriteVertexShader(source);
        } catch (IllegalStateException e) {
            VRSettings.LOGGER.error("Vivecraft: can't make multiview variant of shader {}: {}", id, e.getMessage());
            return null;
        }
    }

    @ModifyExpressionValue(method = "generateBackendCreateInfo", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/pipeline/BindGroupLayout;flattenUniforms(Ljava/util/List;)Ljava/util/List;"))
    private List<BindGroupLayout.UniformDescription> vivecraft$multiviewUniformBlock(
        List<BindGroupLayout.UniformDescription> uniforms)
    {
        if (!MultiviewHelper.isCompiling()) {
            return uniforms;
        }
        List<BindGroupLayout.UniformDescription> withMultiview = new ArrayList<>(uniforms);
        withMultiview.add(new BindGroupLayout.UniformDescription(MultiviewHelper.UNIFORM_BLOCK,
            UniformType.UNIFORM_BUFFER));
        return withMultiview;
    }
}
