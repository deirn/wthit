package mcp.mobius.waila.api.component;

import mcp.mobius.waila.api.ITooltipComponent;
import mcp.mobius.waila.api.WailaConstants;
import mcp.mobius.waila.api.__internal__.ApiSide;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

/**
 * Component that renders a colored bar.
 */
@ApiSide.ClientOnly
public class BarComponent implements ITooltipComponent {

    /**
     * @param ratio the ratio of the filled bar between 0.0f and 1.0f
     * @param color the bar color, <b>0xAARRGGBB</b>
     */
    public BarComponent(float ratio, int color) {
        this(ratio, color, ScreenTexts.EMPTY);
    }

    /**
     * @param ratio the ratio of the filled bar between 0.0f and 1.0f
     * @param color the bar color, <b>0xAARRGGBB</b>
     * @param text  the text that will be shown in the middle of the bar
     */
    public BarComponent(float ratio, int color, String text) {
        this(ratio, color, Text.literal(text));
    }

    /**
     * @param ratio the ratio of the filled bar between 0.0f and 1.0f
     * @param color the bar color, <b>0xAARRGGBB</b>
     * @param text  the text that will be shown in the middle of the bar
     */
    public BarComponent(float ratio, int color, Text text) {
        this.ratio = ratio;
        this.color = color;
        this.text = text;
    }

    static final int WIDTH = 100;
    static final int HEIGHT = 11;
    private static final float U0 = 22f;
    static final float V0_BG = 0f;
    private static final float V0_FG = HEIGHT;

    private final float ratio;
    private final int color;
    private final Text text;

    @Override
    public int getWidth() {
        return Math.max(MinecraftClient.getInstance().textRenderer.getWidth(text), WIDTH);
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void render(DrawContext ctx, int x, int y, RenderTickCounter delta) {
        renderBar(ctx, x, y, WIDTH, V0_BG, color);
        renderBar(ctx, x, y, (int) (WIDTH * ratio), V0_FG, color);

        ctx.createNewRootLayer();
        renderText(ctx, text, x, y);
    }

    static void renderBar(
            DrawContext ctx,
            int x, int y, int w,
            float v0, int tint
    ) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, WailaConstants.COMPONENT_TEXTURE, x, y, U0, v0, w, HEIGHT, 256, 256, tint);
    }

    static void renderText(DrawContext ctx, Text text, int x, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        var textWidth = font.getWidth(text);
        var textX = x + (int) Math.max((BarComponent.WIDTH - textWidth) / 2F, 0F);
        var textY = y + 2;

        var formatted = text.asOrderedText();
        for (var i = -1; i <= 1; i++) {
            for (var j = -1; j <= 1; j++) {
                if (i != 0 || j != 0) {
                    ctx.drawText(font, formatted, textX + i, textY + j, 0xFF292929, false);
                }
            }
        }
        ctx.drawText(font, formatted, textX, textY, 0xFFAAAAAA, false);
    }

}
