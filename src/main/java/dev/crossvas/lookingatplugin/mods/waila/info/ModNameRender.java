package dev.crossvas.lookingatplugin.mods.waila.info;

import dev.crossvas.lookingatplugin.LookingAt;
import ic2.core.IC2;
import ic2.core.utils.plugins.IRegistryProvider;
import mcp.mobius.waila.api.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class ModNameRender {

    public static final ResourceLocation REMOVER = LookingAt.rl("remove_modid");
    public static final ResourceLocation RELOCATE = LookingAt.rl("relocate_modid");

    public static final ModNameRelocator MOD_NAME_REMOVER = new ModNameRelocator(REMOVER);
    public static final ModNameRelocator MOD_NAME_RELOCATOR = new ModNameRelocator(RELOCATE);

    public static class ModNameRelocator implements IBlockComponentProvider {

        private final ResourceLocation id;

        public ModNameRelocator(ResourceLocation id) {
            this.id = id;
        }

        @Override
        public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            if (!config.getBoolean(this.id)) return;
            if (!(accessor.getBlock() instanceof IRegistryProvider provider)) return;
            if (!IC2.MOD_ID.equals(provider.getRegistryName().getNamespace())) return;

            String modName = IModInfo.get(accessor.getBlock()).getName();
            tooltip.addLine(IWailaConfig.get().getFormatter().modName(modName));
        }

        @Override
        public void appendTail(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            if (!config.getBoolean(this.id)) return;
            if (!(accessor.getBlock() instanceof IRegistryProvider provider)) return;
            if (!IC2.MOD_ID.equals(provider.getRegistryName().getNamespace())) return;

            tooltip.setLine(WailaConstants.MOD_NAME_TAG, Component.empty());
        }
    }
}
