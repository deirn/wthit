package mcp.mobius.waila.command;

import java.util.Arrays;

import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.WailaClient;
import mcp.mobius.waila.api.WailaConstants;
import mcp.mobius.waila.buildconst.Tl;
import mcp.mobius.waila.config.ConfigEntry;
import mcp.mobius.waila.config.PluginConfig;
import mcp.mobius.waila.gui.screen.InspectorScreen;
import mcp.mobius.waila.gui.screen.WailaConfigScreen;
import mcp.mobius.waila.plugin.PluginInfo;
import mcp.mobius.waila.plugin.PluginLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import static net.minecraft.command.CommandSource.suggestMatching;
// TODO(Ravel): ambiguous static import, members with name suggestResource have different new names
// method suggestResource(Ljava/lang/Iterable;Lcom/mojang/brigadier/suggestion/SuggestionsBuilder;Ljava/lang/String;)Ljava/util/concurrent/CompletableFuture; -> suggestIdentifiers
// method suggestResource(Ljava/util/stream/Stream;Lcom/mojang/brigadier/suggestion/SuggestionsBuilder;Ljava/lang/String;)Ljava/util/concurrent/CompletableFuture; -> suggestIdentifiers
// method suggestResource(Ljava/lang/Iterable;Lcom/mojang/brigadier/suggestion/SuggestionsBuilder;)Ljava/util/concurrent/CompletableFuture; -> suggestIdentifiers
// method suggestResource(Ljava/lang/Iterable;Lcom/mojang/brigadier/suggestion/SuggestionsBuilder;Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/concurrent/CompletableFuture; -> suggestFromIdentifier
// method suggestResource(Ljava/util/stream/Stream;Lcom/mojang/brigadier/suggestion/SuggestionsBuilder;)Ljava/util/concurrent/CompletableFuture; -> suggestIdentifiers
// method suggestResource(Ljava/util/stream/Stream;Lcom/mojang/brigadier/suggestion/SuggestionsBuilder;Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/concurrent/CompletableFuture; -> suggestFromIdentifier
import static net.minecraft.command.CommandSource.suggestResource;

public abstract class ClientCommand<S> extends CommonCommand<S, MinecraftClient> {

    public ClientCommand() {
        super(WailaConstants.NAMESPACE + "c");
    }

    @Override
    protected boolean pluginCommandRequirement(S source) {
        return !MinecraftClient.getInstance().isIntegratedServerRunning();
    }

    @Override
    protected boolean isPluginDisabledOnServer(PluginInfo plugin) {
        return plugin.isDisabledOnServer();
    }

    @Override
    protected final void register(ArgumentBuilderBuilder<S> command) {
        command
            .then(literal("config"))

            .then(literal("open"))
            .executes(context -> {
                var client = MinecraftClient.getInstance();
                client.send(() -> client.setScreen(new WailaConfigScreen(client.currentScreen)));
                return 1;
            })

            .pop("open")

            .then(literal("plugin"))

            .then(argument("id", IdentifierArgumentType.identifier()))
            .suggests((context, builder) -> suggestIdentifiers(PluginConfig.getAllKeys(), builder))
            .executes(context -> {
                var source = context.getSource();
                var id = context.getArgument("id", Identifier.class);
                ConfigEntry<?> entry = PluginConfig.getEntry(id);
                if (entry == null) {
                    fail(source, Text.translatable(Tl.Command.Config.UNKNOWN_ID, id.toString()));
                    return 0;
                }

                success(source, () -> Text.translatable(Tl.Command.Config.Get.ID, id.toString()));
                success(source, () -> Text.translatable(Tl.Command.Config.Get.SYNCED, entry.isSynced()));
                success(source, () -> Text.translatable(Tl.Command.Config.Get.CURRENT_VALUE, entry.getValue(false).toString()));
                success(source, () -> Text.translatable(Tl.Command.Config.Get.DEFAULT_VALUE, entry.getDefaultValue().toString()));
                if (entry.isServerRequired()) {
                    success(source, () -> Text.translatable(Tl.Command.Config.Get.CLIENT_ONLY_VALUE, entry.getClientOnlyValue().toString()));
                }
                return 1;
            })

            .then(argument("value", StringArgumentType.word()))
            .suggests((context, builder) -> {
                var id = context.getArgument("id", Identifier.class);
                var entry = PluginConfig.getEntry(id);
                if (entry != null) {
                    if (entry.getType().equals(ConfigEntry.BOOLEAN)) {
                        return suggestMatching(new String[]{String.valueOf(!((boolean) entry.getValue(false)))}, builder);
                    } else if (entry.getType().equals(ConfigEntry.ENUM)) {
                        var suggestions = Arrays.stream(entry.getLocalValue().getClass().getEnumConstants())
                            .filter(e -> e != entry.getLocalValue())
                            .map(e -> ((Enum<?>) e).name());
                        return suggestMatching(suggestions, builder);
                    }
                }
                return suggestMatching(new String[0], builder);
            })
            .executes(context -> {
                var source = context.getSource();
                var id = context.getArgument("id", Identifier.class);
                var entry = PluginConfig.getEntry(id);
                if (entry == null) {
                    fail(source, Text.translatable(Tl.Command.Config.UNKNOWN_ID, id.toString()));
                    return 0;
                }

                if (entry.blocksClientEdit() && MinecraftClient.getInstance().getCurrentServerEntry() != null) {
                    fail(source, Text.translatable(Tl.Command.Config.Set.SYNCED, id.toString()));
                }

                var jsonValue = new JsonPrimitive(context.getArgument("value", String.class));
                try {
                    entry.setLocalValue(entry.getType().parser.apply(jsonValue, entry.getDefaultValue()));
                    success(source, () -> Text.translatable(Tl.Command.Config.Set.SUCCESS, id, entry.getLocalValue().toString()));
                    return 1;
                } catch (Throwable throwable) {
                    fail(source, Text.translatable(Tl.Command.Config.Set.PARSE_FAIL, throwable.getMessage()));
                    throwable.printStackTrace();
                    return 0;
                }
            })

            .pop("value", "id", "plugin", "config")

            .then(literal("overlay"))
            .then(argument("enabled", BoolArgumentType.bool()))
            .suggests((context, builder) -> suggestMatching(new String[]{String.valueOf(!WailaClient.CONFIG.get().getGeneral().isDisplayTooltip())}, builder))
            .executes(context -> {
                var source = context.getSource();
                var enabled = BoolArgumentType.getBool(context, "enabled");
                WailaClient.CONFIG.get().getGeneral().setDisplayTooltip(enabled);
                success(source, () -> Text.translatable(enabled ? Tl.Command.Overlay.TRUE : Tl.Command.Overlay.FALSE));
                return enabled ? 1 : 0;
            })

            .pop("enabled", "overlay");

        if (Waila.ENABLE_DEBUG_COMMAND) command
            .then(literal("debug"))

            .then(literal("showComponentBounds"))
            .then(argument("enabled", BoolArgumentType.bool()))
            .suggests((context, builder) -> suggestMatching(new String[]{String.valueOf(!WailaClient.showComponentBounds)}, builder))
            .executes(context -> {
                var source = context.getSource();
                var enabled = BoolArgumentType.getBool(context, "enabled");
                MinecraftClient.getInstance().execute(() -> WailaClient.showComponentBounds = enabled);
                success(source, () -> Text.literal((enabled ? "En" : "Dis") + "abled component bounds"));
                return enabled ? 1 : 0;
            })
            .pop("enabled", "showComponentBounds")

            .then(literal("showFps"))
            .then(argument("enabled", BoolArgumentType.bool()))
            .suggests((context, builder) -> suggestMatching(new String[]{String.valueOf(!WailaClient.showFps)}, builder))
            .executes(context -> {
                var source = context.getSource();
                var enabled = BoolArgumentType.getBool(context, "enabled");
                MinecraftClient.getInstance().execute(() -> WailaClient.showFps = enabled);
                success(source, () -> Text.literal((enabled ? "En" : "Dis") + "abled FPS display"));
                return enabled ? 1 : 0;
            })
            .pop("enabled", "showFps")

            .then(literal("inspect"))
            .executes(context -> {
                var client = MinecraftClient.getInstance();
                client.send(() -> client.setScreen(new InspectorScreen()));
                return 1;
            })
            .pop("inspect")

            .pop("debug");
    }

    @Override
    protected MinecraftClient getExecutor(S source) {
        return MinecraftClient.getInstance();
    }

    @Override
    protected void reloadPlugins(MinecraftClient executor) {
        PluginLoader.reloadClientPlugins();
    }

}
