package mcp.mobius.waila.api.component;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.render.VertexConsumer;
import mcp.mobius.waila.api.ITooltipComponent;
import mcp.mobius.waila.api.util.WRenders;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.Sprite;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

/**
 * Component that renders a bar with a texture as the foreground.
 */
public class SpriteBarComponent implements ITooltipComponent {

    public SpriteBarComponent(float ratio, Identifier texture, float u0, float u1, float v0, float v1, int regionWidth, int regionHeight, int tint, Text text) {
        this.ratio = ratio;
        this.texture = texture;
        this.u0 = u0;
        this.u1 = u1;
        this.v0 = v0;
        this.v1 = v1;
        this.spriteTint = tint;
        this.regionWidth = regionWidth;
        this.regionHeight = regionHeight;
        this.text = text;
    }

    public SpriteBarComponent(float ratio, Sprite sprite, int regionWidth, int regionHeight, int tint, Text text) {
        this(ratio, sprite.getAtlasId(), sprite.getMinU(), sprite.getMaxU(), sprite.getMinV(), sprite.getMaxV(), regionWidth, regionHeight, tint, text);
    }

    private final float ratio;
    private final Identifier texture;
    private final float u0, u1, v0, v1;
    private final int spriteTint;
    private final int regionWidth;
    private final int regionHeight;
    private final Text text;

    @Override
    public int getWidth() {
        return Math.max(MinecraftClient.getInstance().textRenderer.getWidth(text), BarComponent.WIDTH);
    }

    @Override
    public int getHeight() {
        return BarComponent.HEIGHT;
    }

    @Override
    public void render(DrawContext ctx, int x, int y, RenderTickCounter delta) {
        var ps = ctx.getMatrices();

        BarComponent.renderBar(ctx, x, y, BarComponent.WIDTH, BarComponent.V0_BG, 0xFFAAAAAA);

        var mw = (int) (BarComponent.WIDTH * ratio);
        if (mw > 0) {
            var mx = x + mw;
            var my = y + BarComponent.HEIGHT;
            ctx.enableScissor(x + 1, y + 1, mx - 1, my - 1);
            ps.pushMatrix();
            WRenders.state(ctx).addSimpleElement(new ForegroundRenderState(new Matrix3x2f(ps), WRenders.scissor(ctx), new ScreenRect(x, y, mw, BarComponent.HEIGHT), mx, my));
            ps.popMatrix();
            ctx.disableScissor();
        }

        ctx.createNewRootLayer();
        BarComponent.renderText(ctx, text, x, y);
    }

    private class ForegroundRenderState implements SimpleGuiElementRenderState {

        final Matrix3x2f pose;
        final ScreenRect scissorArea;
        final ScreenRect bounds;
        final TextureSetup textureSetup;
        final int mx, my;

        private ForegroundRenderState(Matrix3x2f pose, ScreenRect scissorArea, ScreenRect bounds, int mx, int my) {
            this.pose = pose;
            this.scissorArea = scissorArea;
            this.bounds = bounds;
            this.mx = mx;
            this.my = my;

            textureSetup = TextureSetup.withoutGlTexture(MinecraftClient.getInstance().getTextureManager().getTexture(texture).getGlTextureView());
        }

        @Override
        public void setupVertices(VertexConsumer buffer) {
            for (var px1 = bounds.getLeft(); px1 < mx; px1 += regionWidth) {
                var px2 = px1 + regionWidth;

                for (var py1 = bounds.getTop(); py1 < my; py1 += regionHeight) {
                    var py2 = py1 + regionHeight;

                    buffer.vertex(pose, px1, py2).texture(u0, v1).color(spriteTint);
                    buffer.vertex(pose, px2, py2).texture(u1, v1).color(spriteTint);
                    buffer.vertex(pose, px2, py1).texture(u1, v0).color(spriteTint);
                    buffer.vertex(pose, px1, py1).texture(u0, v0).color(spriteTint);
                }
            }
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI_TEXTURED;
        }

        @Override
        public TextureSetup textureSetup() {
            return textureSetup;
        }

        @Override
        public @Nullable ScreenRect scissorArea() {
            return scissorArea;
        }

        @Override
        public @Nullable ScreenRect bounds() {
            return bounds;
        }

    }

}
