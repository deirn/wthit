package mcp.mobius.waila.network.play.s2c;

import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.access.DataReader;
import mcp.mobius.waila.access.DataType;
import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.network.Packet;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public class TypedDataResponsePlayS2CPacket implements Packet {

    public static final Identifier ID = Waila.id("data_typed");
    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(ID);
    public static final PacketCodec<RegistryByteBuf, Payload> CODEC = PacketCodec.tuple(
        DataType.CODEC, Payload::data,
        Payload::new);

    @Override
    public void common() {
        PlayPackets.registerClientChannel(TYPE, CODEC);
    }

    @Override
    public void client() {
        PlayPackets.registerClientReceiver(TYPE, (context, payload) -> DataReader.CLIENT.add(payload.data));
    }

    public record Payload(
        IData data
    ) implements CustomPayload {

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
