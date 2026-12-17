package dev.crossvas.lookingatplugin.mods.waila.info;

import mcp.mobius.waila.api.*;

public enum WailaNameNormalizer implements IBlockComponentProvider {
    THIS;

    @Override
    public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        var data = accessor.getData().raw();
        if (!data.contains("customName")) return;

        var blockName = accessor.getBlock().getName();
        var formatter = IWailaConfig.get().getFormatter();

        tooltip.setLine(WailaConstants.OBJECT_NAME_TAG, formatter.blockName(blockName));
    }
}
