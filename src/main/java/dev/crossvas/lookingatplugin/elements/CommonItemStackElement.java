package dev.crossvas.lookingatplugin.elements;

import dev.crossvas.lookingatplugin.TagRefs;
import dev.crossvas.lookingatplugin.utils.interfaces.LookingAtElement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class CommonItemStackElement implements LookingAtElement {

    ItemStack STACK;

    public CommonItemStackElement(ItemStack stack) {
        this.STACK = stack;
    }

    public ItemStack getStack() {
        return this.STACK;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("stack", this.STACK.save(new CompoundTag()));
        tag.putInt("count", this.STACK.getCount());
        return tag;
    }

    public static CommonItemStackElement load(CompoundTag tag) {
        ItemStack stack = ItemStack.of(tag.getCompound("stack"));
        stack.setCount(tag.getInt("count"));
        return new CommonItemStackElement(stack);
    }

    @Override
    public String getTagId() {
        return TagRefs.TAG_ITEM;
    }
}
