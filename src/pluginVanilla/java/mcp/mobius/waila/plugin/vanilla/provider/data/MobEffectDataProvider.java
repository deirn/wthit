package mcp.mobius.waila.plugin.vanilla.provider.data;

import java.util.ArrayList;
import java.util.List;

import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.Identifier;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.LivingEntity;

public enum MobEffectDataProvider implements IDataProvider<LivingEntity> {

    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(Identifier.ofVanilla("mob_effects"));
    public static final PacketCodec<RegistryByteBuf, Data> DATA_CODEC = PacketCodec.tuple(
        PacketCodecs.collection(ArrayList::new, StatusEffectInstance.PACKET_CODEC), Data::list,
        Data::new);

    @Override
    public void appendData(IDataWriter data, IServerAccessor<LivingEntity> accessor, IPluginConfig config) {
        if (config.getBoolean(Options.EFFECT_MOB)) data.add(DATA, res -> res.add(new Data(accessor
            .getTarget()
            .getStatusEffects()
            .stream()
            .filter(it -> it.shouldShowParticles() || config.getBoolean(Options.EFFECT_HIDDEN_MOB))
            .toList())));
    }

    public record Data(
        List<StatusEffectInstance> list
    ) implements IData {

        @Override
        public Type<? extends IData> type() {
            return DATA;
        }

    }

}
