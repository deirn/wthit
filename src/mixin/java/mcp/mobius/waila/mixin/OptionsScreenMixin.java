package mcp.mobius.waila.mixin;

import mcp.mobius.waila.mixed.IClientMixinService;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin {

    @Unique
    private GridWidget.Adder wthit_rowHelper;

    @ModifyVariable(method = "init", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/client/gui/widget/GridWidget;createAdder(I)Lnet/minecraft/client/gui/widget/GridWidget$Adder;"))
    private GridWidget.Adder wthit_saveRowHelper(GridWidget.Adder helper) {
        this.wthit_rowHelper = helper;
        return helper;
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/ThreePartsLayoutWidget;addBody(Lnet/minecraft/client/gui/widget/Widget;)Lnet/minecraft/client/gui/widget/Widget;"))
    private void wthit_onInit(CallbackInfo ci) {
        IClientMixinService.INSTANCE.optionsScreenRow(this.wthit_rowHelper);
        wthit_rowHelper = null;
    }

}
