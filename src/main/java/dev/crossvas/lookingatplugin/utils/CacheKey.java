package dev.crossvas.lookingatplugin.utils;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record CacheKey(ResourceKey<Level> dimension, long position) {}
