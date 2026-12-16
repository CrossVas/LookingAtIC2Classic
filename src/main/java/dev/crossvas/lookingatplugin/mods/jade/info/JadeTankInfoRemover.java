package dev.crossvas.lookingatplugin.mods.jade.info;

import dev.crossvas.lookingatplugin.TagRefs;
import dev.crossvas.lookingatplugin.mods.jade.LookingAtJadePlugin;
import ic2.core.inventory.filter.SpecialFilters;
import ic2.core.utils.helpers.StackUtil;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

public enum JadeTankInfoRemover implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        if (StackUtil.hasHotbarItems(blockAccessor.getPlayer(), SpecialFilters.EU_READER) || blockAccessor.getPlayer().isCreative()) {
            if (blockAccessor.getServerData().contains(TagRefs.TAG_TANKS)) {
                iTooltip.remove(Identifiers.UNIVERSAL_FLUID_STORAGE);
                iTooltip.remove(Identifiers.UNIVERSAL_FLUID_STORAGE_DETAILED);
            }
        }
    }

    @Override
    public int getDefaultPriority() {
        return TooltipPosition.TAIL;
    }

    @Override
    public ResourceLocation getUid() {
        return LookingAtJadePlugin.TANK_RENDER;
    }
}
