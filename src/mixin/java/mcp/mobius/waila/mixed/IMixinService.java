package mcp.mobius.waila.mixed;

import mcp.mobius.waila.api.__internal__.Internals;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.item.ToolMaterial;

public interface IMixinService {

    IMixinService INSTANCE = Internals.loadService(IMixinService.class);

    void attachRegistryFilter(DynamicRegistryManager registryAccess);

    void onServerLogin();

    void addToolMaterialInstance(ToolMaterial material);

    void onLanguageReloaded();

}
