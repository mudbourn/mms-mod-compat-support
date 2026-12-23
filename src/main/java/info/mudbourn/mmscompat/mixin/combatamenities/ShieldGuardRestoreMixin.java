package info.mudbourn.mmscompat.mixin.combatamenities;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import info.mudbourn.mmscompat.ca.LeakedGuards;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.BlocksAttacks;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class ShieldGuardRestoreMixin {

    @WrapMethod(method = "hurtServer")
    private boolean mmsCompat$restoreShieldGuard(
        ServerLevel level,
        DamageSource source,
        float damage,
        Operation<Boolean> original
    ) {
        ItemStack used = ((LivingEntity) (Object) this).getUseItem();

        if (!(used.getItem() instanceof ShieldItem)) {
            return original.call(level, source, damage);
        }

        LeakedGuards.clean(used);
        BlocksAttacks guard = used.get(DataComponents.BLOCKS_ATTACKS);

        try {
            return original.call(level, source, damage);
        } finally {
            if (!used.isEmpty()) {
                LeakedGuards.restore(used, guard);
            }
        }
    }
}
