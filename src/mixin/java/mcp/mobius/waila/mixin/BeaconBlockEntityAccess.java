package mcp.mobius.waila.mixin;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.block.entity.BeaconBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BeaconBlockEntity.class)
public interface BeaconBlockEntityAccess {

    @Nullable
    @Accessor("primary")
    RegistryEntry<StatusEffect> wthit_primaryPower();

    @Nullable
    @Accessor("secondary")
    RegistryEntry<StatusEffect> wthit_secondaryPower();

    @Accessor("level")
    int wthit_levels();

}
