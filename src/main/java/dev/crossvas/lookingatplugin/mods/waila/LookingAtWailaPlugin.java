package dev.crossvas.lookingatplugin.mods.waila;

import dev.crossvas.lookingatplugin.TagRefs;
import dev.crossvas.lookingatplugin.mods.waila.info.*;
import ic2.core.block.base.features.multiblock.IStructureListener;
import ic2.core.block.crops.CropBlock;
import ic2.core.block.crops.CropTileEntity;
import ic2.core.block.storage.tiles.tank.BaseValveTileEntity;
import ic2.core.platform.events.StructureManager;
import mcp.mobius.waila.api.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("all")
public class LookingAtWailaPlugin implements IWailaPlugin {

    @Override
    public void register(IRegistrar registry) {
        registry.addConfig(TagRefs.WHITE_TEXT, true);
        registry.addConfig(ModNameRender.RELOCATE, true);
        registry.addConfig(ModNameRender.REMOVER, true);
        registry.head(WailaNameNormalizer.THIS, Block.class, 901);
        registry.addBlockData(new CropIconProvider(), CropTileEntity.class);
        registry.addComponent(new CropIconProvider(), TooltipPosition.BODY, CropBlock.class);
        registry.addIcon(new CropIconProvider(), CropBlock.class);
        registry.addBlockData(new WailaTankInfoRemover(), BlockEntity.class, 500);
        registry.addBlockData(new WailaTooltipRenderer(), BlockEntity.class);
        registry.addComponent(new WailaTooltipRenderer(), TooltipPosition.BODY, Block.class);
        registry.addComponent(WailaWrenchInfoProvider.THIS, TooltipPosition.TAIL, Block.class);
        registry.addRedirect(new IBlockComponentProvider() {
            @Nullable
            @Override
            public ITargetRedirector.Result redirect(ITargetRedirector redirect, IBlockAccessor accessor, IPluginConfig config) {
                Level level = accessor.getWorld();
                BlockPos pos = accessor.getPosition();

                IStructureListener listener = StructureManager.INSTANCE.getListener(level, pos);

                if (listener instanceof BlockEntity master && !(accessor.getBlockEntity() instanceof BaseValveTileEntity) && !pos.equals(master.getBlockPos())) {
                    // WTHIT processes a redirected target recursively, resetting its accessor to the master block.
                    // Mark the next updateId so the wrench provider can recognize that this was originally a component hit.
                    WailaWrenchInfoProvider.markRedirectedHit(accessor.getUpdateId() + 1);
                    return redirect.to(accessor.getBlockHitResult().withPosition(master.getBlockPos()));
                }

                return null;
            }
        }, Block.class);

        registry.addComponent(ModNameRender.MOD_NAME_RELOCATOR, TooltipPosition.HEAD, Block.class);
        registry.addComponent(ModNameRender.MOD_NAME_REMOVER, TooltipPosition.TAIL, Block.class);
    }
}
