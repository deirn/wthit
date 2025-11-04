package mcp.mobius.waila.plugin.test;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public enum ConfigTest implements IBlockComponentProvider {

    INSTANCE;

    static final Identifier ENABLED = Identifier.of("test:enabled");

    static final Identifier BOOL = Identifier.of("test:bool");
    static final Identifier INT = Identifier.of("test:int");
    static final Identifier DOUBLE = Identifier.of("test:double");
    static final Identifier STRING = Identifier.of("test:string");
    static final Identifier ENUM = Identifier.of("test:enum");

    static final Identifier SYNC_BOOL = Identifier.of("test:sync_bool");
    static final Identifier SYNC_INT = Identifier.of("test:sync_int");
    static final Identifier SYNC_DOUBLE = Identifier.of("test:sync_double");
    static final Identifier SYNC_STRING = Identifier.of("test:sync_string");
    static final Identifier SYNC_ENUM = Identifier.of("test:sync_enum");

    @Override
    public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (!config.getBoolean(ENABLED)) {
            return;
        }

        tooltip.addLine(Text.literal(BOOL + "=" + config.getBoolean(BOOL)));
        tooltip.addLine(Text.literal(INT + "=" + config.getInt(INT)));
        tooltip.addLine(Text.literal(DOUBLE + "=" + config.getDouble(DOUBLE)));
        tooltip.addLine(Text.literal(STRING + "=" + config.getString(STRING)));
        tooltip.addLine(Text.literal(ENUM + "=" + config.getEnum(ENUM).name()));

        tooltip.addLine(Text.empty());

        tooltip.addLine(Text.literal(SYNC_BOOL + "=" + config.getBoolean(SYNC_BOOL)));
        tooltip.addLine(Text.literal(SYNC_INT + "=" + config.getInt(SYNC_INT)));
        tooltip.addLine(Text.literal(SYNC_DOUBLE + "=" + config.getDouble(SYNC_DOUBLE)));
        tooltip.addLine(Text.literal(SYNC_STRING + "=" + config.getString(SYNC_STRING)));
        tooltip.addLine(Text.literal(SYNC_ENUM + "=" + config.getEnum(SYNC_ENUM).name()));
    }

}
