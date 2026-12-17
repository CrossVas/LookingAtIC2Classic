package dev.crossvas.lookingatplugin;

import dev.crossvas.lookingatplugin.providers.AdjustableTransformerInfo;
import dev.crossvas.lookingatplugin.utils.CommonHelper;
import dev.crossvas.lookingatplugin.utils.interfaces.IInfoProvider;
import ic2.core.IC2;
import ic2.core.utils.plugins.IRegistryProvider;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

public final class LookingAtCommon {

    public static final LookingAtCommon THIS = new LookingAtCommon();

    public static List<IInfoProvider> INFO_PROVIDERS = new ObjectArrayList<>();
    private boolean initialized;

    private LookingAtCommon() {}

    public void init() {
        if (initialized) {
            return;
        }

        registerProviders(
                AdjustableTransformerInfo.THIS
        );
        initialized = true;
    }

    public void registerProviders(IInfoProvider... providers) {
        INFO_PROVIDERS.addAll(List.of(providers));
    }

    public void addInfo(CommonHelper helper, BlockEntity blockEntity, Player player) {
        if (blockEntity == null || !(blockEntity.getBlockState().getBlock() instanceof IRegistryProvider provider) || !provider.getRegistryName().getNamespace().equals(IC2.MOD_ID)) {
            return; // early exit
        }

        for (IInfoProvider infoProvider : INFO_PROVIDERS) {
            if (infoProvider.canHandle(player)) {
                infoProvider.addInfo(helper, blockEntity, player);
            }
        }
    }
}
