package mcp.mobius.waila.mixin;

import net.minecraft.text.Text;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityAccess {

    @Invoker("getDefaultName")
    Text wthit_getTypeName();

}
