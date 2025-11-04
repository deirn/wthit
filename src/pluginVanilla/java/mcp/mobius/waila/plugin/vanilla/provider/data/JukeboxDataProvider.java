package mcp.mobius.waila.plugin.vanilla.provider.data;

import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.data.ItemData;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.Identifier;
import net.minecraft.block.entity.JukeboxBlockEntity;

public enum JukeboxDataProvider implements IDataProvider<JukeboxBlockEntity> {

    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(Identifier.ofVanilla("jukebox"));
    public static final PacketCodec<RegistryByteBuf, Data> DATA_CODEC = PacketCodec.tuple(
        TextCodecs.REGISTRY_PACKET_CODEC, Data::record,
        Data::new);

    @Override
    public void appendData(IDataWriter data, IServerAccessor<JukeboxBlockEntity> accessor, IPluginConfig config) {
        if (!config.getBoolean(Options.JUKEBOX_RECORD)) return;

        var song = accessor.getTarget().getManager().getSong();
        if (song != null) {
            data.addImmediate(new Data(song.description()));
            data.blockAll(ItemData.TYPE);
        }
    }

    public record Data(
            Text record
    ) implements IData {

        @Override
        public Type<? extends IData> type() {
            return DATA;
        }

    }

}
