package mcp.mobius.waila.mixin;

import mcp.mobius.waila.mixed.IMixinService;
import net.minecraft.client.network.ClientConfigurationNetworkHandler;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.network.packet.s2c.common.SynchronizeTagsS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConfigurationNetworkHandler.class)
public class ClientConfigurationPacketListenerImplMixin {

    @Shadow
    private DynamicRegistryManager.Immutable registryManager;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void wthit_onServerLogin(CallbackInfo ci) {
        IMixinService.INSTANCE.onServerLogin();
    }

    @Inject(method = "onSynchronizeTags", at = @At("TAIL"))
    private void wthit_onHandleUpdateTags(SynchronizeTagsS2CPacket $$0, CallbackInfo ci) {
        IMixinService.INSTANCE.attachRegistryFilter(registryManager);
    }

}
