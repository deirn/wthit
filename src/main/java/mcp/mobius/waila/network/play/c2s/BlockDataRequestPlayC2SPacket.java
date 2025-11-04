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
import net.minecraft.registry.Registries;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.hit.BlockHitResult;

public class BlockDataRequestPlayC2SPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("block"));
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.of(
        (p, buf) -> buf.writeBlockHitResult(p.hitResult),
        buf -> new Payload(buf.readBlockHitResult()));

    @Override
    public void common() {
        PlayPackets.registerServerChannel(TYPE, CODEC);
        PlayPackets.registerServerReceiver(TYPE, (context, payload) -> {
            var player = context.player();
            var hitResult = payload.hitResult;

            var registrar = Registrar.get();
            var world = player.getEntityWorld();
            var pos = hitResult.getBlockPos();

            //noinspection deprecation
            if (!world.isChunkLoaded(pos)) {
                return;
            }

            var blockEntity = world.getBlockEntity(pos);
            if (blockEntity == null) {
                return;
            }

            var state = world.getBlockState(pos);
            var raw = DataWriter.SERVER.reset();
            IServerAccessor<BlockEntity> accessor = ServerAccessor.INSTANCE.set(world, player, hitResult, blockEntity);

            for (var provider : registrar.blockData.get(blockEntity)) {
                DataWriter.SERVER.tryAppend(player, provider.instance(), accessor, PluginConfig.SERVER, IDataProvider::appendData);
            }

            for (var provider : registrar.blockData.get(state.getBlock())) {
                DataWriter.SERVER.tryAppend(player, provider.instance(), accessor, PluginConfig.SERVER, IDataProvider::appendData);
            }

            raw.putInt("x", pos.getX());
            raw.putInt("y", pos.getY());
            raw.putInt("z", pos.getZ());
            //noinspection ConstantConditions
            raw.putString("id", Registries.BLOCK_ENTITY_TYPE.getId(blockEntity.getType()).toString());
            raw.putLong("WailaTime", System.currentTimeMillis());

            DataWriter.SERVER.send(context, player);
            DataReader.SERVER.reset(null);
        });
    }

    public record Payload(
            BlockHitResult hitResult
    ) implements CustomPayload {

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
