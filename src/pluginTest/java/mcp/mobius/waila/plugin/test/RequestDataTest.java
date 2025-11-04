package mcp.mobius.waila.plugin.test;

import com.google.common.base.Preconditions;
import io.netty.buffer.ByteBuf;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.text.Text;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.Identifier;
import net.minecraft.block.entity.BarrelBlockEntity;

public enum RequestDataTest implements IBlockComponentProvider, IDataProvider<BarrelBlockEntity> {

    INSTANCE;

    public static final Identifier ENABLED = Identifier.of("test:data.ctx");
    public static final Identifier RAW = Identifier.of("test:data.ctx.raw");
    public static final Identifier TYPED = Identifier.of("test:data.ctx.typed");

    public static final IData.Type<Ctx> CTX = IData.createType(Identifier.of("test:data.ctx.ctx"));
    public static final PacketCodec<ByteBuf, Ctx> CTX_CODEC = PacketCodecs.STRING.xmap(Ctx::new, Ctx::msg);

    public static final IData.Type<Data> DATA = IData.createType(Identifier.of("test:data.ctx.data"));
    public static final PacketCodec<ByteBuf, Data> DATA_CODEC = PacketCodecs.STRING.xmap(Data::new, Data::msg);

    @Override
    public void appendDataContext(IDataWriter ctx, IBlockAccessor accessor, IPluginConfig config) {
        Preconditions.checkState(accessor.getData().raw().isEmpty());
        Preconditions.checkState(accessor.getData().get(DATA) == null);

        if (!config.getBoolean(ENABLED)) return;

        if (config.getBoolean(RAW)) ctx.raw().putString("kyk", "NIHAHAHAHA");
        if (config.getBoolean(TYPED)) ctx.addImmediate(new Ctx("gomen yuuka"));
    }

    @Override
    public void appendData(IDataWriter data, IServerAccessor<BarrelBlockEntity> accessor, IPluginConfig config) {
        var raw = accessor.getContext().raw();
        if (raw.contains("kyk")) {
            data.raw().putString("kyk", raw.getString("kyk").orElseThrow());
        }

        data.add(DATA, res -> {
            var ctx = accessor.getContext().get(CTX);
            if (ctx == null) return;

            res.add(new Data(ctx.msg));
        });
    }

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        var raw = accessor.getData().raw();
        if (raw.contains("kyk")) {
            tooltip.addLine(Text.literal(raw.getString("kyk").orElseThrow()));
        }

        var data = accessor.getData().get(DATA);
        if (data != null) {
            tooltip.addLine(Text.literal(data.msg));
        }
    }

    public record Ctx(
        String msg
    ) implements IData {

        @Override
        public Type<? extends IData> type() {
            return CTX;
        }

    }

    public record Data(
        String msg
    ) implements IData {

        @Override
        public Type<? extends IData> type() {
            return DATA;
        }

    }


}
