package info.mudbourn.mmscompat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps the rest of a dispensed stack when a dispense behavior returns its remainder (an empty bucket from a
 * modded fluid or mob bucket) in place of the stack, putting the remainder in the dispenser or dropping it.
 */
@Mixin(DispenserBlock.class)
public abstract class DispenseStackRemainderMixin {

    @WrapOperation(
            method = "dispenseFrom",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/dispenser/DispenseItemBehavior;dispense(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack mmsCompat$keepStack(
            DispenseItemBehavior behavior,
            BlockSource source,
            ItemStack stack,
            Operation<ItemStack> original) {
        Item dispensed = stack.getItem();
        int before = stack.getCount();
        ItemStack result = original.call(behavior, source, stack);
        int left = Math.min(stack.getCount(), before - 1);
        if (before < 2 || left < 1 || result.isEmpty() || result.is(dispensed) || !stack.is(dispensed)) {
            return result;
        }
        ItemStack kept = stack.copyWithCount(left);
        ItemStack overflow = source.blockEntity().insertItem(result);
        if (!overflow.isEmpty()) {
            Direction facing = source.state().getValue(DispenserBlock.FACING);
            DefaultDispenseItemBehavior.spawnItem(source.level(), overflow, 6, facing, DispenserBlock.getDispensePosition(source));
        }
        return kept;
    }
}
