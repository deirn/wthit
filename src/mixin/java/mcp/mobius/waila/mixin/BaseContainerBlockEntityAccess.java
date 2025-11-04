package mcp.mobius.waila.mixin;

import net.minecraft.inventory.ContainerLock;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LockableContainerBlockEntity.class)
public interface BaseContainerBlockEntityAccess {

    @Accessor("lock")
    ContainerLock wthit_lockKey();

    @Accessor("lock")
    void wthit_lockKey(ContainerLock lockKey);

}
