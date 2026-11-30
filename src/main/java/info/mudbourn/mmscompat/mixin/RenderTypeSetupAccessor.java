package info.mudbourn.mmscompat.mixin;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// Reads a render type's setup.
@Mixin(RenderType.class)
public interface RenderTypeSetupAccessor {

    @Accessor("state")
    RenderSetup mmsCompat$state();
}
