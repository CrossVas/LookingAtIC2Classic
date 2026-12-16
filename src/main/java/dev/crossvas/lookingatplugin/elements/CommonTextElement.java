package dev.crossvas.lookingatplugin.elements;

import dev.crossvas.lookingatplugin.TagRefs;
import dev.crossvas.lookingatplugin.utils.interfaces.LookingAtElement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

public class CommonTextElement implements LookingAtElement {

    Component TEXT;
    boolean CENTERED;

    public CommonTextElement(Component text, boolean centered) {
        this.TEXT = text;
        this.CENTERED = centered;
    }

    public Component getText() {
        return TEXT;
    }

    public boolean isCentered() {
        return this.CENTERED;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putString("text", Component.Serializer.toJson(TEXT));
        tag.putBoolean("centered", this.CENTERED);
        return tag;
    }

    public static CommonTextElement load(CompoundTag tag) {
        Component text = Component.Serializer.fromJson(tag.getString("text"));
        boolean centered = tag.getBoolean("centered");
        return new CommonTextElement(text, centered);
    }

    @Override
    public String getTagId() {
        return TagRefs.TAG_TEXT;
    }
}
