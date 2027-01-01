// Adapted from ItemPhysic Lite by CreativeMD (LGPL-3.0); modified for Barely Physics in December 2026.
package com.itmecasey.barelyphysics.forge.client;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeConfigSpec;

/** Client settings. List entries are ids ("minecraft:snow") or tags ("#minecraft:wool"). */
public final class PhysicsConfig {
    static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.DoubleValue ROTATE_SPEED;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCK_OFFSET;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCK_BELOW_OFFSET;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> VANILLA_RENDERED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ROTATE_SPEED = builder.comment("How fast falling items tumble.").defineInRange("rotateSpeed", 1.0, 0.0, 10.0);
        BLOCK_OFFSET = list(builder, "Blocks an item lies in, where it is drawn higher.", "blockRequireOffset",
                List.of("minecraft:snow", "minecraft:soul_sand", "minecraft:mud"));
        BLOCK_BELOW_OFFSET = list(builder, "Blocks an item lies on, where it is drawn higher.", "blockBelowRequireOffset", List.of());
        VANILLA_RENDERED = list(builder, "Items that keep the vanilla floating look.", "vanillaRendered", List.of());
        SPEC = builder.build();
    }

    private PhysicsConfig() {
    }

    private static ForgeConfigSpec.ConfigValue<List<? extends String>> list(ForgeConfigSpec.Builder builder, String comment, String name, List<String> values) {
        return builder.comment(comment).defineListAllowEmpty(name, values,
                entry -> entry instanceof String s && ResourceLocation.tryParse(s.startsWith("#") ? s.substring(1) : s) != null);
    }

    static float rotateSpeed() {
        return ROTATE_SPEED.get().floatValue();
    }

    static boolean needsOffset(BlockState state, BlockState below) {
        return matches(BLOCK_OFFSET.get(), state.getBlockHolder(), Registries.BLOCK)
                || matches(BLOCK_BELOW_OFFSET.get(), below.getBlockHolder(), Registries.BLOCK);
    }

    public static boolean vanillaRendered(ItemStack stack) {
        return matches(VANILLA_RENDERED.get(), stack.getItemHolder(), Registries.ITEM);
    }

    private static <T> boolean matches(List<? extends String> entries, Holder<T> holder, ResourceKey<? extends net.minecraft.core.Registry<T>> registry) {
        for (String entry : entries) {
            if (entry.startsWith("#")) {
                if (holder.is(TagKey.create(registry, ResourceLocation.parse(entry.substring(1))))) {
                    return true;
                }
            } else if (holder.is(ResourceLocation.parse(entry))) {
                return true;
            }
        }
        return false;
    }
}
