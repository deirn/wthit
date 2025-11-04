package mcp.mobius.waila.network.common.s2c;

import java.util.ArrayList;
import java.util.List;

import lol.bai.badpackets.api.config.ConfigPackets;
import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.network.Packet;
import mcp.mobius.waila.plugin.PluginInfo;
import mcp.mobius.waila.plugin.PluginLoader;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public class PluginSyncCommonS2CPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("plugin"));
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.tuple(
        PacketCodecs.collection(ArrayList::new, Identifier.PACKET_CODEC), Payload::plugins,
        Payload::new);

    @Override
    public void common() {
        ConfigPackets.registerClientChannel(TYPE, CODEC);
        PlayPackets.registerClientChannel(TYPE, CODEC);
    }

    @Override
    public void client() {
        ConfigPackets.registerClientReceiver(TYPE, (context, payload) -> receive(payload));
        PlayPackets.registerClientReceiver(TYPE, (context, payload) -> receive(payload));
    }

    private static void receive(Payload payload) {
        PluginInfo.refresh();

        for (var plugin : payload.plugins) {
            PluginInfo.get(plugin).setDisabledOnServer(true);
        }

        PluginLoader.INSTANCE.loadPlugins();
    }

    public record Payload(
        List<Identifier> plugins
    ) implements CustomPayload {

        public Payload() {
            this(PluginInfo.getAll().stream()
                .filter(it -> !it.isEnabled())
                .map(PluginInfo::getPluginId)
                .toList());
        }

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
