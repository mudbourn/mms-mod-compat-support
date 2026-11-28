package info.mudbourn.mmscompat.mixin;

import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SolidBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Keeps the rest of a stacked solid bucket (powder snow, quicksand) after placing one, adding the empty bucket
 * to the inventory instead of replacing the whole stack with it.
 */
@Mixin(SolidBucketItem.class)
public abstract class SolidBucketStackMixin {

    @Redirect(
            method = "useOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V"))
    private void mmsCompat$keepStack(Player player, InteractionHand hand, ItemStack emptied) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty() || held == emptied) {
            player.setItemInHand(hand, emptied);
        } else if (!player.getInventory().add(emptied)) {
            player.drop(emptied, false, Prediction.PREDICTED);
        }
    }
}
