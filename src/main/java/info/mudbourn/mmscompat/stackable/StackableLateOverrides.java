package info.mudbourn.mmscompat.stackable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Applies Stackable's per-item stack sizes once every mod's items exist, covering ids Stackable skipped at its own init.
public final class StackableLateOverrides {

    private static final Logger LOG = LoggerFactory.getLogger("mms_compat");
    private static final String CONFIG = "Stackable.json";

    private StackableLateOverrides() {
    }

    public static void register() {
        Map<Identifier, Integer> sizes = read(FabricLoader.getInstance().getConfigDir().resolve(CONFIG));
        if (sizes.isEmpty()) {
            return;
        }
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
            item -> sizes.containsKey(BuiltInRegistries.ITEM.getKey(item)),
            (builder, item) -> builder.set(DataComponents.MAX_STACK_SIZE, sizes.get(BuiltInRegistries.ITEM.getKey(item)))
        ));
    }

    private static Map<Identifier, Integer> read(Path path) {
        Map<Identifier, Integer> sizes = new HashMap<>();
        if (!Files.isRegularFile(path)) {
            return sizes;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            for (JsonElement element : root.getAsJsonArray("StacksizeOverride")) {
                JsonObject entry = element.getAsJsonObject();
                Identifier id = Identifier.tryParse(entry.get("namespaceID").getAsString());
                if (id != null) {
                    sizes.put(id, entry.get("value").getAsInt());
                }
            }
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not read {}", path, e);
        }
        return sizes;
    }
}
