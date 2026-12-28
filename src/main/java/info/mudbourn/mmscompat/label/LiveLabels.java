package info.mudbourn.mmscompat.label;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Map;
import java.util.Set;

public final class LiveLabels {
    private static final String NAME = "MMS Live";

    // Categories //
        private static final Map<String, String> CATEGORIES = Map.ofEntries(
            Map.entry("mms_arsenal", "Relics"),
            Map.entry("mms_combat", "Combat"),
            Map.entry("mms_compat", "Tech"),
            Map.entry("mms_dungeons", "Dungeons"),
            Map.entry("mms_economy", "Economy"),
            Map.entry("mms_gameplay", "Travel"),
            Map.entry("mms_jobs", "Jobs"),
            Map.entry("mms_metro", "Tech"),
            Map.entry("mms_origins", "Origins"),
            Map.entry("mms_vanity", "Vanity"),
            Map.entry("mms_weapons", "Weapons"),
            Map.entry("armoroftheages", "Vanity"),
            Map.entry("lowlands_clothing", "Vanity"),
            Map.entry("weaversparadise", "Vanity"),
            Map.entry("fangs_n_claws", "Fangs 'n Claws"),
            Map.entry("knightquest", "Knight Quest"),
            Map.entry("kobolds", "Kobolds"),
            Map.entry("luminous_monsters", "Luminous Monsters"),
            Map.entry("orpiment", "Orpiment")
        );

        private static final Set<String> ARMORY = Set.of(
            "assault_rifle",
            "blaze_round",
            "blood_vessel_empty",
            "blood_vessel_full",
            "bloodletter",
            "blossom_rifle",
            "bolt_action_rifle",
            "crucible",
            "crucible_inactive",
            "dragon_slayer",
            "edge_of_existence",
            "grenade",
            "gun_sheath",
            "hypersonic_cannon",
            "light_machine_gun",
            "minigun",
            "molotov_cocktail",
            "murasama",
            "murasama_sheathed",
            "odachi",
            "originium_catalyst",
            "originium_katana",
            "pistol_ammo",
            "punisher",
            "revolver",
            "rifle_ammo",
            "rocket",
            "rocket_launcher",
            "smoke_grenade",
            "soulhunter_mk2",
            "spectre_round",
            "stun_grenade"
        );

        private static final Set<String> TOOLS = Set.of(
            "shadow_axe",
            "shadow_hoe",
            "shadow_pickaxe",
            "shadow_shovel"
        );

        private static final Set<String> ARMOR_PIECES = Set.of(
            "boots",
            "chest",
            "chestplate",
            "feet",
            "head",
            "helmet",
            "leggings",
            "legs"
        );
    // END Categories //

    private LiveLabels() {
    }

    public static String of(ItemStack stack) {
        return of(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static String of(Block block) {
        return of(BuiltInRegistries.BLOCK.getKey(block));
    }

    static String of(Identifier id) {
        String category = category(id.getNamespace(), id.getPath());

        if (category != null) {
            return NAME + ": " + category;
        }

        return id.getNamespace().startsWith("mms_") ? NAME : null;
    }

    private static String category(String namespace, String path) {
        String piece = path.substring(path.lastIndexOf('_') + 1);

        if (namespace.equals("mms_compat") && piece.equals("bag")) {
            return "Farming";
        }

        if (namespace.equals("mms_arsenal") && ARMORY.contains(path)) {
            return "Armory";
        }

        if (namespace.equals("mms_weapons") && ARMOR_PIECES.contains(piece)) {
            return "Armor";
        }

        if (namespace.equals("mms_weapons") && TOOLS.contains(path)) {
            return "Tools";
        }

        return CATEGORIES.get(namespace);
    }
}
