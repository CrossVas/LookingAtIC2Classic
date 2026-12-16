package dev.crossvas.lookingatplugin.mods.waila.internal;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import mcp.mobius.waila.api.ITooltipComponent;
import mcp.mobius.waila.util.DisplayUtil;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CustomBoxComponent implements ITooltipComponent.HorizontalGrowing {
    private final List<ItemStack> items;
    private final int rowSize;
    private int gridWidth;
    private int gridHeight;

    public CustomBoxComponent(List<ItemStack> items, int rowSize) {
        this.items = items;
        this.rowSize = rowSize;
    }

    public int getMinimalWidth() {
        return Math.min(this.items.size(), this.rowSize) * 18 + 2;
    }

    public void setGrownWidth(int grownWidth) {
        this.gridWidth = this.rowSize;
        this.gridHeight = this.items.isEmpty() ? 0 : Mth.positiveCeilDiv(this.items.size(), this.gridWidth);
    }

    public int getHeight() {
        return this.gridHeight * 18 + 2;
    }

    public void render(PoseStack matrices, int x, int y, float delta) {
        if (this.items.isEmpty()) return;

        int width = Math.min(this.items.size(), this.rowSize) * 18 + 2;
        int height = this.getHeight();

        GuiComponent.fill(matrices, x, y, x + width, y + height, 0xFF202020);
        GuiComponent.fill(matrices, x, y, x + width, y + 1, 0xFF555555);
        GuiComponent.fill(matrices, x, y + height - 1, x + width, y + height, 0xFF555555);
        GuiComponent.fill(matrices, x, y, x + 1, y + height, 0xFF555555);
        GuiComponent.fill(matrices, x + width - 1, y, x + width, y + height, 0xFF555555);

        PoseStack pose = RenderSystem.getModelViewStack();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        RenderSystem.applyModelViewMatrix();

        for (int i = 0; i < this.items.size(); i++) {
            ItemStack item = this.items.get(i);
            int ix = 18 * (i % this.rowSize) + 1;
            int iy = 18 * (i / this.rowSize) + 1;
            DisplayUtil.renderStack(ix, iy, item);
        }

        pose.popPose();
        RenderSystem.applyModelViewMatrix();
    }
}
