package mcp.mobius.waila.network.common.s2c;

import java.util.HashSet;
import java.util.Set;

import lol.bai.badpackets.api.config.ConfigPackets;
import lol.bai.badpackets.api.play.PlayPackets;
import mcp.mobius.waila.Waila;
import mcp.mobius.waila.network.Packet;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public class BlacklistSyncCommonS2CPacket implements Packet {

    public static final CustomPayload.Id<Payload> TYPE = new CustomPayload.Id<>(Waila.id("blacklist"));
    public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.tuple(
        PacketCodecs.collection(HashSet::new, PacketCodecs.STRING), Payload::blockRules,
        PacketCodecs.collection(HashSet::new, PacketCodecs.STRING), Payload::blockEntityRules,
        PacketCodecs.collection(HashSet::new, PacketCodecs.STRING), Payload::entityRules,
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
        Waila.BLACKLIST_CONFIG.get().getView().sync(payload.blockRules, payload.blockEntityRules, payload.entityRules);
    }

    public record Payload(
        Set<String> blockRules,
        Set<String> blockEntityRules,
        Set<String> entityRules
    ) implements CustomPayload {

        public Payload() {
            this(Waila.BLACKLIST_CONFIG.get().blocks, Waila.BLACKLIST_CONFIG.get().blockEntityTypes, Waila.BLACKLIST_CONFIG.get().entityTypes);
        }

        @Override
        public Id<? extends CustomPayload> getId() {
            return TYPE;
        }

    }

}
