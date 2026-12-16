package dev.crossvas.lookingatplugin.elements;

import dev.crossvas.lookingatplugin.TagRefs;
import dev.crossvas.lookingatplugin.utils.interfaces.LookingAtElement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

public class CommonBarElement implements LookingAtElement {

    int current, max;
    int color;
    Component text;

    public CommonBarElement(int current, int max, Component text, int color) {
        this.current = current;
        this.max = max;
        this.text = text;
        this.color = color;
    }

    public int getCurrent() {
        return this.current;
    }

    public int getMax() {
        return this.max;
    }

    public Component getText() {
        return this.text;
    }

    public int getColor() {
        return color;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putString("text", Component.Serializer.toJson(this.text));
        tag.putInt("current", this.current);
        tag.putInt("max", this.max);
        tag.putInt("color", this.color);
        return tag;
    }

    public static CommonBarElement load(CompoundTag tag) {
        Component text = Component.Serializer.fromJson(tag.getString("text"));
        int current = tag.getInt("current");
        int max = tag.getInt("max");
        int color = tag.getInt("color");
        return new CommonBarElement(current, max, text, color);
    }

    @Override
    public String getTagId() {
        return TagRefs.TAG_BAR;
    }
}
