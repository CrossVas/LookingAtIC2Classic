package dev.crossvas.lookingatplugin.utils.interfaces;

import net.minecraft.nbt.CompoundTag;

public interface LookingAtElement {
    CompoundTag save(CompoundTag tag);
    String getTagId();
}
