package info.mudbourn.mmscompat.seedbag;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.List;

/** Seed bags: nine seeds packed into one item and back, like a storage block. */
public final class SeedBags {

    private static final List<String> NAMES = List.of(
        "aerial_berry_seeds_bag",
        "blue_meanie_spores_bag",
        "glowing_stick_fruit_bag",
        "stellar_wheat_seeds_bag",
        "vibrant_aerial_berry_seeds_bag",
        "blueberries_bag",
        "oddion_bulb_bag",
        "pale_pumpkin_seeds_bag",
        "white_puffball_spores_bag",
        "cabbage_seeds_bag",
        "rice_bag",
        "tomato_seeds_bag",
        "pineapple_seeds_bag",
        "pomegranate_seeds_bag",
        "beetroot_seeds_bag",
        "cocoa_beans_bag",
        "glow_berries_bag",
        "melon_seeds_bag",
        "nether_wart_bag",
        "pitcher_pod_bag",
        "pumpkin_seeds_bag",
        "sweet_berries_bag",
        "torchflower_seeds_bag",
        "wheat_seeds_bag",
        "bell_pepper_seeds_bag",
        "coffee_beans_bag",
        "cotton_seeds_bag",
        "dark_bell_pepper_seeds_bag",
        "pale_bell_pepper_seeds_bag"
    );

    private static final List<Item> BAGS = NAMES.stream().map(SeedBags::item).toList();

    private SeedBags() {}

    public static void register() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries ->
            BAGS.forEach(entries::accept)
        );
    }

    private static Item item(String name) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mms_compat", name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
    }
}
