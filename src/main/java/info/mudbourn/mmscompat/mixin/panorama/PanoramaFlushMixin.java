package info.mudbourn.mmscompat.mixin.panorama;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.GpuFence;
import info.mudbourn.mmscompat.client.PanoramaCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Finishes queued screenshot copies before a panorama capture resizes the target and frees its textures.
@Mixin(RenderTarget.class)
public abstract class PanoramaFlushMixin {

    @Inject(method = "resize", at = @At("HEAD"))
    private void mmsCompat$finishCopies(int width, int height, CallbackInfo info) {
        if (!PanoramaCapture.active) {
            return;
        }
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.submit();
        try (GpuFence fence = encoder.createFence()) {
            fence.awaitCompletion(GpuFence.NO_TIMEOUT);
        }
    }
}
