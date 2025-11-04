package mcp.mobius.waila.plugin.core.provider;

import mcp.mobius.waila.api.IBlacklistConfig;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IModInfo;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITargetRedirector;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.ITooltipComponent;
import mcp.mobius.waila.api.IWailaConfig;
import mcp.mobius.waila.api.WailaConstants;
import mcp.mobius.waila.api.component.ItemComponent;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.block.FluidBlock;
import org.jetbrains.annotations.Nullable;

public enum BlockProvider implements IBlockComponentProvider {

    INSTANCE;

    @Override
    public @Nullable ITargetRedirector.Result redirect(ITargetRedirector redirect, IBlockAccessor accessor, IPluginConfig config) {
        var blacklist = IBlacklistConfig.get();
        if (blacklist.contains(accessor.getBlock())) return redirect.toBehind();

        var blockEntity = accessor.getBlockEntity();
        if (blockEntity != null && blacklist.contains(blockEntity)) return redirect.toBehind();

        return null;
    }

    @Override
    public ITooltipComponent getIcon(IBlockAccessor accessor, IPluginConfig config) {
        return new ItemComponent(accessor.getBlockState().getPickStack(accessor.getWorld(), accessor.getPosition(), true));
    }

    @Override
    public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (accessor.getBlock() instanceof FluidBlock) {
            return;
        }

        var block = accessor.getBlock();
        var data = accessor.getData().raw();
        var name = block.getName();

        if (data.contains("customName")) {
            name = Text.literal(data.getString("customName").orElseThrow()).append(" (").append(name).append(")");
        }

        var formatter = IWailaConfig.get().getFormatter();
        tooltip.setLine(WailaConstants.OBJECT_NAME_TAG, formatter.blockName(name));
        if (config.getBoolean(WailaConstants.CONFIG_SHOW_REGISTRY)) {
            tooltip.setLine(WailaConstants.REGISTRY_NAME_TAG, formatter.registryName(Registries.BLOCK.getId(block)));
        }
    }

    @Override
    public void appendTail(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (config.getBoolean(WailaConstants.CONFIG_SHOW_MOD_NAME)) {
            tooltip.setLine(WailaConstants.MOD_NAME_TAG, IWailaConfig.get().getFormatter().modName(IModInfo.get(accessor.getBlock()).getName()));
        }
    }

}
