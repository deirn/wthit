package mcp.mobius.waila.api.__internal__;

import net.minecraft.client.render.VertexConsumer;
import mcp.mobius.waila.api.ITooltipComponent;
import mcp.mobius.waila.api.IWailaConfig;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix3x2f;

/** @hidden */
@ApiStatus.Internal
public interface IClientApiService {

    IClientApiService INSTANCE = Internals.loadService(IClientApiService.class);

    GuiRenderState getRenderState(DrawContext ctx);

    ScreenRect peekScissorStack(DrawContext ctx);

    void renderComponent(DrawContext ctx, ITooltipComponent component, int x, int y, RenderTickCounter delta);

    void fillGradient(Matrix3x2f matrix, VertexConsumer buf, int x, int y, int w, int h, int start, int end);

    void renderRectBorder(Matrix3x2f matrix, VertexConsumer buf, int x, int y, int w, int h, int s, int gradStart, int gradEnd);

    IWailaConfig getConfig();

}
