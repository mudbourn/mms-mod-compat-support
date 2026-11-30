package info.mudbourn.mmscompat.mixin;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes arrows shot by players unpickupable, as skeleton arrows are.
 *
 * Only arrows whose pickup item is in #minecraft:arrows change, so tridents
 * and thrown weapons keep their pickup rules.
 */
@Mixin(AbstractArrow.class)
public abstract class PlayerArrowNoPickupMixin {

    @Shadow
    public AbstractArrow.Pickup pickup;

    @Inject(method = "setOwner", at = @At("TAIL"))
    private void mmsCompat$disallowPlayerArrowPickup(Entity owner, CallbackInfo ci) {
        if (owner instanceof Player && this.pickup == AbstractArrow.Pickup.ALLOWED
                && ((AbstractArrow) (Object) this).getPickupItemStackOrigin().is(ItemTags.ARROWS)) {
            this.pickup = AbstractArrow.Pickup.DISALLOWED;
        }
    }
}
