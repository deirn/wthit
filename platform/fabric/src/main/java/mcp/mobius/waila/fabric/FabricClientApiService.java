package mcp.mobius.waila.fabric;

import mcp.mobius.waila.service.ClientApiService;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;

public class FabricClientApiService extends ClientApiService {

    @Override
    public ScreenRect peekScissorStack(DrawContext ctx) {
        return ctx.scissorStack.peekLast();
    }

}
