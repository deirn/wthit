package mcp.mobius.waila.api.util;

import net.minecraft.util.math.ColorHelper;

public final class WColors {

    public static double luminance(int rgb) {
        return (0.299 * ColorHelper.getRed(rgb) + 0.587 * ColorHelper.getGreen(rgb) + 0.114 * ColorHelper.getBlue(rgb)) / 255.0;
    }

    private WColors() {
    }

}
