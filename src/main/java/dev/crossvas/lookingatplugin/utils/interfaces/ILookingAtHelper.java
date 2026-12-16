package dev.crossvas.lookingatplugin.utils.interfaces;

import net.minecraft.nbt.CompoundTag;

public interface ILookingAtHelper {

    void add(LookingAtElement element);
    void append(LookingAtElement element);
    void transferData(CompoundTag serverData);
}
