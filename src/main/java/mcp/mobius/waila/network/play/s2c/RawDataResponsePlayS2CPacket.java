package mcp.mobius.waila.network.play.s2c;

import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.access.DataReader;
import mcp.mobius.waila.network.Packet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public class RawDataResponsePlayS2CPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("data"));
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.tuple(
        PacketCodecs.NBT_COMPOUND, Payload::data,
        Payload::new);

    @Override
    public void common() {
        PlayPackets.registerClientChannel(TYPE, CODEC);
    }

    @Override
    public void client() {
        PlayPackets.registerClientReceiver(TYPE, (context, payload) -> DataReader.CLIENT.reset(payload.data));
    }

    public record Payload(
            NbtCompound data
    ) implements CustomPayload {

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
