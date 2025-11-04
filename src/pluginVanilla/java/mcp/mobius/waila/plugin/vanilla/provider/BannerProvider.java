package mcp.mobius.waila.plugin.vanilla.provider;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaConfig;
import mcp.mobius.waila.api.WailaConstants;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.text.Text;
import net.minecraft.block.entity.BannerBlockEntity;

public enum BannerProvider implements IBlockComponentProvider {

    INSTANCE;

    @Override
    public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        var data = accessor.getData().raw();

        BannerBlockEntity be = accessor.getBlockEntity();
        if (be == null) return;

        var name = be.getComponents().get(DataComponentTypes.ITEM_NAME);
        if (name == null) return;

        if (data.contains("customName")) {
            name = Text.literal(data.getString("customName") + " (").append(name).append(")");
        }

        tooltip.setLine(WailaConstants.OBJECT_NAME_TAG, IWailaConfig.get().getFormatter().blockName(name));
    }
}
