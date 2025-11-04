package mcp.mobius.waila.gui.hud.theme;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.WailaClient;
import mcp.mobius.waila.util.Log;
import net.minecraft.resource.ResourceFinder;
import net.minecraft.util.Identifier;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SinglePreparationResourceReloader;
import net.minecraft.util.profiler.Profiler;
import org.jetbrains.annotations.NotNull;

public class BuiltinThemeLoader extends SinglePreparationResourceReloader<Map<Identifier, JsonElement>> {

    private static final Log LOG = Log.create();

    public static final Map<Identifier, ThemeDefinition<?>> THEMES = new HashMap<>();
    public static final Identifier ID = Waila.id("builtin_themes");

    public BuiltinThemeLoader() {
    }

    @Override
    protected Map<Identifier, JsonElement> prepare(ResourceManager resourceManager, Profiler profilerFiller) {
        var map = new HashMap<Identifier, JsonElement>();
        var fileToIdConverter = ResourceFinder.json("waila_themes");

        for (var entry : fileToIdConverter.findResources(resourceManager).entrySet()) {
            var resourceLocation = entry.getKey();
            var resourceLocation2 = fileToIdConverter.toResourceId(resourceLocation);

            try (var reader = entry.getValue().getReader()) {
                var json = JsonParser.parseReader(reader);
                map.put(resourceLocation2, json);
            } catch (IOException e) {
                LOG.error("Couldn't parse data file '{}' from '{}'", resourceLocation2, resourceLocation, e);
            }
        }

        return map;
    }

    @Override
    protected void apply(@NotNull Map<Identifier, JsonElement> map, @NotNull ResourceManager manager, @NotNull Profiler profiler) {
        THEMES.clear();

        map.forEach((id, json) -> {
            try {
                WailaClient.CONFIG.get().getOverlay().getColor().getCustomThemes().remove(id);
                THEMES.put(id, ThemeDefinition.Adapter.deserialize(id, json, true));
            } catch (Exception e) {
                LOG.error("Couldn't parse builtin theme definition {}", id, e);
            }
        });

        WailaClient.CONFIG.save();
    }

}
