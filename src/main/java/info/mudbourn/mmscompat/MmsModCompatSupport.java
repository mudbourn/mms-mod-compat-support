package info.mudbourn.mmscompat;

import info.mudbourn.mmscompat.bubble.BubbleContent;
import info.mudbourn.mmscompat.ca.LanternHolster;
import info.mudbourn.mmscompat.carpet.CarpetPayloadRegistration;
import info.mudbourn.mmscompat.frostiful.ColdGear;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MmsModCompatSupport implements ModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("mms_compat");

    @Override
    public void onInitialize() {
        // Creative-menu embargo strip
        CreativeEmbargo.register();
        info.mudbourn.mmscompat.mait.BabySkeletonWeapons.register();
        info.mudbourn.mmscompat.waypoint.SharedWaypointServer.register();

        // Seed bags
        info.mudbourn.mmscompat.seedbag.SeedBags.register();

        // PvP arrow limit
        info.mudbourn.mmscompat.ranged.PvpArrowLimit.register();

        // Carpet hello payload registration
        if (FabricLoader.getInstance().isModLoaded("carpet")) {
            CarpetPayloadRegistration.register();
        }

        // Belt-slot lantern warmth and heat penalty
        if (FabricLoader.getInstance().isModLoaded("combatamenities")
            && FabricLoader.getInstance().isModLoaded("frostiful")) {
            LanternHolster.register();
        }

        if (FabricLoader.getInstance().isModLoaded("frostiful")) {
            ColdGear.register();
        }

        // Perfect blocks skip Combat Amenities' shield cooldown
        if (FabricLoader.getInstance().isModLoaded("combatamenities")) {
            info.mudbourn.mmscompat.ca.PerfectBlockCooldown.register();
            info.mudbourn.mmscompat.ca.LeakedGuards.register();
        }

        // A Totem of Possession worn in a trinket slot, used with the possess key
        if (FabricLoader.getInstance().isModLoaded("alexscaves") && FabricLoader.getInstance().isModLoaded("trinkets")) {
            info.mudbourn.mmscompat.alexscaves.WornPossession.register();
        }

        // Bubblellaneous Java port
        if (FabricLoader.getInstance().isModLoaded("aerialhell")) {
            info.mudbourn.mmscompat.aerialhell.AerialHellMobStats.register();
            info.mudbourn.mmscompat.aerialhell.TrinketTotems.register();
        }

        // Stackable sizes for items registered after Stackable's init
        if (FabricLoader.getInstance().isModLoaded("stackable")) {
            info.mudbourn.mmscompat.stackable.StackableLateOverrides.register();
        }

        if (FabricLoader.getInstance().isModLoaded("ferrite")) {
            info.mudbourn.mmscompat.ferrite.FerriteOreOff.register();
        }

        // Axe turtles fell whole trees
        if (FabricLoader.getInstance().isModLoaded("computercraft")) {
            info.mudbourn.mmscompat.cc.TurtleTimber.register();
        }

        if (FabricLoader.getInstance().isModLoaded("mr_bubblellaneous")) {
            BubbleContent.register();
        }

        // Vanilla data that Nekoma's Fixed replaces
        if (FabricLoader.getInstance().isModLoaded("nekomasfixed")) {
            info.mudbourn.mmscompat.nekoma.VanillaRestores.register();
        }

        // Xaero's World Map chunk sync (server-side packet handler)

        LOG.info("MMS Mod Compat Support loaded - creative-tab dedup, REI null-filter fix, creative embargo, Xaero chunk sync.");
    }
}
