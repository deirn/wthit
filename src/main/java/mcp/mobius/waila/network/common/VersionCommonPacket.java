package mcp.mobius.waila.network.common;

import java.util.function.Consumer;

import lol.bai.badpackets.api.config.ConfigPackets;
import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.api.WailaConstants;
import mcp.mobius.waila.network.Packet;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

import static mcp.mobius.waila.mcless.network.NetworkConstants.NETWORK_VERSION;

public class VersionCommonPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("version"));
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, Payload::version,
        Payload::new);

    @Override
    public void common() {
        ConfigPackets.registerServerChannel(TYPE, CODEC);
        ConfigPackets.registerClientChannel(TYPE, CODEC);
        PlayPackets.registerServerChannel(TYPE, CODEC);

        ConfigPackets.registerServerReceiver(TYPE, (context, payload) -> receive(context.handler()::disconnect, payload));
        PlayPackets.registerServerReceiver(TYPE, (context, payload) -> receive(context.handler()::disconnect, payload));
    }

    @Override
    public void client() {
        ConfigPackets.registerClientReceiver(TYPE, (context, payload) -> receive(context::disconnect, payload));
    }

    private void receive(Consumer<Text> disconnector, Payload payload) {
        if (payload.version() != NETWORK_VERSION) disconnector.accept(Text.literal(
            WailaConstants.MOD_NAME + " network version mismatch! " +
                "Server version is " + NETWORK_VERSION + " while client version is " + payload.version()));
    }

    public record Payload(
        int version
    ) implements CustomPayload {

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
