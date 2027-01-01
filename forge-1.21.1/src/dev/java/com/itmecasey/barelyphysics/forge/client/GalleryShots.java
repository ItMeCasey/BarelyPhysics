package com.itmecasey.barelyphysics.forge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

/** Dev-only: opens the "Gallery" world, drops items on a platform in the sky, saves two pictures and quits. */
public final class GalleryShots {
    private static int ticks = -1;
    private static boolean opening;
    private static final int X = 0;
    private static final int Y = 200;
    private static final int Z = 0;

    private GalleryShots() {
    }

    public static void install() {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post event) -> tick(Minecraft.getInstance()));
    }

    private static void tick(Minecraft minecraft) {
        if (!opening) {
            if (minecraft.screen instanceof TitleScreen && minecraft.getOverlay() == null) {
                opening = true;
                minecraft.createWorldOpenFlows().openWorld("Gallery", () -> { });
            }
            return;
        }
        if (minecraft.player == null) {
            // Forge may ask for a backup first: go on without one.
            if (minecraft.screen != null && minecraft.screen.getClass().getSimpleName().equals("BackupConfirmScreen")) {
                minecraft.screen.children().stream().filter(child -> child instanceof Button button
                        && button.getMessage().toString().contains("selectWorld.backupJoinSkipButton")).findFirst()
                        .ifPresent(child -> ((Button) child).onPress());
            }
            return;
        }
        ticks++;
        MinecraftServer server = minecraft.getSingleplayerServer();
        if (ticks == 20) {
            minecraft.getWindow().setWindowed(1920, 1080);
            minecraft.resizeDisplay();
            minecraft.options.hideGui = true;
            run(server, "gamemode spectator @a", "time set 6000", "weather clear", "gamerule doDaylightCycle false",
                    "fill -10 199 -10 10 199 10 minecraft:smooth_stone", "fill -10 200 -10 10 210 10 minecraft:air",
                    "fill 2 200 0 5 200 3 minecraft:snow[layers=2]", "tp @a 0.5 201.4 -2.6 0 38");
        } else if (ticks == 100) {
            run(server, "kill @e[type=item]");
            drop(server, "diamond_sword", -1.3, 200.5, 1.0, 1);
            drop(server, "trident", -0.2, 200.5, 2.4, 1);
            drop(server, "apple", 0.2, 200.5, 0.6, 20);
            drop(server, "golden_pickaxe", 1.4, 200.5, 1.8, 1);
            drop(server, "crafting_table", -2.2, 200.5, 2.2, 1);
            drop(server, "emerald", 3.0, 200.6, 1.2, 1);
            drop(server, "bread", 0.9, 200.5, 3.2, 40);
            drop(server, "iron_ingot", -1.0, 200.5, 3.4, 50);
        } else if (ticks == 200) {
            grab(minecraft, "lying.png");
        } else if (ticks == 205) {
            run(server, "kill @e[type=item]", "tp @a 0.5 201.6 -3.4 0 12");
        } else if (ticks == 220) {
            String[] items = {"diamond_sword", "golden_apple", "crafting_table", "trident", "diamond_pickaxe", "furnace", "bow"};
            for (int i = 0; i < items.length; i++) {
                drop(server, items[i], -2.4 + i * 0.8, 203.0 + (i % 3) * 0.45, 1.2 + (i % 2) * 0.6, 1);
            }
        } else if (ticks == 227) {
            grab(minecraft, "tumbling.png");
        } else if (ticks == 250) {
            minecraft.stop();
        }
    }

    private static void drop(MinecraftServer server, String item, double x, double y, double z, int count) {
        run(server, "summon minecraft:item " + x + " " + y + " " + z + " {PickupDelay:32767,Motion:[0.0,0.0,0.0],Item:{id:\"minecraft:"
                + item + "\",count:" + count + "}}");
    }

    private static void run(MinecraftServer server, String... commands) {
        server.execute(() -> {
            for (String command : commands) {
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
            }
        });
    }

    private static void grab(Minecraft minecraft, String name) {
        Screenshot.grab(minecraft.gameDirectory, name, minecraft.getMainRenderTarget(), message -> System.out.println("SHOT " + name));
    }
}
