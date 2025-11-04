package mcp.mobius.waila.mixin;

import java.util.List;

import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntryListWidget.class)
public interface AbstractSelectionListAccess {

    @Accessor("children")
    <T> List<T> wthit_children();

    @Invoker("recalculateAllChildrenPositions")
    void wthit_repositionEntries();

}
