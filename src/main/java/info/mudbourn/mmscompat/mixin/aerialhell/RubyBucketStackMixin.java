package info.mudbourn.mmscompat.mixin.aerialhell;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import fr.factionbedrock.aerialhell.Item.Bucket.RubyLiquidOfGodsBucketItem;
import fr.factionbedrock.aerialhell.Item.Bucket.RubyWaterBucketItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps the rest of a stacked filled ruby bucket after pouring one, adding the empty ruby bucket to the
 * inventory instead of replacing the whole stack with it.
 */
@Mixin({RubyWaterBucketItem.class, RubyLiquidOfGodsBucketItem.class})
public abstract class RubyBucketStackMixin {

    @WrapOperation(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/InteractionResult$Success;heldItemTransformedTo(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult$Success;"))
    private InteractionResult.Success mmsCompat$keepStack(
            InteractionResult.Success success,
            ItemStack emptied,
            Operation<InteractionResult.Success> original,
            @Local(argsOnly = true) Player player,
            @Local(argsOnly = true) InteractionHand hand) {
        return original.call(success, ItemUtils.createFilledResult(player.getItemInHand(hand), player, emptied));
    }
}
