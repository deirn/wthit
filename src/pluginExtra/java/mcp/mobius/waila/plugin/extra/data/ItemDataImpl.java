package mcp.mobius.waila.plugin.extra.data;

import java.util.ArrayList;

import mcp.mobius.waila.api.IData;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.data.ItemData;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.ComponentChanges;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemDataImpl extends ItemData {

    private static final PacketCodec<RegistryByteBuf, RegistryEntry<Item>> ITEM_CODEC = PacketCodecs.registryEntry(RegistryKeys.ITEM);
    public static final PacketCodec<RegistryByteBuf, ItemDataImpl> CODEC = PacketCodec.of((d, buf) -> {
        var syncNbt = d.config.getBoolean(CONFIG_SYNC_NBT);
        buf.writeBoolean(syncNbt);
        buf.writeVarInt(d.items.size());

        for (var stack : d.items) {
            if (stack.isEmpty()) {
                buf.writeBoolean(true);
            } else {
                buf.writeBoolean(false);
                ITEM_CODEC.encode(buf, stack.getRegistryEntry());
                buf.writeVarInt(stack.getCount());
                if (syncNbt) ComponentChanges.PACKET_CODEC.encode(buf, stack.getComponentChanges());
            }
        }
    }, buf -> {
        //noinspection DataFlowIssue
        var d = new ItemDataImpl(null);

        d.syncNbt = buf.readBoolean();
        var size = buf.readVarInt();
        d.ensureSpace(size);

        for (var i = 0; i < size; i++) {
            if (buf.readBoolean()) continue;

            var item = ITEM_CODEC.decode(buf);
            var count = buf.readVarInt();
            var data = d.syncNbt ? ComponentChanges.PACKET_CODEC.decode(buf) : ComponentChanges.EMPTY;

            var stack = new ItemStack(item, count, data);
            d.add(stack);
        }

        return d;
    });

    private final IPluginConfig config;
    private boolean syncNbt;

    public ItemDataImpl(IPluginConfig config) {
        this.config = config;
    }

    @Override
    public Type<? extends IData> type() {
        return TYPE;
    }

    public ArrayList<ItemStack> items() {
        return items;
    }

    public boolean syncNbt() {
        return syncNbt;
    }

}
