package net.satsu.ironman.util;

import org.jetbrains.annotations.Nullable;

public interface Named {

    String getName();

    @Nullable
    static <E extends Named> E byName(E[] values, @Nullable String name) {
        for (E value : values) {
            if (value.getName().equals(name)) {
                return value;
            }
        }

        return null;
    }
}
