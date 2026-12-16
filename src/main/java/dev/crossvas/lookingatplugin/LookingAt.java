package dev.crossvas.lookingatplugin;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;

@Mod(LookingAt.ID)
public class LookingAt {

    public static final String ID = "lookingatic2c";

    public static final ResourceLocation FORGE_FLUID = new ResourceLocation("fluid");

    public LookingAt() {
        LookingAtCommon.THIS.init();
    }

    public static ResourceLocation rl(String path) {
        return new ResourceLocation(ID, path);
    }
}
