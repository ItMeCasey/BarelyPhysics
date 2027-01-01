// Adapted from ItemPhysic Lite by CreativeMD (LGPL-3.0); modified for Barely Physics in December 2026.
package com.itmecasey.barelyphysics.forge.client;

import com.itmecasey.barelyphysics.forge.mixin.EntityAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class PhysicsClient {
    private static final double RANDOM_Y_OFFSET_SCALE = 0.05 / (Math.PI * 2);
    private static long lastFrameTime;

    private PhysicsClient() {
    }

    public static void init(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, PhysicsConfig.SPEC);
        context.getModEventBus().addListener((ModConfigEvent.Loading event) -> PhysicsConfig.reload());
        context.getModEventBus().addListener((ModConfigEvent.Reloading event) -> PhysicsConfig.reload());
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent.Post event) -> lastFrameTime = System.nanoTime());
    }

    /** Draws the item lying or tumbling. Returns false to leave it to vanilla. */
    public static boolean render(ItemEntity entity, PoseStack pose, MultiBufferSource buffer, int light, ItemRenderer itemRenderer, RandomSource random) {
        if (entity.getAge() == 0 || PhysicsConfig.vanillaRendered(entity.getItem())) {
            return false;
        }

        pose.pushPose();
        ItemStack stack = entity.getItem();
        random.setSeed(stack.isEmpty() ? 187 : Item.getId(stack.getItem()) + stack.getDamageValue());
        BakedModel model = itemRenderer.getModel(stack, entity.level(), (LivingEntity) null, entity.getId());
        boolean block = model.isGui3d();
        int count = modelCount(stack);
        float rotateBy = (System.nanoTime() - lastFrameTime) / 200000000F * PhysicsConfig.rotateSpeed();
        if (Minecraft.getInstance().isPaused()) {
            rotateBy = 0;
        }

        Vec3 stuck = ((EntityAccessor) entity).barelyphysics$getStuckSpeedMultiplier();
        if (stuck != null && stuck.lengthSqr() > 0) {
            rotateBy *= stuck.x * 0.2;
        }

        pose.mulPose(Axis.XP.rotation((float) Math.PI / 2));
        pose.mulPose(Axis.ZP.rotation(entity.getYRot()));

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
        if (model.usesBlockLight()) {
            pose.translate(0, -0.2, -0.08);
        } else if (PhysicsConfig.needsOffset(entity.level().getBlockState(pos), entity.level().getBlockState(pos.below()))) {
            pose.translate(0, 0.0, -0.14 - entity.bobOffs * RANDOM_Y_OFFSET_SCALE);
        } else {
            pose.translate(0, 0, -0.04 - entity.bobOffs * RANDOM_Y_OFFSET_SCALE);
        }

        double height = 0.2;
        if (block) {
            pose.translate(0, height, 0);
        }
        pose.mulPose(Axis.YP.rotation(entity.getXRot()));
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
            itemRenderer.render(stack, ItemDisplayContext.GROUND, false, pose, buffer, light, OverlayTexture.NO_OVERLAY, model);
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

    private static int modelCount(ItemStack stack) {
        int n = stack.getCount();
        return n > 48 ? 5 : n > 32 ? 4 : n > 16 ? 3 : n > 1 ? 2 : 1;
    }
}
