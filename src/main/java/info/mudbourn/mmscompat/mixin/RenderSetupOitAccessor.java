package info.mudbourn.mmscompat.mixin;

import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// Reads a render setup's OIT pipelines.
@Mixin(RenderSetup.class)
public interface RenderSetupOitAccessor {

    @Accessor("oitPipelineSet")
    OitPipelineSet mmsCompat$oitPipelineSet();
}
