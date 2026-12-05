package info.mudbourn.mmscompat.mixin.moreculling;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips block states with no baked model when More Culling resets its
 * translucency cache. Without this, one null entry throws during the resource
 * reload and the game stays on a black screen.
 */
@Pseudo
@Mixin(targets = "ca.fxco.moreculling.utils.CacheUtils", remap = false)
public abstract class NullModelGuardMixin {

    @Inject(method = "lambda$resetAllCache$1", at = @At("HEAD"), cancellable = true, remap = false)
    private static void mms$skipNullModel(BlockState state, BlockStateModel model, CallbackInfo ci) {
        if (model == null) {
            ci.cancel();
        }
    }
}
