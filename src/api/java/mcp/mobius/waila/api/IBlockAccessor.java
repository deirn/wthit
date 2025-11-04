package mcp.mobius.waila.api;

import mcp.mobius.waila.api.__internal__.ApiSide;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Used to get some basic data out of the game without having to request direct access to the game engine.
 */
@ApiSide.ClientOnly
@ApiStatus.NonExtendable
public interface IBlockAccessor {

    World getWorld();

    PlayerEntity getPlayer();

    Block getBlock();

    BlockState getBlockState();

    @Nullable <T extends BlockEntity> T getBlockEntity();

    BlockHitResult getBlockHitResult();

    BlockPos getPosition();

    @Nullable Vec3d getRenderingPosition();

    long getServerDataTime();

    IDataReader getData();

    Direction getSide();

    ItemStack getStack();

    int getUpdateId();

    Vec3d getRayCastOrigin();

    Vec3d getRayCastDirection();

    double getRayCastMaxDistance();

    float getFrameTime();

}
