package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satsu.ironman.util.ItemSlot;
import net.satsu.ironman.util.Named;
import net.satsu.ironman.util.NbtValues;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.Objects;
import java.util.OptionalDouble;

public class SlotNbtCheckCondition extends Condition {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot to check (mainhand, offhand, feet, legs, chest, head, curios:<slot>)");
    public static final PalladiumProperty<String> NBT_KEY = new StringProperty("nbtKey").configurable("The NBT key to check");
    public static final PalladiumProperty<String> NBT_VALUE = new StringProperty("nbtValue").configurable("The required NBT value");
    public static final PalladiumProperty<String> MODE = new StringProperty("mode").configurable("Comparison mode (equals, exists, notEquals, contains, numericEquals)");
    public static final PalladiumProperty<String> USE_PLAYER_UUID = new StringProperty("usePlayerUUID").configurable("Set to true to compare against the player's UUID");

    private final ConditionSerializer serializer;
    private final ItemSlot slot;
    private final String key;
    private final String expected;
    private final Mode mode;
    private final boolean comparePlayerUuid;

    public SlotNbtCheckCondition(ConditionSerializer serializer, ItemSlot slot, String key, String expected, Mode mode, boolean comparePlayerUuid) {
        this.serializer = serializer;
        this.slot = slot;
        this.key = key;
        this.expected = expected;
        this.mode = mode;
        this.comparePlayerUuid = comparePlayerUuid;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();

        if (entity == null || this.mode == null) {
            return false;
        }

        String target = this.expected;

        if (this.comparePlayerUuid) {
            if (!(entity instanceof Player)) {
                return false;
            }
            target = entity.getStringUUID();
        }

        Tag value = NbtValues.find(this.slot.get(entity), this.key);

        if (value == null) {
            return false;
        }

        return switch (this.mode) {
            case EXISTS -> true;
            case EQUALS -> Objects.equals(target, NbtValues.asString(value));
            case NOT_EQUALS -> !Objects.equals(target, NbtValues.asString(value));
            case CONTAINS -> {
                String text = NbtValues.asString(value);
                yield text != null && target != null && text.contains(target);
            }
            case NUMERIC_EQUALS -> {
                OptionalDouble actual = NbtValues.asNumber(value);
                OptionalDouble wanted = NbtValues.parseNumber(target);
                yield actual.isPresent() && wanted.isPresent() && actual.getAsDouble() == wanted.getAsDouble();
            }
        };
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public enum Mode implements Named {

        EQUALS("equals"),
        EXISTS("exists"),
        NOT_EQUALS("notEquals"),
        CONTAINS("contains"),
        NUMERIC_EQUALS("numericEquals");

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
            this.withProperty(NBT_KEY, "CustomTag");
            this.withProperty(NBT_VALUE, "Active");
            this.withProperty(MODE, "equals");
        }

        @Override
        public Condition make(JsonObject json) {
            return new SlotNbtCheckCondition(this,
                    ItemSlot.parse(this.getProperty(json, SLOT)),
                    this.getProperty(json, NBT_KEY),
                    this.getProperty(json, NBT_VALUE),
                    Named.byName(Mode.values(), this.getProperty(json, MODE)),
                    false);
        }

        @Override
        public String getDocumentationDescription() {
            return "Checks an NBT value of the item in the given slot.";
        }
    }

    public static class UuidSerializer extends ConditionSerializer {

        public UuidSerializer() {
            this.withProperty(SLOT, "mainhand");
            this.withProperty(NBT_KEY, "player_main");
            this.withProperty(NBT_VALUE, "Active");
            this.withProperty(MODE, "equals");
            this.withProperty(USE_PLAYER_UUID, "false");
        }

        @Override
        public Condition make(JsonObject json) {
            return new SlotNbtCheckCondition(this,
                    ItemSlot.parse(this.getProperty(json, SLOT)),
                    this.getProperty(json, NBT_KEY),
                    this.getProperty(json, NBT_VALUE),
                    Named.byName(Mode.values(), this.getProperty(json, MODE)),
                    "true".equals(this.getProperty(json, USE_PLAYER_UUID)));
        }

        @Override
        public String getDocumentationDescription() {
            return "Checks an NBT value of the item in the given slot, optionally against the player's UUID.";
        }
    }
}
