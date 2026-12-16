package dev.crossvas.lookingatplugin.mods.jade;

import dev.crossvas.lookingatplugin.LookingAt;
import dev.crossvas.lookingatplugin.TagRefs;
import dev.crossvas.lookingatplugin.mods.jade.info.CropIconProvider;
import dev.crossvas.lookingatplugin.mods.jade.info.JadeTankInfoRemover;
import dev.crossvas.lookingatplugin.mods.jade.info.ModNameRender;
import dev.crossvas.lookingatplugin.mods.jade.info.JadeWrenchInfoProvider;
import ic2.core.block.base.features.multiblock.IStructureListener;
import ic2.core.block.crops.CropBlock;
import ic2.core.block.crops.CropTileEntity;
import ic2.core.block.storage.tiles.tank.BaseValveTileEntity;
import ic2.core.platform.events.StructureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import snownee.jade.api.*;

@WailaPlugin
public class LookingAtJadePlugin implements IWailaPlugin {

    public static final ResourceLocation TANK_RENDER = LookingAt.rl("remove_renders_fluid");
    public static final ResourceLocation TOP_STYLE = LookingAt.rl("force_top_style");

    public static final ResourceLocation INFO_RENDERER = LookingAt.rl("renderer");
    public static final ResourceLocation WRENCHABLE = LookingAt.rl("wrenchable_info");

    @Override
    public void registerClient(IWailaClientRegistration r) {
        r.addConfig(TOP_STYLE, true);
        r.addConfig(TANK_RENDER, true);
        r.registerBlockComponent(new CropIconProvider(), CropBlock.class);
        r.registerBlockIcon(new CropIconProvider(), CropBlock.class);
        r.registerBlockComponent(JadeTooltipRenderer.INSTANCE, Block.class);
        r.registerBlockComponent(JadeTankInfoRemover.INSTANCE, Block.class);
        r.registerBlockComponent(ModNameRender.MOD_NAME_REMOVER, Block.class);
        r.registerBlockComponent(ModNameRender.MOD_NAME_RELOCATOR, Block.class);

        r.addRayTraceCallback((hitResult, accessor, originalAccessor) -> {
            if (accessor instanceof BlockAccessor blockAccessor) {
                Level level = blockAccessor.getLevel();
                BlockPos pos = blockAccessor.getPosition();
                BlockHitResult blockHitResult = blockAccessor.getHitResult();
                IStructureListener listener = StructureManager.INSTANCE.getListener(level, pos);
                if (listener instanceof BlockEntity master) {
                    if (!(blockAccessor.getBlockEntity() instanceof BaseValveTileEntity)) { // we handle each valve individually for each multiblock
                        CompoundTag structureTag = new CompoundTag();
                        blockAccessor.getServerData().put(TagRefs.TAG_STRUCTURE, structureTag);
                        return r.blockAccessor()
                                .from(blockAccessor)
                                .hit(blockHitResult.withPosition(master.getBlockPos()))
                                .blockState(level.getBlockState(master.getBlockPos()))
                                .blockEntity(master)
                                .build();
                    }
                }
            }
            return accessor;
        });

        r.registerBlockComponent(JadeWrenchInfoProvider.THIS, Block.class);
    }

    @Override
    public void register(IWailaCommonRegistration r) {
        r.registerBlockDataProvider(JadeTooltipRenderer.INSTANCE, BlockEntity.class);
        r.registerBlockDataProvider(new CropIconProvider(), CropTileEntity.class);
    }
}
