package mcp.mobius.waila.network.play.s2c;

import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.buildconst.Tl;
import mcp.mobius.waila.debug.DumpGenerator;
import mcp.mobius.waila.network.Packet;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public class GenerateClientDumpPlayS2CPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("generate_client_dump"));
    public static final Payload PAYLOAD = new Payload();
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.unit(PAYLOAD);

    @Override
    public void common() {
        PlayPackets.registerClientChannel(TYPE, CODEC);
    }

    @Override
    public void client() {
        PlayPackets.registerClientReceiver(TYPE, (context, payload) -> {
            var client = context.client();
            var path = DumpGenerator.generate(DumpGenerator.CLIENT);
            if (path != null && client.player != null) {
                Text pathComponent = Text.literal(path.toString()).styled(style -> style
                    .withUnderline(true)
                    .withClickEvent(new ClickEvent.OpenFile(path.toString())));
                client.player.sendMessage(Text.translatable(Tl.Command.CLIENT_DUMP_SUCCESS, pathComponent), false);
            }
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
