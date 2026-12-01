package info.mudbourn.mmscompat.mixin.panorama;

import com.mojang.blaze3d.systems.RenderSystem;
import info.mudbourn.mmscompat.client.PanoramaCapture;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Marks the span of a panorama capture.
@Mixin(Minecraft.class)
public abstract class PanoramaCaptureMixin {

    @Unique
    private static final Logger MMS_COMPAT$LOG = LoggerFactory.getLogger("mms_compat");

    @Inject(method = "grabPanoramixScreenshot", at = @At("HEAD"))
    private void mmsCompat$startCapture(File folder, CallbackInfoReturnable<Component> info) {
        PanoramaCapture.active = true;
    }

    // Sends the last face's screenshot copy to the GPU, which nothing else does before a world is left.
    @Inject(method = "grabPanoramixScreenshot", at = @At("RETURN"))
    private void mmsCompat$endCapture(File folder, CallbackInfoReturnable<Component> info) {
        PanoramaCapture.active = false;
        try {
            RenderSystem.getDevice().createCommandEncoder().submit();
        } catch (RuntimeException exception) {
            MMS_COMPAT$LOG.warn("Could not send the panorama screenshots to the GPU", exception);
        }
    }

    // Clears a capture that ended without returning, so it never outlives the frame it ran in.
    @Inject(method = "tick", at = @At("HEAD"))
    private void mmsCompat$clearCapture(CallbackInfo info) {
        PanoramaCapture.active = false;
    }
}
