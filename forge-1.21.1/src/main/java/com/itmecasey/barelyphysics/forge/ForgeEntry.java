package com.itmecasey.barelyphysics.forge;

import com.itmecasey.barelyphysics.ModInfo;
import com.itmecasey.barelyphysics.forge.client.PhysicsClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(ModInfo.ID)
public final class ForgeEntry {
    public ForgeEntry(FMLJavaModLoadingContext context) {
        // Client only: on a dedicated server the mod loads and does nothing.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            PhysicsClient.init(context);
        }
        if (System.getenv("MOD_SHOT") != null && FMLEnvironment.dist == Dist.CLIENT) {
            try {
                Class.forName("com.itmecasey.barelyphysics.forge.client." + (System.getenv("MOD_SHOT").equals("gallery") ? "GalleryShots" : "ScreenShots")).getMethod("install").invoke(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("MOD_SHOT is set but the screenshot tour is not in this build (run with -PdevTools)", e);
            }
        }
        if (System.getenv("MOD_SELFTEST") != null) {
            try {
                Class.forName("com.itmecasey.barelyphysics.forge.dev.SelfTest").getMethod("install").invoke(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("MOD_SELFTEST is set but the self test is not in this build (run with -PdevTools)", e);
            }
        }
    }
}
