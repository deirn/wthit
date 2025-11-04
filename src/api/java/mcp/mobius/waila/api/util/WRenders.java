package mcp.mobius.waila.api.util;

import mcp.mobius.waila.api.__internal__.ApiSide;
import mcp.mobius.waila.api.__internal__.IClientApiService;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.GuiRenderState;

@ApiSide.ClientOnly
public final class WRenders {

    public static GuiRenderState state(DrawContext ctx) {
        return IClientApiService.INSTANCE.getRenderState(ctx);
    }

    public static ScreenRect scissor(DrawContext ctx) {
        return IClientApiService.INSTANCE.peekScissorStack(ctx);
    }

    private WRenders() {
    }

}
