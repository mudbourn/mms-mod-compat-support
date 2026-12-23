package info.mudbourn.mmscompat.mixin.combatamenities;

import info.mudbourn.mmscompat.client.holster.HolsterPose;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelRenderProperties.class)
public abstract class HolsterModelMixin {

    @Shadow
    @Final
    private ItemTransforms transforms;

    @Inject(method = "applyToLayer", at = @At("TAIL"))
    private void mmsCompat$recordHolsteredLayer(
        ItemStackRenderState.LayerRenderState layer,
        ItemDisplayContext context,
        CallbackInfo ci
    ) {
        HolsterPose.record(layer, this.transforms);
    }
}
