package info.mudbourn.mmscompat.mixin.panorama;

import info.mudbourn.mmscompat.client.PanoramaCapture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Skips the local player while a panorama is captured, since mods that draw the body in first person put it under the downward face.
@Mixin(EntityRenderer.class)
public abstract class PanoramaHidePlayerMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void mmsCompat$hideOwnBody(Entity entity, Frustum frustum, double x, double y, double z, float partialTick, CallbackInfoReturnable<Boolean> info) {
        if (PanoramaCapture.active && entity == Minecraft.getInstance().player) {
            info.setReturnValue(false);
        }
    }
}
