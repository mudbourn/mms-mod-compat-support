package info.mudbourn.mmscompat.ca;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;

public final class GuardSnapshot {

    private static ItemStack stack;
    private static BlocksAttacks guard;

    private GuardSnapshot() {
    }

    public static void take(ItemStack used) {
        stack = used;
        guard = used.get(DataComponents.BLOCKS_ATTACKS);
    }

    public static void putBack() {
        if (stack != null) {
            LeakedGuards.restore(stack, guard);
        }

        stack = null;
        guard = null;
    }
}
