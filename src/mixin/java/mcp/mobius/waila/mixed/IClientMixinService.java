package mcp.mobius.waila.mixed;

import java.util.List;

import mcp.mobius.waila.api.__internal__.Internals;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.widget.GridWidget;

public interface IClientMixinService {

    IClientMixinService INSTANCE = Internals.loadService(IClientMixinService.class);

    void optionsScreenRow(GridWidget.Adder rowHelper);

    List<KeyBinding> getWrappedBinds();

    void saveConfig();

}
