package mcp.mobius.waila.plugin.vanilla.provider.data;

import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.data.ItemData;
import net.minecraft.inventory.LootableInventory;
import net.minecraft.block.entity.BlockEntity;

public enum RandomizableContainerDataProvider implements IDataProvider<BlockEntity> {

    INSTANCE;

    @Override
    public void appendData(IDataWriter data, IServerAccessor<BlockEntity> accessor, IPluginConfig config) {
        if (((LootableInventory) accessor.getTarget()).getLootTable() != null) {
            data.blockAll(ItemData.TYPE);
        }
    }

}
