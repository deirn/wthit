package mcp.mobius.waila.api;

import mcp.mobius.waila.api.__internal__.ApiSide;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import net.minecraft.util.hit.HitResult;
import org.jetbrains.annotations.ApiStatus;

@ApiSide.ServerOnly
@ApiStatus.NonExtendable
public interface IServerAccessor<T> {

    World getWorld();

    ServerPlayerEntity getPlayer();

    <H extends HitResult> H getHitResult();

    T getTarget();

    /**
     * Returns additional context synced from the client.
     *
     * @see IBlockComponentProvider#appendDataContext(IDataWriter, IBlockAccessor, IPluginConfig)
     * @see IEntityComponentProvider#appendDataContext(IDataWriter, IEntityAccessor, IPluginConfig)
     */
    IDataReader getContext();

}
