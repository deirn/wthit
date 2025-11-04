package mcp.mobius.waila.mixin;

import mcp.mobius.waila.mixed.IMixinService;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.network.packet.s2c.common.SynchronizeTagsS2CPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPacketListenerMixin {

    @Shadow
    @Final
    private DynamicRegistryManager.Immutable combinedDynamicRegistries;

    @Inject(method = "onSynchronizeTags", at = @At("TAIL"))
    private void wthit_onHandleUpdateTags(SynchronizeTagsS2CPacket $$0, CallbackInfo ci) {
        IMixinService.INSTANCE.attachRegistryFilter(combinedDynamicRegistries);
    }

}
