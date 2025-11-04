package mcp.mobius.waila.plugin.harvest.tool;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.google.common.base.Suppliers;
import mcp.mobius.waila.api.__internal__.IApiService;
import mcp.mobius.waila.api.__internal__.Internals;
import mcp.mobius.waila.buildconst.Tl;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.Identifier;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.block.Block;
import org.jetbrains.annotations.Nullable;

public final class ToolTier {

    public static final ToolTier NONE = Internals.unsafeAlloc(ToolTier.class);

    private static final Supplier<Map<Identifier, String>> VANILLA_TIER_TL_KEYS = Suppliers.memoize(() -> Map.of(
        ToolMaterial.WOOD.incorrectBlocksForDrops().id(), "wood",
        ToolMaterial.STONE.incorrectBlocksForDrops().id(), "stone",
        ToolMaterial.IRON.incorrectBlocksForDrops().id(), "iron",
        ToolMaterial.DIAMOND.incorrectBlocksForDrops().id(), "diamond",
        ToolMaterial.GOLD.incorrectBlocksForDrops().id(), "gold",
        ToolMaterial.NETHERITE.incorrectBlocksForDrops().id(), "netherite"
    ));

    private static Supplier<Map<Identifier, ToolTier>> tiers;

    public final ToolMaterial tier;
    public final int index;
    public final TagKey<Block> incorrect;

    private final Supplier<String> tlKey;

    public ToolTier(ToolMaterial tier, int index) {
        this.tier = tier;
        this.index = index;
        this.incorrect = tier.incorrectBlocksForDrops();

        this.tlKey = Suppliers.memoize(() -> {
            var vanilla = VANILLA_TIER_TL_KEYS.get().get(incorrect.id());
            var key = vanilla != null ? vanilla : incorrect.id().toTranslationKey();

            return Tl.Tooltip.Harvest.TIER + "." + key;
        });
    }

    static {
        resetMap();
    }

    public static void resetMap() {
        tiers = Suppliers.memoize(() -> {
            var map = new LinkedHashMap<Identifier, ToolTier>();
            var index = 0;
            for (var tier : IApiService.INSTANCE.getTiers()) {
                var key = tier.incorrectBlocksForDrops().id();
                if (map.containsKey(key)) continue;
                map.put(key, new ToolTier(tier, index++));
            }
            return map;
        });
    }

    public static Collection<ToolTier> all() {
        return tiers.get().values();
    }

    @Nullable
    public static ToolTier get(ItemStack stack) {
        var stackTool = stack.get(DataComponentTypes.TOOL);
        if (stackTool == null) return null;

        for (var toolRule : stackTool.rules()) {
            var correctForDrops = toolRule.correctForDrops().orElse(null);
            if (correctForDrops == Boolean.FALSE && toolRule.blocks() instanceof RegistryEntryList.Named<Block> named) {
                return tiers.get().get(named.getTag().id());
            }
        }

        return null;
    }

    public String tlKey() {
        return tlKey.get();
    }

    public boolean isEqualTo(ToolTier other) {
        if (this == other) return true;
        if (this.tier == other.tier) return true;
        if (this.incorrect != null && other.incorrect != null) return this.incorrect.id().equals(other.incorrect.id());
        return false;
    }

    public boolean isBetterThanOrEqualTo(ToolTier other) {
        return isEqualTo(other) || this.index >= other.index;
    }

}
