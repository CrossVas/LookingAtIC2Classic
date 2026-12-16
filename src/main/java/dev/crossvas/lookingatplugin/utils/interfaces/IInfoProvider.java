package dev.crossvas.lookingatplugin.utils.interfaces;

import dev.crossvas.lookingatplugin.utils.TextFormatter;
import dev.crossvas.lookingatplugin.utils.CommonHelper;
import ic2.core.inventory.filter.IFilter;
import ic2.core.inventory.filter.SpecialFilters;
import ic2.core.utils.helpers.StackUtil;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IInfoProvider {

    IFilter READER = SpecialFilters.EU_READER;
    IFilter THERMOMETER = SpecialFilters.THERMOMETER;
    IFilter CROP_ANALYZER = SpecialFilters.CROP_SCANNER;
    IFilter ALWAYS = SpecialFilters.ALWAYS_TRUE;

    void addInfo(CommonHelper helper, BlockEntity blockEntity, Player player);

    default IFilter getFilter() {
        return READER;
    }

    default boolean canHandle(Player player) {
        return StackUtil.hasHotbarItems(player, getFilter()) || player.isCreative();
    }

    default MutableComponent status(boolean status) {
        return status ? TextFormatter.GREEN.literal(true + "") : TextFormatter.RED.literal(false + "");
    }

    default boolean has(Player player, IFilter filter) {
        return StackUtil.hasHotbarItems(player, filter) || player.isCreative();
    }
}
