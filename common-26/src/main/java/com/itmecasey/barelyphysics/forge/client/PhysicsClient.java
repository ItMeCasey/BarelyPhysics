// Adapted from ItemPhysic Lite by CreativeMD (LGPL-3.0); modified for Barely Physics in January 2027.
package com.itmecasey.barelyphysics.forge.client;

import com.itmecasey.barelyphysics.forge.mixin.EntityAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class PhysicsClient {
    private static final double RANDOM_Y_OFFSET_SCALE = 0.05 / (Math.PI * 2);
    /** Vanilla's line between a flat item and a 3D one. */
    private static final double FLAT_ITEM_DEPTH = 0.0625;

    /** One dropped item as it will be drawn this frame. */
    public record Pose(boolean block, boolean raised, float yaw, float tumble, int count) {
    }

    private PhysicsClient() {
    }

    public static void init(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, PhysicsConfig.SPEC);
        ModConfigEvent.Loading.getBus(context.getModBusGroup()).addListener(event -> PhysicsConfig.reload());
        ModConfigEvent.Reloading.getBus(context.getModBusGroup()).addListener(event -> PhysicsConfig.reload());
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
    }

    /** Reads the entity for this frame and moves its tumble on. */
    public static void extract(ItemEntity entity, ItemEntityRenderState state) {
        PhysicsState physics = (PhysicsState) state;
        if (entity.getAge() == 0 || PhysicsConfig.vanillaRendered(entity.getItem())) {
            physics.barelyphysics$extract(null);
            return;
        }

        boolean block = state.item.getModelBoundingBox().getZsize() > FLAT_ITEM_DEPTH;
        // The same speed as 0.005 radians per millisecond of frame time, at a rotate speed of 1.
        float rotateBy = Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks() * 0.25F * PhysicsConfig.rotateSpeed();
        if (Minecraft.getInstance().isPaused()) {
            rotateBy = 0;
        }

        Vec3 stuck = ((EntityAccessor) entity).barelyphysics$getStuckSpeedMultiplier();
        if (stuck != null && stuck.lengthSqr() > 0) {
            rotateBy *= stuck.x * 0.2;
        }

        // The tumble angle is kept in the entity's pitch, which nothing else draws for items.
        if (!entity.onGround()) {
            rotateBy *= 2;
            Fluid fluid = fluidAt(entity, false);
            if (fluid == null && block) {
                fluid = fluidAt(entity, true);
            }
            if (fluid != null) {
                rotateBy /= 1 + fluid.getFluidType().getViscosity() / 1000F;
            }
            entity.setXRot(entity.getXRot() + rotateBy);
        } else if (!block) {
            entity.setXRot(0);
        }

        BlockPos pos = entity.blockPosition();
        boolean raised = PhysicsConfig.needsOffset(entity.level().getBlockState(pos), entity.level().getBlockState(pos.below()));
        physics.barelyphysics$extract(new Pose(block, raised, entity.getYRot(), entity.getXRot(), modelCount(entity.getItem().getCount())));
    }

    /** Draws the item lying or tumbling. Returns false to leave it to vanilla. */
    public static boolean submit(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, RandomSource random) {
        Pose item = ((PhysicsState) state).barelyphysics$pose();
        if (item == null) {
            return false;
        }

        pose.pushPose();
        random.setSeed(state.seed);
        boolean block = item.block();
        int count = item.count();

        Compat.rotate(pose, Axis.XP.rotation((float) Math.PI / 2));
        Compat.rotate(pose, Axis.ZP.rotation(item.yaw()));

        if (state.item.usesBlockLight()) {
            pose.translate(0, -0.2, -0.08);
        } else if (item.raised()) {
            pose.translate(0, 0.0, -0.14 - state.bobOffset * RANDOM_Y_OFFSET_SCALE);
        } else {
            pose.translate(0, 0, -0.04 - state.bobOffset * RANDOM_Y_OFFSET_SCALE);
        }

        double height = 0.2;
        if (block) {
            pose.translate(0, height, 0);
        }
        Compat.rotate(pose, Axis.YP.rotation(item.tumble()));
        if (block) {
            pose.translate(0, -height, 0);
        } else {
            pose.translate(0, 0, -0.09375F * (count - 1) * 0.5F);
        }

        for (int k = 0; k < count; k++) {
            pose.pushPose();
            if (k > 0 && block) {
                float x = (random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                float y = (random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                float z = (random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                pose.translate(x, y, z);
            }
            state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
            if (!block) {
                pose.translate(0.0, 0.0, 0.09375F);
            }
        }

        pose.popPose();
        return true;
    }

    /** The fluid the item is in, or (below) the fluid in the block under it. */
    private static Fluid fluidAt(ItemEntity item, boolean below) {
        BlockPos pos = below ? item.blockPosition().below() : item.blockPosition();
        FluidState state = item.level().getFluidState(pos);
        Fluid fluid = state.getType();
        if (fluid.getTickDelay(item.level()) == 0) {
            return null;
        }
        if (below || item.position().y - pos.getY() - 0.2 <= state.getHeight(item.level(), pos)) {
            return fluid;
        }
        return null;
    }

    private static int modelCount(int n) {
        return n > 48 ? 5 : n > 32 ? 4 : n > 16 ? 3 : n > 1 ? 2 : 1;
    }
}
