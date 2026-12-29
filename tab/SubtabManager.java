package net.snackbag.orgacreative.tab;

import com.google.gson.*;
import me.jxsnack.flattools.error.Errors;
import me.jxsnack.flattools.type.Once;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class SubtabManager {
    // boilerplate stuff
    public static final Once<SubtabManager> INSTANCE = new Once<>();

    // config file stuff
    private final String name;
    private JsonObject values;

    // managing stuff
    private final HashMap<ResourceLocation, CreativeModeTab> subtabCache = new HashMap<>();

    public SubtabManager(String name) {
        this.name = name;

        values = new JsonObject();
        values.add("subtabs", new JsonObject());
    }

    public HashMap<String, LinkedHashSet<ResourceLocation>> getSubtabs() {
        HashMap<String, LinkedHashSet<ResourceLocation>> map = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : values.getAsJsonObject("subtabs").asMap().entrySet()) {
            map.put(
                    entry.getKey(),
                    entry.getValue().getAsJsonArray().asList()
                            .stream()
                            .map((e) -> ResourceLocation.tryParse(e.getAsString()))
                            .filter(Objects::nonNull)
                            .filter(e -> CreativeModeTabRegistry.getTab(e) != null)
                            .collect(Collectors.toCollection(LinkedHashSet::new))
            );
        }

        return map;
    }

    public boolean isSubtab(ResourceLocation loc) {
        return subtabCache.containsKey(loc);
    }

    public @Nullable CreativeModeTab findFullTab(ResourceLocation subtab) {
        return subtabCache.getOrDefault(subtab, CreativeModeTabRegistry.getTab(subtab));
    }

    // the config logic

    private File getFile() {
        return FMLPaths.CONFIGDIR.get().resolve("%s.json".formatted(name)).toFile();
    }

    public void reload() throws Exception {
        if (!getFile().exists()) {
            save();
        } else {
            load();
        }

        subtabCache.clear();
        for (Map.Entry<String, LinkedHashSet<ResourceLocation>> entry : getSubtabs().entrySet()) {
            for (ResourceLocation subtab : entry.getValue()) {
                subtabCache.put(subtab, CreativeModeTabRegistry.getTab(ResourceLocation.tryParse(entry.getKey())));
            }
        }
    }

    public void save() throws Exception {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        var err = Errors.handle(() -> Files.writeString(getFile().toPath(), gson.toJson(values)));
        if (!err.isOk()) {
            throw err.format("saving config: %s", err.msg());
        }
    }

    public void load() throws Exception {
        var err = Errors.handle(() -> Files.readString(getFile().toPath()));
        if (!err.isOk()) {
            throw err.format("loading config: %s", err.msg());
        }

        Gson gson = new Gson();
        values = gson.fromJson(err.value, JsonObject.class);
    }
}
