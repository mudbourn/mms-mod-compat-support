package info.mudbourn.mmscompat.mixin;

import com.mojang.renderpearl.api.commands.RenderPass;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Skips Improved Transparency draws of a modded render type that has no OIT pipelines, such as Alex's Caves' ambersol shine, instead of crashing the frame.
@Mixin(PreparedRenderType.class)
public abstract class OitMissingPipelineGuardMixin {

    @Unique
    private static final Logger MMS_COMPAT$LOG = LoggerFactory.getLogger("mms_compat");

    @Unique
    private static final Set<String> MMS_COMPAT$SKIPPED = ConcurrentHashMap.newKeySet();

    @Inject(method = "drawFromBufferOit", at = @At("HEAD"), cancellable = true)
    private void mmsCompat$skipWithoutOit(StagedVertexBuffer.ExecuteInfo info, OitStage stage, RenderPass pass, CallbackInfo ci) {
        PreparedRenderType self = (PreparedRenderType) (Object) this;
        if (self.oitPipelineSet() != null) {
            return;
        }
        if (MMS_COMPAT$SKIPPED.add(self.name())) {
            MMS_COMPAT$LOG.warn("Render type {} has no OIT pipelines; it is not drawn while Improved Transparency is on", self.name());
        }
        ci.cancel();
    }
}
