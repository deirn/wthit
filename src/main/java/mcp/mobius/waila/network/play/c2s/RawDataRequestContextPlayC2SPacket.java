package mcp.mobius.waila.network.play.c2s;

import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.access.DataReader;
import mcp.mobius.waila.network.Packet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public class RawDataRequestContextPlayC2SPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("ctx"));
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.tuple(
        PacketCodecs.NBT_COMPOUND, Payload::ctx,
        Payload::new);

    @Override
    public void common() {
        PlayPackets.registerServerChannel(TYPE, CODEC);
        PlayPackets.registerServerReceiver(TYPE, (context, payload) -> DataReader.SERVER.reset(payload.ctx));
    }

    public record Payload(
            NbtCompound ctx
    ) implements CustomPayload {

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
