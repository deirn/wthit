package mcp.mobius.waila.service;

import java.util.List;

import mcp.mobius.waila.WailaClient;
import mcp.mobius.waila.api.WailaConstants;
import mcp.mobius.waila.buildconst.Tl;
import mcp.mobius.waila.config.WailaConfig;
import mcp.mobius.waila.config.input.WrappedKeyBind;
import mcp.mobius.waila.gui.screen.WailaConfigScreen;
import mcp.mobius.waila.mixed.IClientMixinService;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.text.Text;

public class ClientMixinService implements IClientMixinService {

    @Override
    public void optionsScreenRow(GridWidget.Adder rowHelper) {
        if (!WailaClient.CONFIG.get().getGeneral().vanillaOptions()) return;

        var client = MinecraftClient.getInstance();
        var parent = client.currentScreen;
        rowHelper.add(ButtonWidget.builder(Text.literal(WailaConstants.MOD_NAME), (b) -> client.setScreen(new WailaConfigScreen(parent))).build());
    }

    WailaConfig.KeyBinds binds() {
        return WailaClient.CONFIG.get().getKeyBinds();
    }

    @Override
    public List<KeyBinding> getWrappedBinds() {
        var def = new WailaConfig().getKeyBinds();
        return List.of(
            new WrappedKeyBind(Tl.Key.CONFIG, def.getOpenConfig(), val -> binds().setOpenConfig(val), () -> binds().getOpenConfig()),
            new WrappedKeyBind(Tl.Key.SHOW_OVERLAY, def.getShowOverlay(), val -> binds().setShowOverlay(val), () -> binds().getShowOverlay()),
            new WrappedKeyBind(Tl.Key.TOGGLE_LIQUID, def.getToggleLiquid(), val -> binds().setToggleLiquid(val), () -> binds().getToggleLiquid()),
            new WrappedKeyBind(Tl.Key.SHOW_RECIPE_INPUT, def.getShowRecipeInput(), val -> binds().setShowRecipeInput(val), () -> binds().getShowRecipeInput()),
            new WrappedKeyBind(Tl.Key.SHOW_RECIPE_OUTPUT, def.getShowRecipeOutput(), val -> binds().setShowRecipeOutput(val), () -> binds().getShowRecipeOutput())
        );
    }

    @Override
    public void saveConfig() {
        WailaClient.CONFIG.save();
    }

}
