package dev.crossvas.lookingatplugin.providers;

import dev.crossvas.lookingatplugin.utils.CommonHelper;
import dev.crossvas.lookingatplugin.utils.EnergyContainer;
import dev.crossvas.lookingatplugin.utils.TextFormatter;
import dev.crossvas.lookingatplugin.utils.interfaces.IInfoProvider;
import ic2.core.block.storage.tiles.transformer.AdjustableTransformerTileEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public enum AdjustableTransformerInfo implements IInfoProvider {
    THIS;

    @Override
    public void addInfo(CommonHelper helper, BlockEntity blockEntity, Player player) {
        if (blockEntity instanceof AdjustableTransformerTileEntity transformer) {
            int energyPacket = transformer.energyPacket;
            int packetCount = transformer.getPacketCount();
            helper.maxInFromTier(transformer.getSinkTier());
            helper.maxOut(energyPacket);
            helper.defaultText("ic2.probe.transformer.packets.name", TextFormatter.AQUA.literal(packetCount + ""));

            EnergyContainer container = EnergyContainer.getContainer(transformer);
            helper.addCableAverages(container.getAverageOut(), container.getPacketsOut());
        }
    }
}
