package net.satsu.ironman.util;

import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.OptionalDouble;
import java.util.regex.Pattern;

// Item NBT and properties written by the old scripts went through JavaScript's Number() and String(),
// so values are read and written the same way to keep existing worlds working.
public final class JsValues {

    private static final Pattern DECIMAL = Pattern.compile("[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?");

    private JsValues() {
    }

    public static OptionalDouble toNumber(@Nullable Object value) {
        if (value instanceof Number number) {
            return OptionalDouble.of(number.doubleValue());
        }
        if (value instanceof Boolean bool) {
            return OptionalDouble.of(bool ? 1 : 0);
        }
        if (value instanceof NumericTag tag) {
            return OptionalDouble.of(tag.getAsDouble());
        }
        if (value instanceof StringTag tag) {
            return parse(tag.getAsString());
        }
        if (value instanceof String text) {
            return parse(text);
        }
        return OptionalDouble.empty();
    }

    public static double toNumberOrZero(@Nullable Object value) {
        return toNumber(value).orElse(0);
    }

    public static OptionalDouble parse(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return OptionalDouble.of(0);
        }

        String lower = trimmed.toLowerCase(Locale.ROOT);
        try {
            if (lower.startsWith("0x")) {
                return OptionalDouble.of(Long.parseLong(trimmed.substring(2), 16));
            }
            if (lower.startsWith("0b")) {
                return OptionalDouble.of(Long.parseLong(trimmed.substring(2), 2));
            }
            if (lower.startsWith("0o")) {
                return OptionalDouble.of(Long.parseLong(trimmed.substring(2), 8));
            }
        } catch (NumberFormatException e) {
            return OptionalDouble.empty();
        }

        return switch (trimmed) {
            case "Infinity", "+Infinity" -> OptionalDouble.of(Double.POSITIVE_INFINITY);
            case "-Infinity" -> OptionalDouble.of(Double.NEGATIVE_INFINITY);
            default -> DECIMAL.matcher(trimmed).matches() ? OptionalDouble.of(Double.parseDouble(trimmed)) : OptionalDouble.empty();
        };
    }

    @Nullable
    public static Object fromTag(@Nullable Tag tag) {
        if (tag == null) {
            return null;
        }
        if (tag instanceof NumericTag numeric) {
            return numeric.getAsDouble();
        }
        return tag.getAsString();
    }

    public static String toText(Object value) {
        if (value instanceof Double number && number == Math.rint(number) && !Double.isInfinite(number) && Math.abs(number) < 1e21) {
            return Long.toString(number.longValue());
        }
        return String.valueOf(value);
    }
}
