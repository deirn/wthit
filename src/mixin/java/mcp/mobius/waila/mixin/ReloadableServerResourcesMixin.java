package mcp.mobius.waila.mixin;

import java.util.List;

import mcp.mobius.waila.mixed.IMixinService;
import net.minecraft.server.command.CommandManager;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.CombinedDynamicRegistries;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.ServerDynamicRegistryType;
import net.minecraft.server.DataPackContents;
import net.minecraft.resource.featuretoggle.FeatureSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DataPackContents.class)
public class ReloadableServerResourcesMixin {

    @Unique
    private DynamicRegistryManager wthit_registryAccess;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void wthit_init(CombinedDynamicRegistries<ServerDynamicRegistryType> layeredRegistryAccess, RegistryWrapper.WrapperLookup provider, FeatureSet featureFlagSet, CommandManager.RegistrationEnvironment commandSelection, List<?> list, int i, CallbackInfo ci) {
        wthit_registryAccess = layeredRegistryAccess.getCombinedRegistryManager();
    }

    @Inject(method = "applyPendingTagLoads()V", at = @At("TAIL"))
    private void wthit_onUpdateRegistryTags(CallbackInfo ci) {
        IMixinService.INSTANCE.attachRegistryFilter(wthit_registryAccess);
    }

}
