package mcp.mobius.waila.network.play.c2s;

import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.network.Packet;
import mcp.mobius.waila.network.common.s2c.BlacklistSyncCommonS2CPacket;
import mcp.mobius.waila.network.common.s2c.ConfigSyncCommonS2CPacket;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public class ConfigSyncRequestPlayC2SPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("config_sync_req"));
    public static final Payload PAYLOAD = new Payload();
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.unit(PAYLOAD);

    @Override
    public void common() {
        PlayPackets.registerServerChannel(TYPE, CODEC);
        PlayPackets.registerServerReceiver(TYPE, (context, payload) -> {
            context.send(new BlacklistSyncCommonS2CPacket.Payload());
            context.send(new ConfigSyncCommonS2CPacket.Payload());
        });
    }

    public static class Payload implements CustomPayload {

        private Payload() {
        }

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
