package mcp.mobius.waila.network.play.c2s;

import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.access.DataReader;
import mcp.mobius.waila.access.DataType;
import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.network.Packet;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public class TypedDataRequestContextPlayC2SPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("ctx_typed"));
    public static final PacketCodec<RegistryByteBuf, Payload> CODEC = PacketCodec.tuple(
        DataType.CODEC, Payload::ctx,
        Payload::new);

    @Override
    public void common() {
        PlayPackets.registerServerChannel(TYPE, CODEC);
        PlayPackets.registerServerReceiver(TYPE, (context, payload) -> DataReader.SERVER.add(payload.ctx));
    }

    public record Payload(
        IData ctx
    ) implements CustomPayload {

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
