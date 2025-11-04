package mcp.mobius.waila.gui.hud;

import java.util.Random;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.render.VertexConsumer;
import mcp.mobius.waila.WailaClient;
import mcp.mobius.waila.api.ITooltipComponent;
import mcp.mobius.waila.api.util.WRenders;
import mcp.mobius.waila.util.DisplayUtil;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

public abstract class ComponentRenderer {

    private static final Random RANDOM = new Random();

    public abstract void render(DrawContext ctx, ITooltipComponent component, int x, int y, int cw, int ch, RenderTickCounter delta);

    private static @Nullable ComponentRenderer current = null;

    public static ComponentRenderer get() {
        if (current == null) current = Default.INSTANCE;
        return current;
    }

    public static void set(@Nullable ComponentRenderer value) {
        if (value == null) value = Default.INSTANCE;
        current = value;
    }

    public static class Default extends ComponentRenderer {

        public static final Default INSTANCE = new Default();

        @Override
        public void render(DrawContext ctx, ITooltipComponent component, int x, int y, int cw, int ch, RenderTickCounter delta) {
            component.render(ctx, x, y, delta);

            if (WailaClient.showComponentBounds) {
                ctx.createNewRootLayer();
                renderBounds(ctx, x, y, cw, ch, 1f);
            }
        }

        public static void renderBounds(DrawContext ctx, int x, int y, int cw, int ch, float v) {
            ctx.getMatrices().pushMatrix();
            var scale = (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
            ctx.getMatrices().scale(1 / scale, 1 / scale);

            var bx = MathHelper.floor(x * scale + 0.5);
            var by = MathHelper.floor(y * scale + 0.5);
            var bw = MathHelper.floor(cw * scale + 0.5);
            var bh = MathHelper.floor(ch * scale + 0.5);
            var color = (0xFF << 24) + MathHelper.hsvToRgb(RANDOM.nextFloat(), RANDOM.nextFloat(), v);

            WRenders.state(ctx).addSimpleElement(new BoundsRenderState(new Matrix3x2f(ctx.getMatrices()), new ScreenRect(bx, by, bw, bh), color));
            ctx.getMatrices().popMatrix();
        }

    }

    private record BoundsRenderState(Matrix3x2f pose, ScreenRect bounds, int color) implements SimpleGuiElementRenderState {

        @Override
        public void setupVertices(VertexConsumer buf) {
            DisplayUtil.renderRectBorder(pose, buf, bounds.getLeft(), bounds.getTop(), bounds.width(), bounds.height(), 1, color, color);
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.empty();
        }

        @Override
        public @Nullable ScreenRect scissorArea() {
            return null;
        }

    }

}
