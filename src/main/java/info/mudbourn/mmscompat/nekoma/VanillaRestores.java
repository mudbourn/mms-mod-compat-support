package info.mudbourn.mmscompat.nekoma;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class VanillaRestores {
    private VanillaRestores() {}

    public static void register() {
        FabricLoader.getInstance().getModContainer("mms_compat").ifPresent(mod -> ResourceLoader.registerBuiltinPack(
            Identifier.fromNamespaceAndPath("mms_compat", "vanilla_restores"),
            mod,
            Component.literal("MMS Vanilla Restores"),
            PackActivationType.DEFAULT_ENABLED
        ));
    }
}
