package mcp.mobius.waila.plugin.vanilla.provider.data;

import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.Identifier;
import net.minecraft.entity.passive.BeeEntity;

public enum BeeDataProvider implements IDataProvider<BeeEntity> {

    INSTANCE;

    public static final IData.Type<HivePosData> HIVE_POS = IData.createType(Identifier.ofVanilla("bee.hive_pos"));
    public static final PacketCodec<RegistryByteBuf, HivePosData> HIVE_POS_CODEC = PacketCodec.tuple(
        BlockPos.PACKET_CODEC, HivePosData::pos,
        HivePosData::new);

    @Override
    public void appendData(IDataWriter data, IServerAccessor<BeeEntity> accessor, IPluginConfig config) {
        if (config.getBoolean(Options.BEE_HIVE_POS)) {
            var hivePos = accessor.getTarget().getHivePos();
            if (hivePos != null) {
                data.addImmediate(new HivePosData(hivePos));
            }
        }
    }

    public record HivePosData(BlockPos pos) implements IData {

        @Override
        public Type<? extends IData> type() {
            return HIVE_POS;
        }

    }

}
