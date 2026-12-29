package info.mudbourn.mmscompat.client.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class SpellItemJeiPlugin implements IModPlugin {

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(
            "mms_compat",
            "spell_items"
        );
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        separate(
            registration,
            "spell_book",
            DataComponents.ITEM_MODEL
        );
        BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(spellEngine("spell_container")).ifPresent(container -> separate(
            registration,
            "spell_scroll",
            container
        ));
    }

    private static void separate(
        ISubtypeRegistration registration,
        String item,
        DataComponentType<?> component
    ) {
        BuiltInRegistries.ITEM.getOptional(spellEngine(item)).ifPresent(found -> registration.registerFromDataComponentTypes(
            found,
            component
        ));
    }

    private static Identifier spellEngine(String path) {
        return Identifier.fromNamespaceAndPath(
            "spell_engine",
            path
        );
    }
}
