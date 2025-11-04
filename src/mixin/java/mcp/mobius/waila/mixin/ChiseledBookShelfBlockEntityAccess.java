package mcp.mobius.waila.mixin;

import net.minecraft.util.collection.DefaultedList;
import net.minecraft.item.ItemStack;
import net.minecraft.block.entity.ChiseledBookshelfBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChiseledBookshelfBlockEntity.class)
public interface ChiseledBookShelfBlockEntityAccess {

    @Accessor("heldStacks")
    DefaultedList<ItemStack> wthit_items();

}
