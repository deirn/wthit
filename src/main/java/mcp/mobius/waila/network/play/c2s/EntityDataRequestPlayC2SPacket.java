package mcp.mobius.waila.network.play.c2s;

import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.access.DataReader;
import mcp.mobius.waila.access.DataWriter;
import mcp.mobius.waila.access.ServerAccessor;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.config.PluginConfig;
import mcp.mobius.waila.network.Packet;
import mcp.mobius.waila.registry.Registrar;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;

public class EntityDataRequestPlayC2SPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("entity"));
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, Payload::entityId,
        PacketCodec.tuple(
            PacketCodecs.DOUBLE, Vec3d::getX,
            PacketCodecs.DOUBLE, Vec3d::getY,
            PacketCodecs.DOUBLE, Vec3d::getZ,
            Vec3d::new), Payload::hitPos,
        Payload::new);

    @Override
    public void common() {
        PlayPackets.registerServerChannel(TYPE, CODEC);
        PlayPackets.registerServerReceiver(TYPE, (context, payload) -> {
            var player = context.player();
            var entityId = payload.entityId;
            var hitPos = payload.hitPos;

            var registrar = Registrar.get();
            var world = player.getEntityWorld();
            var entity = world.getEntityById(entityId);

            if (entity == null) {
                return;
            }

            var raw = DataWriter.SERVER.reset();
            IServerAccessor<Entity> accessor = ServerAccessor.INSTANCE.set(world, player, new EntityHitResult(entity, hitPos), entity);

            for (var provider : registrar.entityData.get(entity)) {
                DataWriter.SERVER.tryAppend(player, provider.instance(), accessor, PluginConfig.SERVER, IDataProvider::appendData);
            }

            raw.putInt("WailaEntityID", entity.getId());
            raw.putLong("WailaTime", System.currentTimeMillis());

            DataWriter.SERVER.send(context, player);
            DataReader.SERVER.reset(null);
        });
    }

    public record Payload(
            int entityId,
            Vec3d hitPos
    ) implements CustomPayload {

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
