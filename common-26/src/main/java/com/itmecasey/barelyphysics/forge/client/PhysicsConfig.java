// Adapted from ItemPhysic Lite by CreativeMD (LGPL-3.0); modified for Barely Physics in January 2027.
package com.itmecasey.barelyphysics.forge.client;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeConfigSpec;

/** Client settings. List entries are ids ("minecraft:snow") or tags ("#minecraft:wool"). */
public final class PhysicsConfig {
    static final ForgeConfigSpec SPEC;
    static final double MAX_ROTATE_SPEED = 10.0;
    private static final ForgeConfigSpec.DoubleValue ROTATE_SPEED;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCK_OFFSET;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCK_BELOW_OFFSET;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> VANILLA_RENDERED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ROTATE_SPEED = builder.comment("How fast falling items tumble.").defineInRange("rotateSpeed", 1.0, 0.0, MAX_ROTATE_SPEED);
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
                entry -> entry instanceof String s && Identifier.tryParse(s.startsWith("#") ? s.substring(1) : s) != null);
    }

    static float rotateSpeed() {
        return ROTATE_SPEED.get().floatValue();
    }

    // Parsed once per config load, because these are checked for every dropped item on every frame.
    private static final Map<ForgeConfigSpec.ConfigValue<List<? extends String>>, Entries<?>> CACHE = new ConcurrentHashMap<>();

    private record Entries<T>(Set<Identifier> ids, List<TagKey<T>> tags) {
        boolean matches(Holder<T> holder) {
            for (TagKey<T> tag : tags) {
                if (holder.is(tag)) {
                    return true;
                }
            }
            return holder.unwrapKey().map(key -> ids.contains(key.identifier())).orElse(false);
        }
    }

    static void reload() {
        CACHE.clear();
    }

    static void setRotateSpeed(double speed) {
        ROTATE_SPEED.set(speed);
    }

    static void save() {
        SPEC.save();
    }

    static void resetToDefaults() {
        ROTATE_SPEED.set(ROTATE_SPEED.getDefault());
        for (ListSetting setting : ListSetting.values()) {
            setting.value.set(setting.value.getDefault());
        }
        save();
        reload();
    }

    /** Something the picker can offer for a list. */
    record Choice(String id, ItemStack icon, Component name) {
    }

    /** The three lists, as the config screen edits them. */
    enum ListSetting {
        BLOCK_IN("barelyphysics.config.block_offset", BLOCK_OFFSET, BuiltInRegistries.BLOCK),
        BLOCK_ON("barelyphysics.config.block_below_offset", BLOCK_BELOW_OFFSET, BuiltInRegistries.BLOCK),
        VANILLA("barelyphysics.config.vanilla_rendered", VANILLA_RENDERED, BuiltInRegistries.ITEM);

        final String translationKey;
        private final ForgeConfigSpec.ConfigValue<List<? extends String>> value;
        private final Registry<?> registry;

        ListSetting(String translationKey, ForgeConfigSpec.ConfigValue<List<? extends String>> value, Registry<?> registry) {
            this.translationKey = translationKey;
            this.value = value;
            this.registry = registry;
        }

        /** Every item, or every block that has an item to show it with. Other blocks can still be typed in. */
        List<Choice> choices() {
            List<Choice> choices = new ArrayList<>();
            for (Object value : registry) {
                Item item = value instanceof Block block ? block.asItem() : (Item) value;
                // A wall torch or wall sign shares its item with the standing one, and would show as a twin icon.
                if (item != Items.AIR && (!(value instanceof Block block) || Block.byItem(item) == block)) {
                    Identifier id = value instanceof Block block ? BuiltInRegistries.BLOCK.getKey(block) : BuiltInRegistries.ITEM.getKey(item);
                    choices.add(choice(id, item));
                }
            }
            return choices;
        }

        /**
         * With no world loaded, item components are not bound and a normal stack cannot be made, so the icon is built
         * from the item's model alone and the name from the item.
         */
        private static Choice choice(Identifier id, Item item) {
            if (BuiltInRegistries.ITEM.wrapAsHolder(item).areComponentsBound()) {
                ItemStack stack = new ItemStack(item);
                return new Choice(id.toString(), stack, stack.getHoverName());
            }
            DataComponentMap model = DataComponentMap.builder().set(DataComponents.ITEM_MODEL, BuiltInRegistries.ITEM.getKey(item)).build();
            return new Choice(id.toString(), new ItemStack(Holder.direct(item, model), 1), Component.translatable(item.getDescriptionId()));
        }

        List<? extends String> entries() {
            return value.get();
        }

        /** Whether the list has this id or tag, however it was written in the file ("snow" is "minecraft:snow"). */
        boolean contains(String entry) {
            return entries().stream().anyMatch(other -> canonical(other).equals(entry));
        }

        /** Adds the entry, or removes it if the list already has it. */
        void toggle(String entry) {
            List<String> entries = new ArrayList<>(entries());
            if (!entries.removeIf(other -> canonical(other).equals(entry))) {
                entries.add(entry);
            }
            set(entries);
        }

        private static String canonical(String entry) {
            return entry.startsWith("#") ? "#" + Identifier.parse(entry.substring(1)) : Identifier.parse(entry).toString();
        }

        boolean exists(Identifier id) {
            return registry.containsKey(id);
        }

        void set(List<String> entries) {
            value.set(entries);
            save();
            reload();
        }
    }

    static boolean needsOffset(BlockState state, BlockState below) {
        return matches(BLOCK_OFFSET, state.typeHolder(), Registries.BLOCK)
                || matches(BLOCK_BELOW_OFFSET, below.typeHolder(), Registries.BLOCK);
    }

    static boolean vanillaRendered(ItemStack stack) {
        return matches(VANILLA_RENDERED, stack.typeHolder(), Registries.ITEM);
    }

    @SuppressWarnings("unchecked")
    private static <T> boolean matches(ForgeConfigSpec.ConfigValue<List<? extends String>> value, Holder<T> holder,
            ResourceKey<? extends Registry<T>> registry) {
        return ((Entries<T>) CACHE.computeIfAbsent(value, v -> parse(v.get(), registry))).matches(holder);
    }

    private static <T> Entries<T> parse(List<? extends String> entries, ResourceKey<? extends Registry<T>> registry) {
        Set<Identifier> ids = new HashSet<>();
        List<TagKey<T>> tags = new ArrayList<>();
        for (String entry : entries) {
            if (entry.startsWith("#")) {
                tags.add(TagKey.create(registry, Identifier.parse(entry.substring(1))));
            } else {
                ids.add(Identifier.parse(entry));
            }
        }
        return new Entries<>(ids, tags);
    }
}
