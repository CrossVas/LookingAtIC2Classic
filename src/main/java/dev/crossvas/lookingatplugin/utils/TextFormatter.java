package dev.crossvas.lookingatplugin.utils;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public enum TextFormatter {
    BLACK(ChatFormatting.BLACK),
    DARK_BLUE(ChatFormatting.DARK_BLUE),
    DARK_GREEN(ChatFormatting.DARK_GREEN),
    DARK_AQUA(ChatFormatting.DARK_AQUA),
    DARK_RED(ChatFormatting.DARK_RED),
    DARK_PURPLE(ChatFormatting.DARK_PURPLE),
    GOLD(ChatFormatting.GOLD),
    GRAY(ChatFormatting.GRAY),
    DARK_GRAY(ChatFormatting.DARK_GRAY),
    BLUE(ChatFormatting.BLUE),
    GREEN(ChatFormatting.GREEN),
    AQUA(ChatFormatting.AQUA),
    RED(ChatFormatting.RED),
    LIGHT_PURPLE(ChatFormatting.LIGHT_PURPLE),
    YELLOW(ChatFormatting.YELLOW),
    WHITE(ChatFormatting.WHITE),
    OBFUSCATED(ChatFormatting.OBFUSCATED),
    BOLD(ChatFormatting.BOLD),
    STRIKETHROUGH(ChatFormatting.STRIKETHROUGH),
    UNDERLINE(ChatFormatting.UNDERLINE),
    ITALIC(ChatFormatting.ITALIC);

    private static final TextFormatter[] VALUES = values();

    private static final TextFormatter[] COLORS = { AQUA, RED, YELLOW, BLUE, LIGHT_PURPLE, GREEN };

    private static final TextFormatter[] TIERS = { DARK_GRAY, GRAY, AQUA, GOLD, DARK_PURPLE, BLUE, LIGHT_PURPLE, RED, DARK_AQUA };

    final ChatFormatting FORMAT;

    TextFormatter(ChatFormatting formatting) {
        this.FORMAT = formatting;
    }

    public MutableComponent translate(String translatable) {
        return Component.translatable(translatable).withStyle(FORMAT);
    }

    public MutableComponent translate(String translatable, Object... args) {
        return Component.translatable(translatable, args).withStyle(FORMAT);
    }

    public MutableComponent literal(String literal) {
        return Component.literal(literal).withStyle(FORMAT);
    }

    public MutableComponent component(Component component) {
        return component.copy().withStyle(FORMAT);
    }

    public static TextFormatter formatPercentage(int dropChance) {
        return dropChance >= 90 ? GREEN : dropChance > 75 ? YELLOW : dropChance > 50 ? GOLD : dropChance > 35 ? RED : DARK_RED;
    }

    public static TextFormatter getColor(int index) {
        return index >= 0 && index < COLORS.length ? COLORS[index] : WHITE;
    }

    public static TextFormatter tier(int tier) {
        return tier >= 0 && tier < TIERS.length ? TIERS[tier] : WHITE;
    }
}
