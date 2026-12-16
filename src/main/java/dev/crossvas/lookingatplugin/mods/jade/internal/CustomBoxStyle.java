package dev.crossvas.lookingatplugin.mods.jade.internal;

import snownee.jade.api.ui.BoxStyle;

@SuppressWarnings("all")
public class CustomBoxStyle extends BoxStyle {

    public CustomBoxStyle(int backColor) {
        this();
        this.bgColor = backColor;
    }

    public CustomBoxStyle() {
        this.borderWidth = 1.0F;
        this.borderColor = 0xFFFFFFFF;
    }
}
