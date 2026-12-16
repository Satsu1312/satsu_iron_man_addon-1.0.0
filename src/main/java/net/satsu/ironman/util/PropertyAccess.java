package net.satsu.ironman.util;

import net.minecraft.world.entity.Entity;
import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.DoubleProperty;
import net.threetag.palladium.util.property.EntityPropertyHandler;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.LongProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalDouble;

public final class PropertyAccess {

    private PropertyAccess() {
    }

    @Nullable
    public static Object get(Entity entity, String name) {
        return EntityPropertyHandler.getHandler(entity)
                .map(handler -> {
                    PalladiumProperty<?> property = handler.getPropertyByName(name);
                    return property == null ? null : (Object) handler.get(property);
                })
                .orElse(null);
    }

    public static boolean set(Entity entity, String name, Object value) {
        return EntityPropertyHandler.getHandler(entity)
                .map(handler -> {
                    PalladiumProperty<?> property = handler.getPropertyByName(name);
                    Object converted = property == null ? null : convert(property, value);
                    if (converted == null) {
                        return false;
                    }
                    setUnchecked(handler, property, converted);
                    return true;
                })
                .orElse(false);
    }

    @Nullable
    private static Object convert(PalladiumProperty<?> property, Object value) {
        if (property instanceof StringProperty) {
            return JsValues.toText(value);
        }
        if (property instanceof BooleanProperty) {
            return value instanceof Boolean ? value : Boolean.valueOf("true".equals(JsValues.toText(value)));
        }

        boolean numeric = property instanceof IntegerProperty || property instanceof FloatProperty
                || property instanceof DoubleProperty || property instanceof LongProperty;
        if (!numeric) {
            return PalladiumProperty.fixValues(property, value);
        }

        OptionalDouble number = JsValues.toNumber(value);
        if (number.isEmpty()) {
            return null;
        }
        double result = number.getAsDouble();
        if (property instanceof IntegerProperty) {
            return (int) result;
        }
        if (property instanceof FloatProperty) {
            return (float) result;
        }
        if (property instanceof LongProperty) {
            return (long) result;
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static <T> void setUnchecked(EntityPropertyHandler handler, PalladiumProperty<T> property, Object value) {
        handler.set(property, (T) value);
    }
}
