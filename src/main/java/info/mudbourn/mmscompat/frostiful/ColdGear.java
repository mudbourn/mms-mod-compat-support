package info.mudbourn.mmscompat.frostiful;

import com.github.thedeathlycow.frostiful.item.attribute.FrostResistanceComponent;
import com.github.thedeathlycow.frostiful.registry.FDataComponentTypes;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

import java.util.List;

public final class ColdGear {

    private static final List<String> WARM = List.of(
        "fangs_n_claws:fur_",
        "undergroundworlds:winter_",
        "wizards:frost_robe_",
        "wizards:netherite_",
        "paladins:netherite_",
        "aerialhell:arsonist_",
        "mms_weapons:heavy_phoenix_",
        "mms_weapons:phoenix_"
    );

    private static final List<String> COLD = List.of(
        "aerialhell:magmatic_gel_",
        "mms_weapons:heavy_magmatic_gel_"
    );

    private ColdGear() {
    }

    public static void register() {
        set(WARM, FrostResistanceComponent.PROTECTIVE);

        set(COLD, FrostResistanceComponent.HARMFUL);
    }

    private static void set(List<String> prefixes, FrostResistanceComponent resistance) {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
            item -> isArmor(item) && matches(item, prefixes),
            (builder, item) -> builder.set(
                FDataComponentTypes.FROST_RESISTANCE,
                resistance
            )
        ));
    }

    private static boolean isArmor(Item item) {
        return item.components().has(DataComponents.EQUIPPABLE)
            && item.components().has(DataComponents.ATTRIBUTE_MODIFIERS)
            && item.components().get(DataComponents.EQUIPPABLE).slot().isArmor();
    }

    private static boolean matches(Item item, List<String> prefixes) {
        String id = BuiltInRegistries.ITEM.getKey(item).toString();

        return prefixes.stream().anyMatch(id::startsWith);
    }
}
