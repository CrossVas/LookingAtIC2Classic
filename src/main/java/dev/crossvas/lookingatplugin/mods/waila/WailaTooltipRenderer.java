package dev.crossvas.lookingatplugin.mods.waila;

import com.google.gson.JsonObject;
import dev.crossvas.lookingatplugin.LookingAtCommon;
import dev.crossvas.lookingatplugin.TagRefs;
import dev.crossvas.lookingatplugin.elements.*;
import dev.crossvas.lookingatplugin.mods.jade.LookingAtJadePlugin;
import dev.crossvas.lookingatplugin.mods.waila.internal.CustomBoxComponent;
import dev.crossvas.lookingatplugin.mods.waila.internal.ItemStackComponent;
import dev.crossvas.lookingatplugin.utils.Formatter;
import dev.crossvas.lookingatplugin.mods.waila.internal.CustomBarComponent;
import dev.crossvas.lookingatplugin.utils.CommonHelper;
import dev.crossvas.lookingatplugin.utils.TextFormatter;
import mcp.mobius.waila.api.*;
import mcp.mobius.waila.api.component.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

import static dev.crossvas.lookingatplugin.TagRefs.*;

public class WailaTooltipRenderer implements IBlockComponentProvider, IDataProvider<BlockEntity> {

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        append(tooltip, accessor, config);
    }

    private void append(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        boolean whiteText = config.getBoolean(TagRefs.WHITE_TEXT);
        TextFormatter defaultFormat = whiteText ? TextFormatter.WHITE : TextFormatter.GRAY;
        CompoundTag serverData = accessor.getData().raw();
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
                    ITooltipComponent spacer = new SpacingComponent(x, y);
                    addElement(tooltip, spacer, elementTag);
                }
                // text
                if (serverTag.contains(TAG_TEXT)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_TEXT);
                    CommonTextElement textElement = CommonTextElement.load(elementTag);
                    boolean centered = textElement.isCentered();
                    ITooltipComponent text = new WrappedComponent(format(textElement.getText(), defaultFormat));
                    if (centered) {
                        tooltip.addLine().with(GrowingComponent.INSTANCE).with(text).with(GrowingComponent.INSTANCE);
                    } else {
                        addElement(tooltip, text, elementTag);
                    }
                }
                //bar
                if (serverTag.contains(TAG_BAR)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_BAR);
                    CommonBarElement barElement = CommonBarElement.load(elementTag);
                    int color = barElement.getColor();
                    int current = barElement.getCurrent();
                    int max = barElement.getMax();
                    Component label = barElement.getText();
                    Component newLabel = WailaHelper.getWailaComp(label);
                    Component args = Component.literal(Formatter.formatInt(current, 4) + " / " + Formatter.formatInt(max, 4)).withStyle(ChatFormatting.WHITE);
                    ITooltipComponent bar;
                    if (Objects.equals(newLabel, Component.empty())) {
                        bar = new CustomBarComponent((float) current / max, color, args);
                    } else if (WailaHelper.SPEED_COMP.contains(label)) {
                        args = Component.literal(new DecimalFormat().format(((float) current / max) * 100.0) + "%").withStyle(ChatFormatting.WHITE);
                        bar = new PairComponent(new WrappedComponent(WailaHelper.getWailaComp(label)), new BarComponent((float) current / max, color, args));
                    } else {
                        bar = new PairComponent(new WrappedComponent(WailaHelper.getWailaComp(label)), new BarComponent((float) current / max, color, args));
                    }
                    addElement(tooltip, bar, elementTag);
                }
                // item
                if (serverTag.contains(TagRefs.TAG_ITEM)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_ITEM);
                    CommonItemStackElement stackElement = CommonItemStackElement.load(elementTag);
                    ItemStack stack = stackElement.getStack();
                    ITooltipComponent wailaStack = new ItemStackComponent(stack, 16, 16, new Vec2(0, -5));
                    addElement(tooltip, wailaStack, elementTag);
                }
                // fluid
                if (serverTag.contains(TagRefs.TAG_FLUID)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_FLUID);
                    CommonFluidBarElement fluidElement = CommonFluidBarElement.load(elementTag);
                    FluidStack fluid = fluidElement.getFluid();
                    int fluidAmount = fluid.getAmount();
                    int max = fluidElement.getMax();
                    if (!fluid.isEmpty()) {
                        Function<ResourceLocation, TextureAtlasSprite> map = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
                        ResourceLocation stillTexture = IClientFluidTypeExtensions.of(fluid.getFluid()).getStillTexture(fluid);
                        TextureAtlasSprite liquidIcon = map.apply(stillTexture);
                        int color = IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid);
                        tooltip.addLine(new PairComponent(
                                new WrappedComponent(fluid.getDisplayName()),
                                new SpriteBarComponent((float) fluidAmount / max, liquidIcon, 16, 16, color,
                                        Component.literal(Formatter.formatNumber(fluidAmount, String.valueOf(fluidAmount).length() - 1) + " / " + Formatter.formatNumber(max, String.valueOf(max).length() - 1)).withStyle(ChatFormatting.WHITE))));
                    }
                }
                // box
                if (serverTag.contains(TAG_BOX)) {
                    CompoundTag elementTag = serverTag.getCompound(TAG_BOX);
                    CommonBoxElement boxElement = CommonBoxElement.load(elementTag);
                    List<ItemStack> gridStacks = boxElement.getGridStacks();
                    int size = boxElement.getSize();
                    CustomBoxComponent box = new CustomBoxComponent(gridStacks, size);
                    tooltip.addLine(box);
                }
            }
        }
    }

    public void addElement(ITooltip iTooltip, ITooltipComponent wailaComponent, CompoundTag elementTag) {
        boolean add = elementTag.getBoolean(CommonHelper.ADD_TAG);
        boolean append = elementTag.getBoolean(CommonHelper.APPEND_TAG);
        if (add) {
            iTooltip.addLine(wailaComponent);
        }
        if (append) {
            iTooltip.getLine(iTooltip.getLineCount() - 1).with(wailaComponent);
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
    public void appendData(IDataWriter iDataWriter, IServerAccessor<BlockEntity> iServerAccessor, IPluginConfig iPluginConfig) {
        CommonHelper helper = new CommonHelper();
        LookingAtCommon.THIS.addInfo(helper, iServerAccessor.getTarget(), iServerAccessor.getPlayer());
        helper.transferData(iDataWriter.raw());
    }
}
