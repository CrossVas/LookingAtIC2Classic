package dev.crossvas.lookingatplugin.mods.waila.info;

import dev.crossvas.lookingatplugin.TagRefs;
import ic2.core.inventory.filter.SpecialFilters;
import ic2.core.utils.helpers.StackUtil;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IDataWriter;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.IServerAccessor;
import mcp.mobius.waila.api.data.FluidData;
import net.minecraft.world.level.block.entity.BlockEntity;

public class WailaTankInfoRemover implements IDataProvider<BlockEntity> {

    @Override
    public void appendData(IDataWriter iDataWriter, IServerAccessor<BlockEntity> iServerAccessor, IPluginConfig iPluginConfig) {
        if (StackUtil.hasHotbarItems(iServerAccessor.getPlayer(), SpecialFilters.EU_READER) || iServerAccessor.getPlayer().isCreative()) {
            if (iServerAccessor.getContext().raw().contains(TagRefs.TAG_TANKS) && iServerAccessor.getContext().get(FluidData.class) != null) {
                iDataWriter.blockAll(FluidData.class);
            }
        }
    }
}
