package com.itmecasey.barelyphysics.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Quaternionfc;

/** The calls that differ between Minecraft versions. */
final class Compat {
    private Compat() {
    }

    static void rotate(PoseStack pose, Quaternionfc rotation) {
        pose.mulPose(rotation);
    }

    static void setScreen(Screen screen) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(screen);
    }
}
