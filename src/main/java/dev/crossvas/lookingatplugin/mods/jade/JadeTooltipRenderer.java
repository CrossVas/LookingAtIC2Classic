package dev.crossvas.lookingatplugin.mods.jade;

import com.google.gson.JsonObject;
import dev.crossvas.lookingatplugin.LookingAtCommon;
import dev.crossvas.lookingatplugin.TagRefs;
import dev.crossvas.lookingatplugin.elements.*;
import dev.crossvas.lookingatplugin.mods.jade.internal.CustomBoxElement;
import dev.crossvas.lookingatplugin.mods.jade.internal.CustomBoxStyle;
import dev.crossvas.lookingatplugin.mods.jade.internal.CustomProgressStyle;
import dev.crossvas.lookingatplugin.utils.*;
import dev.crossvas.lookingatplugin.mods.jade.internal.SpecialTextElement;
import ic2.core.utils.math.ColorUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.fluids.FluidStack;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.*;
import snownee.jade.impl.ui.ProgressStyle;

import java.util.List;
import java.util.Locale;

import static dev.crossvas.lookingatplugin.TagRefs.*;

public class JadeTooltipRenderer implements IBlockComponentProvider, IServerDataProvider<BlockEntity> {

    public static final JadeTooltipRenderer INSTANCE = new JadeTooltipRenderer();

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        append(iTooltip, blockAccessor, iPluginConfig);
    }
    private void append(ITooltip tooltip, Accessor<?> accessor, IPluginConfig config) {
        boolean whiteText = config.get(TagRefs.WHITE_TEXT);
        boolean showIC2Tanks = config.get(LookingAtJadePlugin.TANK_RENDER);
        TextFormatter defaultFormat = whiteText ? TextFormatter.WHITE : TextFormatter.GRAY;
        CompoundTag serverData = accessor.getServerData();
        IElementHelper helper = tooltip.getElementHelper();
        if (serverData.contains(TagRefs.TAG_DATA, Tag.TAG_LIST)) {
            ListTag list = serverData.getList(TagRefs.TAG_DATA, Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag serverTag = list.getCompound(i);
                // padding
                if (serverTag.contains(TAG_PADDING)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_PADDING);
                    CommonPaddingElement paddingElement = CommonPaddingElement.load(elementTag);
                    int x = paddingElement.getX();
                    int y = paddingElement.getY();
                    IElement jadeElement = tooltip.getElementHelper().spacer(x, y);
                    addElement(tooltip, jadeElement, elementTag);
                }
                // text
                if (serverTag.contains(TAG_TEXT)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_TEXT);
                    CommonTextElement textElement = CommonTextElement.load(elementTag);
                    boolean centered = textElement.isCentered();
                    IElement jadeElement = new SpecialTextElement(format(textElement.getText(), defaultFormat)).centered(centered);
                    addElement(tooltip, jadeElement, elementTag);
                }
                //bar
                if (serverTag.contains(TAG_BAR)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_BAR);
                    CommonBarElement barElement = CommonBarElement.load(elementTag);
                    int color = barElement.getColor();
                    int current = barElement.getCurrent();
                    int max = barElement.getMax();
                    BoxStyle boxStyle = whiteText ? new CustomBoxStyle(ColorUtils.doubleDarker(color)) : BoxStyle.DEFAULT;
                    IProgressStyle progressStyle = whiteText ? new CustomProgressStyle().color(color, ColorUtils.darker(color)) : new ProgressStyle().color(color, ColorUtils.darker(color));
                    Component label = barElement.getText();
                    IElement jadeElement = helper.progress(progressRatio(current, max), label, progressStyle, boxStyle, true);
                    addElement(tooltip, jadeElement, elementTag);
                }
                // item
                if (serverTag.contains(TagRefs.TAG_ITEM)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_ITEM);
                    CommonItemStackElement stackElement = CommonItemStackElement.load(elementTag);
                    ItemStack stack = stackElement.getStack();
                    IElement jadeElement = tooltip.getElementHelper().item(stack).size(new Vec2(16, 16)).translate(new Vec2(0, -5));
                    addElement(tooltip, jadeElement, elementTag);
                }
                // fluid
                if (serverTag.contains(TAG_FLUID) && showIC2Tanks) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_FLUID);
                    CommonFluidBarElement fluidElement = CommonFluidBarElement.load(elementTag);
                    FluidStack fluid = fluidElement.getFluid();
                    int fluidAmount = fluid.getAmount();
                    int max = fluidElement.getMax();
                    boolean ignoreCapacity = fluidElement.ignoreCapacity();
                    if (fluidAmount > 0) {
                        if (whiteText) {
                            Component fluidComp = ignoreCapacity ? defaultFormat.component(fluid.getDisplayName()) :
                                    defaultFormat.translate("ic2.barrel.info.fluid", fluid.getDisplayName(), Formatter.formatNumber(fluidAmount, String.valueOf(fluidAmount).length() - 1), Formatter.formatNumber(max, String.valueOf(max).length() - 1));
                            IProgressStyle progressStyle = helper.progressStyle().overlay(helper.fluid(fluid));
                            tooltip.add(helper.progress(progressRatio(fluidAmount, max), fluidComp, progressStyle,
                                    new CustomBoxStyle(ColorUtils.doubleDarker(CommonHelper.getColorForFluid(fluid))), true));
                        } else {
                            String current = IDisplayHelper.get().humanReadableNumber(fluid.getAmount(), "B", true);
                            String maxS = IDisplayHelper.get().humanReadableNumber(max, "B", true);
                            Component text;
                            if (ignoreCapacity) {
                                text = fluid.getDisplayName();
                            } else {
                                if (accessor.showDetails()) {
                                    text = Component.translatable("jade.fluid2", IDisplayHelper.get().stripColor(fluid.getDisplayName()).withStyle(ChatFormatting.WHITE), Component.literal(current).withStyle(ChatFormatting.WHITE), maxS).withStyle(ChatFormatting.GRAY);
                                } else {
                                    text = Component.translatable("jade.fluid", IDisplayHelper.get().stripColor(fluid.getDisplayName()), current);
                                }
                            }
                            IProgressStyle progressStyle = helper.progressStyle().overlay(helper.fluid(fluid));
                            tooltip.add(helper.progress(progressRatio(fluidAmount, max), text, progressStyle, BoxStyle.DEFAULT, true));
                        }
                    }
                }
                // box
                if (serverTag.contains(TAG_BOX)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_BOX);
                    CommonBoxElement boxElement = CommonBoxElement.load(elementTag);
                    List<ItemStack> gridStacks = boxElement.getGridStacks();
                    int size = boxElement.getSize();
                    CustomBoxElement box = new CustomBoxElement(whiteText ? new CustomBoxStyle() : BoxStyle.DEFAULT, gridStacks, size);
                    tooltip.add(box);
                }
            }
        }
    }

    private static float progressRatio(int value, int max) {
        if (max <= 0) {
            return 0.0F;
        }
        return (float) value / max;
    }

    public void addElement(ITooltip iTooltip, IElement jadeElement, CompoundTag elementTag) {
        boolean add = elementTag.getBoolean(CommonHelper.ADD_TAG);
        boolean append = elementTag.getBoolean(CommonHelper.APPEND_TAG);
        if (add) {
            iTooltip.add(jadeElement);
        }
        if (append) {
            iTooltip.append(jadeElement);
        }
    }

    public Component format(Component component, TextFormatter defaultFormatting) {
        TextFormatter formatting = defaultFormatting;
        JsonObject json = Component.Serializer.toJsonTree(component).getAsJsonObject();
        if (json.has("color")) {
            String color = json.get("color").getAsString();
            if (!color.isEmpty()) {
                TextFormatter existing = TextFormatter.valueOf(color.toUpperCase(Locale.ROOT));
                if (existing != TextFormatter.WHITE) { // every other formatting color
                    formatting = existing;
                }
            }
        }
        return formatting.component(component);
    }

    @Override
    public ResourceLocation getUid() {
        return LookingAtJadePlugin.INFO_RENDERER;
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, ServerPlayer serverPlayer, Level level, BlockEntity blockEntity, boolean b) {
        CommonHelper helper = new CommonHelper();
        LookingAtCommon.THIS.addInfo(helper, blockEntity, serverPlayer);
        helper.transferData(compoundTag);
    }
}
