package com.itmecasey.barelyphysics.forge.dev;

import com.itmecasey.barelyphysics.ModInfo;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;

/** Headless self test: runs on a real server at startup, prints SELFTEST lines and stops the server. Add a check per feature. */
public final class SelfTest {
    private static int failures;

    private SelfTest() {
    }

    public static void install() {
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> run(event.getServer()));
    }

    private static void check(String name, boolean ok) {
        if (!ok) {
            failures++;
        }
        System.out.println("SELFTEST " + (ok ? "PASS " : "FAIL ") + name);
    }

    private static void run(MinecraftServer server) {
        failures = 0;
        try {
            check("server started with " + ModInfo.ID + " loaded", server.overworld() != null);
        } catch (Throwable t) {
            t.printStackTrace();
            check("self test threw " + t, false);
        }
        System.out.println("SELFTEST DONE failures=" + failures);
        server.halt(false);
    }
}
