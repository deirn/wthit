package mcp.mobius.waila.mixin;

import net.minecraft.client.gui.widget.TabButtonWidget;
import net.minecraft.client.gui.widget.TabNavigationWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TabNavigationWidget.class)
public interface TabNavigationBarAccess {

    @Invoker("getCurrentTabButton")
    TabButtonWidget wthit_currentTabButton();

}
