package com.bluup.manifestation.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * NeoForge 1.21.1 port helper: 1.21 item stacks have no NBT tag. Upstream's per-stack NBT (and Hex's old
 * {@code NBTHelper} ItemStack overloads) now live in the vanilla {@code minecraft:custom_data} component,
 * with the same keys.
 */
public final class StackNbt {
    private StackNbt() {
    }

    /** A copy of the stack's custom data, or null if it has none. Changes to it are not saved; use {@link #edit}. */
    public static @Nullable CompoundTag getTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    private static CompoundTag tagOrEmpty(ItemStack stack) {
        CompoundTag tag = getTag(stack);
        return tag != null ? tag : new CompoundTag();
    }

    public static void edit(ItemStack stack, Consumer<CompoundTag> action) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, action);
    }

    public static boolean contains(ItemStack stack, String key) {
        return tagOrEmpty(stack).contains(key);
    }

    public static boolean contains(ItemStack stack, String key, int type) {
        return tagOrEmpty(stack).contains(key, type);
    }

    public static boolean hasCompound(ItemStack stack, String key) {
        return tagOrEmpty(stack).contains(key, Tag.TAG_COMPOUND);
    }

    public static CompoundTag getCompound(ItemStack stack, String key) {
        return tagOrEmpty(stack).getCompound(key);
    }

    public static void putCompound(ItemStack stack, String key, CompoundTag value) {
        edit(stack, tag -> tag.put(key, value));
    }

    public static void putBoolean(ItemStack stack, String key, boolean value) {
        edit(stack, tag -> tag.putBoolean(key, value));
    }

    public static void putString(ItemStack stack, String key, String value) {
        edit(stack, tag -> tag.putString(key, value));
    }

    public static void putLong(ItemStack stack, String key, long value) {
        edit(stack, tag -> tag.putLong(key, value));
    }

    public static void putInt(ItemStack stack, String key, int value) {
        edit(stack, tag -> tag.putInt(key, value));
    }

    public static void remove(ItemStack stack, String key) {
        if (contains(stack, key)) {
            edit(stack, tag -> tag.remove(key));
        }
    }

    public static boolean getBoolean(ItemStack stack, String key, boolean fallback) {
        CompoundTag tag = tagOrEmpty(stack);
        return tag.contains(key) ? tag.getBoolean(key) : fallback;
    }

    public static @Nullable String getString(ItemStack stack, String key) {
        CompoundTag tag = tagOrEmpty(stack);
        return tag.contains(key, Tag.TAG_STRING) ? tag.getString(key) : null;
    }

    public static long getLong(ItemStack stack, String key) {
        return tagOrEmpty(stack).getLong(key);
    }

    public static int getInt(ItemStack stack, String key) {
        return tagOrEmpty(stack).getInt(key);
    }
}
