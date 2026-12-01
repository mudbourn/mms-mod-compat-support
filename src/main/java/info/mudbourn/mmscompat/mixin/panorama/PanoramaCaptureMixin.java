package info.mudbourn.mmscompat.mixin.panorama;

import info.mudbourn.mmscompat.client.PanoramaCapture;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Marks the span of a panorama capture.
@Mixin(Minecraft.class)
public abstract class PanoramaCaptureMixin {

    @Inject(method = "grabPanoramixScreenshot", at = @At("HEAD"))
    private void mmsCompat$startCapture(File folder, CallbackInfoReturnable<Component> info) {
        PanoramaCapture.active = true;
    }

    @Inject(method = "grabPanoramixScreenshot", at = @At("RETURN"))
    private void mmsCompat$endCapture(File folder, CallbackInfoReturnable<Component> info) {
        PanoramaCapture.active = false;
    }
}
