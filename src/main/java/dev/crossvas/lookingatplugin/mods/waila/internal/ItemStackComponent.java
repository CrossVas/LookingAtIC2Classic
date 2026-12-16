package dev.crossvas.lookingatplugin.mods.waila.internal;

import com.mojang.blaze3d.vertex.PoseStack;
import mcp.mobius.waila.api.ITooltipComponent;
import mcp.mobius.waila.api.component.ItemComponent;
import mcp.mobius.waila.util.DisplayUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec2;

public class ItemStackComponent implements ITooltipComponent {
    public static final ItemComponent EMPTY;
    public final ItemStack stack;

    int width;
    int height;
    private final Vec2 translation;

    public ItemStackComponent(ItemStack stack, int width, int height, Vec2 translation) {
        this.stack = stack;
        this.width = width;
        this.height = height;
        this.translation = translation;
    }

    public ItemStackComponent(ItemStack stack, Vec2 translation) {
        this(stack, 18, 18, translation);
    }

    public ItemStackComponent(ItemStack stack) {
        this(stack, 18, 18, Vec2.ZERO);
    }

    public ItemStackComponent(ItemLike item, int width, int height, Vec2 translation) {
        this(new ItemStack(item), width, height, translation);
    }

    public ItemStackComponent(ItemLike item, Vec2 translation) {
        this(new ItemStack(item), 18, 18, translation);
    }

    public ItemStackComponent(ItemLike item) {
        this(new ItemStack(item), 18, 18, Vec2.ZERO);
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public void render(PoseStack matrices, int x, int y, float delta) {
        if (!this.stack.isEmpty()) {
            DisplayUtil.renderStack((int) (x + 1 + translation.x), (int) (y + 1 + translation.y), stack);
        }

    }

    static {
        EMPTY = new ItemComponent(ItemStack.EMPTY);
    }
}
