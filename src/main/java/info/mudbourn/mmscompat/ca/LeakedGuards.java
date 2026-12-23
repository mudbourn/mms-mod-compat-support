package info.mudbourn.mmscompat.ca;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.BlocksAttacks;

import java.util.HashSet;
import java.util.Set;

public final class LeakedGuards {

    private static final int CLEAN_INTERVAL_TICKS = 20;

    private static Set<BlocksAttacks> shieldGuards;

    private LeakedGuards() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % CLEAN_INTERVAL_TICKS != 0) {
                return;
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                cleanInventory(player.getInventory());
            }
        });
    }

    public static void restore(ItemStack stack, BlocksAttacks guard) {
        if (guard == null) {
            stack.remove(DataComponents.BLOCKS_ATTACKS);
            return;
        }

        stack.set(DataComponents.BLOCKS_ATTACKS, guard);
    }

    public static void clean(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        BlocksAttacks guard = stack.get(DataComponents.BLOCKS_ATTACKS);
        BlocksAttacks own = stack.getItem().components().get(DataComponents.BLOCKS_ATTACKS);

        if (guard == null || guard.equals(own)) {
            return;
        }

        boolean borrowed = own == null && shieldGuards().contains(guard);

        if (borrowed || isCombatAmenitiesGuard(guard)) {
            restore(stack, own);
        }
    }

    private static void cleanInventory(Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            clean(inventory.getItem(slot));
        }
    }

    private static Set<BlocksAttacks> shieldGuards() {
        if (shieldGuards == null) {
            shieldGuards = new HashSet<>();

            BuiltInRegistries.ITEM.forEach(item -> {
                BlocksAttacks guard = item.components().get(DataComponents.BLOCKS_ATTACKS);

                if (item instanceof ShieldItem && guard != null) {
                    shieldGuards.add(guard);
                }
            });
        }

        return shieldGuards;
    }

    private static boolean isCombatAmenitiesGuard(BlocksAttacks guard) {
        if (guard.damageReductions().size() != 1) {
            return false;
        }

        BlocksAttacks.DamageReduction reduction = guard.damageReductions().getFirst();
        BlocksAttacks.ItemDamageFunction wear = guard.itemDamage();

        return guard.blockDelaySeconds() == 0.25F
            && guard.disableCooldownScale() == 1.0F
            && reduction.horizontalBlockingAngle() == 90.0F
            && reduction.type().isEmpty()
            && reduction.base() == 0.0F
            && reduction.factor() == 0.5F
            && wear.threshold() == 3.0F
            && wear.base() == 1.0F
            && wear.factor() == 1.0F;
    }
}
