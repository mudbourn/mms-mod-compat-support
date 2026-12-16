package info.mudbourn.mmscompat.mixin.mait;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// Gives ranged mobs the Easy attack cooldown on Peaceful, whose id of 0 reads before the start of the cooldown list and crashes the server
@Pseudo
@Mixin(targets = "com.notunanancyowen.mait.MobAITweaks", remap = false)
public abstract class MaitPeacefulCooldownMixin {

    private static final int EASY_ID = 1;

    @ModifyExpressionValue(
        method = "getRangedAttackCooldown",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Difficulty;getId()I"),
        remap = false
    )
    private static int mmsCompat$easyCooldownOnPeaceful(int id) {
        return Math.max(id, EASY_ID);
    }
}
