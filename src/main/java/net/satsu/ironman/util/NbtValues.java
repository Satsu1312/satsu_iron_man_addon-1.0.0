package net.satsu.ironman.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalDouble;

public final class NbtValues {

    private NbtValues() {
    }

    @Nullable
    public static Tag find(ItemStack stack, String key) {
        CompoundTag tag = stack.getTag();
        return tag == null ? null : tag.get(key);
    }

    @Nullable
    public static String asString(@Nullable Tag tag) {
        return tag instanceof StringTag ? tag.getAsString() : null;
    }

    public static OptionalDouble asNumber(@Nullable Tag tag) {
        if (tag instanceof NumericTag numeric) {
            return OptionalDouble.of(numeric.getAsDouble());
        }

        if (tag instanceof StringTag) {
            return parseNumber(tag.getAsString());
        }

        return OptionalDouble.empty();
    }

    public static OptionalDouble parseNumber(@Nullable String text) {
        if (text == null) {
            return OptionalDouble.empty();
        }

        try {
            return OptionalDouble.of(Double.parseDouble(text.trim()));
        } catch (NumberFormatException ignored) {
            return OptionalDouble.empty();
        }
    }
}
