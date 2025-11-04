package mcp.mobius.waila.mixin;

import java.util.List;

import mcp.mobius.waila.mixed.IClientMixinService;
import mcp.mobius.waila.mixed.MWrappedKeyBind;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.screen.option.ControlsListWidget;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ControlsListWidget.class)
public class KeyBindsListMixin extends ElementListWidget<ControlsListWidget.Entry> {

    @SuppressWarnings("DataFlowIssue")
    KeyBindsListMixin() {
        super(null, 0, 0, 0, 0);
    }

    private @Unique List<KeyBinding> wthit_wrappedKeyBinds;

    @ModifyVariable(method = "<init>", at = @At("STORE"))
    private KeyBinding[] wthit_addKeyMappings(KeyBinding[] keyMappings) {
        wthit_wrappedKeyBinds = IClientMixinService.INSTANCE.getWrappedBinds();
        return ArrayUtils.addAll(keyMappings, wthit_wrappedKeyBinds.toArray(new KeyBinding[0]));
    }

    @Inject(method = "update", at = @At("HEAD"))
    private void wthit_onResetMappingAndUpdateButtons(CallbackInfo ci) {
        for (var bind : wthit_wrappedKeyBinds) {
            ((MWrappedKeyBind) bind).update();
        }
        IClientMixinService.INSTANCE.saveConfig();
    }

}
