package mcp.mobius.waila.plugin.vanilla.provider;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaConfig;
import mcp.mobius.waila.api.WailaConstants;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.block.entity.MobSpawnerBlockEntity;

public enum SpawnerProvider implements IBlockComponentProvider {

    INSTANCE;

    @Override
    public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (config.getBoolean(Options.SPAWNER_TYPE)) {
            MobSpawnerBlockEntity spawner = accessor.getBlockEntity();
            var entity = spawner != null ? spawner.getLogic().getRenderedEntity(accessor.getWorld(), spawner.getPos()) : null;
            if (entity != null) {
                var name = entity.getDisplayName();

                tooltip.setLine(WailaConstants.OBJECT_NAME_TAG, IWailaConfig.get().getFormatter().blockName(
                    accessor.getBlock().getName().copy().append(" (").append(name).append(")")));
            }
        }
    }

}
