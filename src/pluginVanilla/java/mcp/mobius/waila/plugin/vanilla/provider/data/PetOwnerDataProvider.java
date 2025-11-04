package mcp.mobius.waila.plugin.vanilla.provider.data;

import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.util.Uuids;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Tameable;

public enum PetOwnerDataProvider implements IDataProvider<Entity> {

    INSTANCE;

    @Override
    public void appendData(IDataWriter data, IServerAccessor<Entity> accessor, IPluginConfig config) {
        if (config.getBoolean(Options.PET_OWNER)) {
            var owner = ((Tameable) accessor.getTarget()).getOwner();
            if (owner != null) data.raw().put("owner", Uuids.INT_STREAM_CODEC, owner.getUuid());
        }
    }

}
