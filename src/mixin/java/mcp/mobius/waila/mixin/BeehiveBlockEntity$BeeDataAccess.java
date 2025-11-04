package mcp.mobius.waila.mixin;

import net.minecraft.block.entity.BeehiveBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.block.entity.BeehiveBlockEntity$Bee")
public interface BeehiveBlockEntity$BeeDataAccess {

    @Accessor("data")
    BeehiveBlockEntity.BeeData wthit_occupant();

}
