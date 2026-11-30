package info.mudbourn.mmscompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stops force-loading a chunk from waiting on it on the server thread. The
 * force ticket still loads the chunk in the background.
 */
@Mixin(ServerLevel.class)
public class ForceLoadNoWaitMixin {

    @WrapOperation(
        method = "setChunkForced",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;"
        )
    )
    private LevelChunk mms$skipChunkWait(ServerLevel level, int x, int z, Operation<LevelChunk> original) {
        return null;
    }
}
