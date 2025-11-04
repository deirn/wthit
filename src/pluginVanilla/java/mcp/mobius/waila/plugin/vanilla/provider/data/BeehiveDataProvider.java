package mcp.mobius.waila.plugin.vanilla.provider.data;

import java.util.ArrayList;
import java.util.List;

import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.util.WCodecs;
import mcp.mobius.waila.mixin.BeehiveBlockEntityAccess;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.Identifier;
import net.minecraft.entity.EntityType;
import net.minecraft.block.entity.BeehiveBlockEntity;
import org.jetbrains.annotations.Nullable;

public enum BeehiveDataProvider implements IDataProvider<BeehiveBlockEntity> {

    INSTANCE;

    public static final IData.Type<OccupantsData> OCCUPANTS = IData.createType(Identifier.ofVanilla("bee.occupants"));
    public static final PacketCodec<RegistryByteBuf, OccupantsData> OCCUPANTS_CODEC = PacketCodec.tuple(
        PacketCodec.tuple(
            PacketCodecs.registryValue(RegistryKeys.ENTITY_TYPE), OccupantsData.Occupant::entityType,
                WCodecs.nullable(PacketCodecs.STRING), OccupantsData.Occupant::customName,
            OccupantsData.Occupant::new).collect(PacketCodecs.toList()), OccupantsData::occupants,
        OccupantsData::new);

    @Override
    public void appendData(IDataWriter data, IServerAccessor<BeehiveBlockEntity> accessor, IPluginConfig config) {
        if (config.getBoolean(Options.BEE_HIVE_OCCUPANTS)) {
            var stored = ((BeehiveBlockEntityAccess) accessor.getTarget()).wthit_stored();
            if (!stored.isEmpty()) {
                var occupants = new ArrayList<OccupantsData.Occupant>(stored.size());

                for (var beeData : stored) {
                    var entityType = beeData.wthit_occupant().entityData().getType();
                    var beeNbt = beeData.wthit_occupant().entityData().copyNbtWithoutId();
                    var customName = beeNbt.getString("CustomName").orElse(null);
                    occupants.add(new OccupantsData.Occupant(entityType, customName));
                }

                data.addImmediate(new OccupantsData(occupants));
            }
        }
    }

    public record OccupantsData(List<Occupant> occupants) implements IData {

        public record Occupant(EntityType<?> entityType, @Nullable String customName) {}

        @Override
        public Type<? extends IData> type() {
            return OCCUPANTS;
        }

    }

}
