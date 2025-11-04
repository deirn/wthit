package mcp.mobius.waila.api.component;

import mcp.mobius.waila.api.ITooltipComponent;
import mcp.mobius.waila.api.__internal__.ApiSide;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Component that renders an armor bar.
 */
@ApiSide.ClientOnly
public class ArmorComponent implements ITooltipComponent {

    private static final Identifier SPRITE_FULL = Identifier.ofVanilla("hud/armor_full");
    private static final Identifier SPRITE_HALF = Identifier.ofVanilla("hud/armor_half");

    /**
     * @param armor      the armor points, 1 full icon represent 2 points
     * @param maxPerLine the max icon per line until it get wrapped into multiple
     */
    public ArmorComponent(int armor, int maxPerLine) {
        this.armor = armor;
        this.iconCount = MathHelper.ceilDiv(armor, 2);
        this.lineWidth = Math.min(iconCount, maxPerLine);
    }

    private final int armor;
    private final int iconCount;
    private final int lineWidth;

    @Override
    public int getWidth() {
        return (lineWidth * 8) + 1;
    }

    @Override
    public int getHeight() {
        return (MathHelper.ceilDiv(iconCount, lineWidth) * 3) + 6;
    }

    @Override
    public void render(DrawContext ctx, int x, int y, RenderTickCounter delta) {
        var filled = armor / 2 - 1;
        var half = filled + armor % 2;

        for (var i = iconCount - 1; i >= 0; i--) {
            var ix = x + ((i % lineWidth) * 8);
            var iy = y + ((i / lineWidth) * 3);

            if (i <= filled) {
                ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, SPRITE_FULL, ix, iy, 9, 9);
            } else if (i == half) {
                ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, SPRITE_HALF, ix, iy, 9, 9);
            }
        }
    }

}
