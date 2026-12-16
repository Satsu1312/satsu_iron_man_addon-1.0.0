package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.LivingEntity;
import net.satsu.ironman.util.ItemSlot;
import net.satsu.ironman.util.Named;
import net.satsu.ironman.util.NbtValues;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.OptionalDouble;

public class SlotNbtRangeCondition extends Condition {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot to check (mainhand, offhand, feet, legs, chest, head, curios:<slot>)");
    public static final PalladiumProperty<String> NBT_KEY = new StringProperty("nbtKey").configurable("The NBT key to check");
    public static final PalladiumProperty<Integer> MIN = new IntegerProperty("min").configurable("Minimum allowed value");
    public static final PalladiumProperty<Integer> MAX = new IntegerProperty("max").configurable("Maximum allowed value");
    public static final PalladiumProperty<String> MODE = new StringProperty("mode").configurable("Comparison mode (range, greaterThan, lessThan, equals, betweenInclusive, betweenExclusive)");

    private final ConditionSerializer serializer;
    private final ItemSlot slot;
    private final String key;
    private final int min;
    private final int max;
    private final Mode mode;

    public SlotNbtRangeCondition(ConditionSerializer serializer, ItemSlot slot, String key, int min, int max, Mode mode) {
        this.serializer = serializer;
        this.slot = slot;
        this.key = key;
        this.min = min;
        this.max = max;
        this.mode = mode;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();

        if (entity == null || this.mode == null) {
            return false;
        }

        OptionalDouble number = NbtValues.asNumber(NbtValues.find(this.slot.get(entity), this.key));

        if (number.isEmpty()) {
            return false;
        }

        double value = number.getAsDouble();

        return switch (this.mode) {
            case RANGE, BETWEEN_INCLUSIVE -> value >= this.min && value <= this.max;
            case GREATER_THAN -> value > this.min;
            case LESS_THAN -> value < this.max;
            case EQUALS -> value == this.min;
            case BETWEEN_EXCLUSIVE -> value > this.min && value < this.max;
        };
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public enum Mode implements Named {

        RANGE("range"),
        BETWEEN_INCLUSIVE("betweenInclusive"),
        GREATER_THAN("greaterThan"),
        LESS_THAN("lessThan"),
        EQUALS("equals"),
        BETWEEN_EXCLUSIVE("betweenExclusive");

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(SLOT, "mainhand");
            this.withProperty(NBT_KEY, "skillCharge");
            this.withProperty(MIN, 0);
            this.withProperty(MAX, Integer.MAX_VALUE);
            this.withProperty(MODE, "range");
        }

        @Override
        public Condition make(JsonObject json) {
            return new SlotNbtRangeCondition(this,
                    ItemSlot.parse(this.getProperty(json, SLOT)),
                    this.getProperty(json, NBT_KEY),
                    this.getProperty(json, MIN),
                    this.getProperty(json, MAX),
                    Named.byName(Mode.values(), this.getProperty(json, MODE)));
        }

        @Override
        public String getDocumentationDescription() {
            return "Checks if a numeric NBT value of the item in the given slot is within a range.";
        }
    }
}
