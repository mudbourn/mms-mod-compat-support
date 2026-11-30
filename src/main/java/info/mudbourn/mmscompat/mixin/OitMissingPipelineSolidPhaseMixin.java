package info.mudbourn.mmscompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// Sends blended render types that have no OIT pipelines to the solid phase while Improved Transparency is on, so they draw instead of crashing or being skipped.
@Mixin(SubmitNodeCollection.class)
public abstract class OitMissingPipelineSolidPhaseMixin {

    @Shadow
    @Final
    public SimpleFeatureRenderPhase oitTranslucent;

    @Shadow
    @Final
    public SimpleFeatureRenderPhase translucentCustomGeometry;

    @WrapOperation(
        method = {
            "submitModel",
            "submitBlockModel",
            "submitCustomGeometry"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/rendertype/RenderType;hasBlending()Z"
        ),
        require = 3
    )
    private boolean mmsCompat$solidWithoutOit(RenderType type, Operation<Boolean> original) {
        if (!original.call(type)) {
            return false;
        }
        if (this.translucentCustomGeometry != this.oitTranslucent) {
            return true;
        }
        return ((RenderSetupOitAccessor) (Object) ((RenderTypeSetupAccessor) type).mmsCompat$state()).mmsCompat$oitPipelineSet() != null;
    }
}
