package mcp.mobius.waila.plugin.vanilla.provider.data;

import java.util.ArrayList;
import java.util.List;

import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.data.ItemData;
import mcp.mobius.waila.mixin.ChiseledBookShelfBlockEntityAccess;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.Identifier;
import net.minecraft.item.ItemStack;
import net.minecraft.block.entity.ChiseledBookshelfBlockEntity;

public enum ChiseledBookShelfDataProvider implements IDataProvider<ChiseledBookshelfBlockEntity> {

    INSTANCE;

    public static final IData.Type<Data> DATA = IData.createType(Identifier.ofVanilla("chiseled_bookshelf"));
    public static final PacketCodec<RegistryByteBuf, Data> DATA_CODEC = PacketCodec.tuple(
        PacketCodecs.collection(ArrayList::new, ItemStack.OPTIONAL_PACKET_CODEC), Data::items,
        Data::new);

    @Override
    public void appendData(IDataWriter data, IServerAccessor<ChiseledBookshelfBlockEntity> accessor, IPluginConfig config) {
        data.blockAll(ItemData.TYPE);

        if (config.getBoolean(Options.BOOK_BOOKSHELF)) data.add(DATA, res -> {
            var bookshelf = (ChiseledBookShelfBlockEntityAccess) accessor.getTarget();
            res.add(new Data(bookshelf.wthit_items()));
        });
    }

    public record Data(
        List<ItemStack> items
    ) implements IData {

        @Override
        public Type<? extends IData> type() {
            return DATA;
        }

    }

}
