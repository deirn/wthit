package mcp.mobius.waila.mixin;

import java.util.Map;

import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyBinding.class)
public interface KeyMappingAccess {

    @Accessor("KEYS_BY_ID")
    static Map<String, KeyBinding> wthit_all() {
        throw new AssertionError();
    }

}
