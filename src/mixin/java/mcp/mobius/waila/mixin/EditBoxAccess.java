package mcp.mobius.waila.mixin;

import java.util.function.Predicate;

import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TextFieldWidget.class)
public interface EditBoxAccess {

    @Accessor("text")
    String wthit_value();

    @Accessor("text")
    void wthit_value(String value);

    @Accessor("selectionEnd")
    int wthit_highlightPos();

    @Accessor("maxLength")
    int wthit_maxLength();

    @Accessor("textPredicate")
    Predicate<String> wthit_filter();

    @Invoker("onChanged")
    void wthit_onValueChange(String $$0);

    @Invoker("isEditable")
    boolean wthit_isEditable();

}
