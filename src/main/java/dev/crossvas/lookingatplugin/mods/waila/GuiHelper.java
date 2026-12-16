package dev.crossvas.lookingatplugin.mods.waila;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import ic2.core.utils.math.ColorUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class GuiHelper {

    public static void renderBar(PoseStack matrices, int x, int y, float w, float h, float v0, float u1, float v1, int tint) {
        matrices.pushPose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorTexShader);
        RenderSystem.setShaderTexture(0, new ResourceLocation("waila", "textures/components.png"));
        int a = ColorUtils.getAlpha(tint);
        int r = ColorUtils.getRed(tint);
        int g = ColorUtils.getGreen(tint);
        int b = ColorUtils.getBlue(tint);
        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder buffer = tessellator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
        buffer.vertex(matrices.last().pose(), (float)x, (float)(y + h + 1), 0.0F).color(r, g, b, a).uv(0.0859375F, v1).endVertex();
        buffer.vertex(matrices.last().pose(), (float)x + w, (float)(y + h + 1), 0.0F).color(r, g, b, a).uv(u1, v1).endVertex();
        buffer.vertex(matrices.last().pose(), (float)x + w, (float)y, 0.0F).color(r, g, b, a).uv(u1, v0).endVertex();
        buffer.vertex(matrices.last().pose(), (float)x, (float)y, 0.0F).color(r, g, b, a).uv(0.0859375F, v0).endVertex();
        tessellator.end();
        RenderSystem.disableBlend();
        matrices.popPose();
    }

    public static void renderText(PoseStack matrices, Component text, int x, int y, int w) {
        Font font = Minecraft.getInstance().font;
        int textWidth = font.width(text);
        float textX = (float)x + Math.max((float)(w - textWidth) / 2.0F, 0.0F);
        float textY = (float)(y + 3);
        MultiBufferSource.BufferSource textBuf = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        font.drawInBatch8xOutline(text.getVisualOrderText(), textX, textY, 11184810, 2697513, matrices.last().pose(), textBuf, 15728880);
        textBuf.endBatch();
    }
}
