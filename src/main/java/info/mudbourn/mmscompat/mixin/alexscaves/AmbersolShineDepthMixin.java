package info.mudbourn.mmscompat.mixin.alexscaves;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Draws Alex's Caves' ambersol shine without writing depth, so its spinning additive rays stop cutting each other off from frame to frame.
@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.client.render.ACRenderTypes", remap = false)
public class AmbersolShineDepthMixin {

    @WrapOperation(
        method = "buildGetAmbersolShine",
        at = @At(
            value = "FIELD",
            target = "Lcom/github/alexmodguy/alexscaves/client/render/ACInternalShaders;LIGHTNING_EYES_ALPHA:Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;",
            opcode = Opcodes.GETSTATIC
        ),
        remap = false
    )
    private static RenderPipeline mmsCompat$shineWithoutDepthWrite(Operation<RenderPipeline> original) {
        return mmsCompat$withoutDepthWrite(original.call());
    }

    // A copy of the pipeline that still tests depth but no longer writes it.
    @Unique
    private static RenderPipeline mmsCompat$withoutDepthWrite(RenderPipeline base) {
        DepthStencilState depth = base.getDepthStencilState();
        if (depth == null || !depth.writeDepth()) {
            return base;
        }
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("mms_compat", "pipeline/ambersol_shine"))
            .withVertexShader(base.getShaders().get(ShaderType.VERTEX))
            .withFragmentShader(base.getShaders().get(ShaderType.FRAGMENT))
            .withColorTargetState(base.getColorTargetStates().get(0))
            .withDepthStencilState(new DepthStencilState(depth.depthTest(), false))
            .withCull(base.isCull())
            .withVertexBinding(0, base.getVertexFormatBinding(0))
            .withPrimitiveTopology(base.getPrimitiveTopology())
            .build();
    }
}
