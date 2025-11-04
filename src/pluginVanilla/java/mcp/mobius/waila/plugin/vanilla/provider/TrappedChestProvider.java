package mcp.mobius.waila.plugin.vanilla.provider;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.block.ChestBlock.FACING;
import static net.minecraft.block.ChestBlock.CHEST_TYPE;
import static net.minecraft.block.ChestBlock.WATERLOGGED;

public enum TrappedChestProvider implements IBlockComponentProvider {

    INSTANCE;

    @Override
    public @Nullable BlockState getOverride(IBlockAccessor accessor, IPluginConfig config) {
        if (config.getBoolean(Options.OVERRIDE_TRAPPED_CHEST)) {
            var state = accessor.getBlockState();
            return Blocks.CHEST.getDefaultState()
                .with(FACING, state.get(FACING))
                .with(CHEST_TYPE, state.get(CHEST_TYPE))
                .with(WATERLOGGED, state.get(WATERLOGGED));
        }
        return null;
    }

}
