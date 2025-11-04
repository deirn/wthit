package mcp.mobius.waila.plugin.vanilla.provider;

import java.text.DecimalFormat;

import mcp.mobius.waila.api.IEntityAccessor;
import mcp.mobius.waila.api.IEntityComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.component.PairComponent;
import mcp.mobius.waila.buildconst.Tl;
import mcp.mobius.waila.plugin.vanilla.config.Options;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.AbstractHorseEntity;

public enum HorseProvider implements IEntityComponentProvider {

    INSTANCE;

    private static final DecimalFormat FORMAT = new DecimalFormat("#.##");
    private static final Text JUMP_KEY = Text.translatable(Tl.Tooltip.Horse.Jump.KEY);
    private static final Text SPEED_KEY = Text.translatable(Tl.Tooltip.Horse.Speed.KEY);

    @Override
    public void appendBody(ITooltip tooltip, IEntityAccessor accessor, IPluginConfig config) {
        if (config.getBoolean(Options.HORSE_JUMP_HEIGHT)) {
            AbstractHorseEntity horse = accessor.getEntity();

            var jumpStrength = horse.getAttributeBaseValue(EntityAttributes.JUMP_STRENGTH);
            var jumpHeight = -0.1817584952f * Math.pow(jumpStrength, 3) + 3.689713992f * Math.pow(jumpStrength, 2) + 2.128599134f * jumpStrength - 0.343930367f;

            Formatting format;
            if (jumpHeight < 2.0f)
                format = Formatting.DARK_GRAY;
            else if (jumpHeight > 4.0f)
                format = Formatting.GOLD;
            else
                format = Formatting.RESET;

            tooltip.setLine(Options.HORSE_JUMP_HEIGHT, new PairComponent(JUMP_KEY,
                Text.translatable(Tl.Tooltip.Horse.Jump.VALUE, FORMAT.format(jumpHeight)).formatted(format)));
        }

        if (config.getBoolean(Options.HORSE_SPEED)) {
            AbstractHorseEntity horse = accessor.getEntity();
            var speed = horse.getAttributeBaseValue(EntityAttributes.MOVEMENT_SPEED) * 42.157787584f;

            Formatting format;
            if (speed < 7.0f)
                format = Formatting.DARK_GRAY;
            else if (speed > 11.0f)
                format = Formatting.GOLD;
            else
                format = Formatting.RESET;

            tooltip.setLine(Options.HORSE_SPEED, new PairComponent(SPEED_KEY,
                Text.translatable(Tl.Tooltip.Horse.Speed.VALUE, FORMAT.format(speed)).formatted(format)));
        }
    }

}
