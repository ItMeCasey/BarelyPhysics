package com.itmecasey.barelyphysics.forge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

/** Dev-only: opens each config screen from the title screen, saves a picture and quits. */
public final class ScreenShots {
    private static int ticks;

    private ScreenShots() {
    }

    public static void install() {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post event) -> tick(Minecraft.getInstance()));
    }

    private static void tick(Minecraft minecraft) {
        if (ticks == 0 && !(minecraft.screen instanceof TitleScreen && minecraft.getOverlay() == null)) {
            return;
        }
        ticks++;
        if (ticks == 2) {
            minecraft.getWindow().setWindowed(1920, 1080);
            minecraft.options.guiScale().set(2);
            minecraft.resizeDisplay();
        } else if (ticks == 20) {
            minecraft.setScreen(new ConfigScreen(null));
        } else if (ticks == 40) {
            grab(minecraft, "config.png");
        } else if (ticks == 45) {
            minecraft.setScreen(new ListScreen(new ConfigScreen(null), PhysicsConfig.ListSetting.BLOCK_IN,
                    Component.translatable(PhysicsConfig.ListSetting.BLOCK_IN.translationKey)));
        } else if (ticks == 65) {
            grab(minecraft, "list.png");
        } else if (ticks == 70) {
            minecraft.setScreen(new PickerScreen(new ConfigScreen(null), PhysicsConfig.ListSetting.BLOCK_IN,
                    Component.translatable(PhysicsConfig.ListSetting.BLOCK_IN.translationKey)));
        } else if (ticks == 90) {
            grab(minecraft, "picker.png");
        } else if (ticks == 100) {
            minecraft.stop();
        }
    }

    private static void grab(Minecraft minecraft, String name) {
        Screenshot.grab(minecraft.gameDirectory, name, minecraft.getMainRenderTarget(), message -> System.out.println("SHOT " + name));
    }
}
