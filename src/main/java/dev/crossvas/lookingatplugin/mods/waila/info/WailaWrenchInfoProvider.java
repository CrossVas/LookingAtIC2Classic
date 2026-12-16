package dev.crossvas.lookingatplugin.mods.waila.info;

import dev.crossvas.lookingatplugin.utils.TextFormatter;
import dev.crossvas.lookingatplugin.mods.waila.internal.ItemStackComponent;
import ic2.api.items.readers.IWrenchTool;
import ic2.core.block.base.features.IWrenchableTile;
import ic2.core.platform.registries.IC2Items;
import mcp.mobius.waila.api.*;
import mcp.mobius.waila.api.component.GrowingComponent;
import mcp.mobius.waila.api.component.SpacingComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec2;

public enum WailaWrenchInfoProvider implements IBlockComponentProvider {
    THIS;

    // Stores the updateId of the next redirected target processing pass.
    // WTHIT increments the updateId when it processes the redirected master.
    private static int redirectedUpdateId = -1;

    public static void markRedirectedHit(int updateId) {
        redirectedUpdateId = updateId;
    }

    // Checks whether this tooltip originated from a redirected component hit.
    // Consume the marker immediately so it cannot affect subsequent tooltips.
    private static boolean consumeRedirectedHit(int updateId) {
        boolean redirected = redirectedUpdateId == updateId;
        redirectedUpdateId = -1;
        return redirected;
    }

    @Override
    public void appendTail(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        // A redirected component displays the master's tooltip, but must not inherit its wrench information.
        boolean redirectedStructureHit = consumeRedirectedHit(accessor.getUpdateId());
        BlockEntity blockEntity = accessor.getBlockEntity();
        Player player = accessor.getPlayer();
        ItemStack handHeldStack = player.getMainHandItem();
        boolean showInfo;

        ITooltipComponent wrenchIcon = new ItemStackComponent(new ItemStack(IC2Items.WRENCH), 16, 16, new Vec2(0, -2));
        if (blockEntity instanceof IWrenchableTile tile) {
            // drop rate with regular wrench
            double actualRate = ((IWrenchTool) IC2Items.WRENCH.asItem()).getActualLoss(IC2Items.WRENCH.getDefaultInstance(), tile.getDropRate(player));
            showInfo = !redirectedStructureHit && actualRate > 0;
            if (showInfo) {
                spacerY(tooltip, 1);
                if (tile.isHarvestWrenchRequired(player)) {
                    if (handHeldStack.getItem() instanceof IWrenchTool tool) {
                        int dropChance = Math.min(Mth.floor(tool.getActualLoss(handHeldStack, tile.getDropRate(player)) * 100.0), 100);
                        tooltip.addLine().with(wrenchIcon).with(TextFormatter.WHITE.translate("ic2.probe.wrenchable.drop_chance.info", TextFormatter.formatPercentage(dropChance).literal(dropChance + "")));
                    } else {
                        tooltip.addLine().with(wrenchIcon).with(TextFormatter.GOLD.translate("ic2.probe.wrenchable.info"));
                    }
                } else {
                    tooltip.addLine().with(wrenchIcon).with(TextFormatter.WHITE.translate("ic2.probe.wrenchable.drop_chance.info", TextFormatter.formatPercentage(100).literal(100 + "")));
                    tooltip.addLine().with(GrowingComponent.INSTANCE).with(TextFormatter.GOLD.translate("ic2.probe.wrenchable.optional.info")).with(GrowingComponent.INSTANCE);
                }
            }
        }
    }

    public static void spacerY(ITooltip tooltip, int y) {
        tooltip.addLine(new SpacingComponent(0, y));
    }
}
