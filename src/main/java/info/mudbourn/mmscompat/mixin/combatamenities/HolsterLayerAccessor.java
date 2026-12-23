package info.mudbourn.mmscompat.mixin.combatamenities;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public interface HolsterLayerAccessor {

    @Accessor("localTransform")
    Matrix4f mmsCompat$localTransform();
}
