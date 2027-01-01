package com.itmecasey.barelyphysics.forge;

import com.itmecasey.barelyphysics.ModInfo;
import net.minecraftforge.fml.common.Mod;

@Mod(ModInfo.ID)
public final class ForgeEntry {
    public ForgeEntry() {
        if (System.getenv("MOD_SELFTEST") != null) {
            try {
                Class.forName("com.itmecasey.barelyphysics.forge.dev.SelfTest").getMethod("install").invoke(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("MOD_SELFTEST is set but the self test is not in this build (run with -PdevTools)", e);
            }
        }
    }
}
