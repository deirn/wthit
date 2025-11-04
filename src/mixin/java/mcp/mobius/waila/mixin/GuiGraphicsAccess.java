package mcp.mobius.waila.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DrawContext.class)
public interface GuiGraphicsAccess {

    @Accessor("state")
    GuiRenderState wthit_guiRenderState();

}
