package mcp.mobius.waila.api.util;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class WCodecs {

    public static <B extends ByteBuf, V> @NotNull PacketCodec<B, @Nullable V> nullable(PacketCodec<B, V> codec) {
        return new PacketCodec<>() {
            @Override
            @SuppressWarnings("NullableProblems")
            public @Nullable V decode(B b) {
                return PacketByteBuf.readNullable(b, codec);
            }

            @Override
            public void encode(B o, V v) {
                PacketByteBuf.writeNullable(o, v, codec);
            }
        };
    }

    private WCodecs() {
    }

}
