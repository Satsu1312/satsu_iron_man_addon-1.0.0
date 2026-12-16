package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.player.Player;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;

import java.util.Locale;

public class LookingCondition extends Condition {

    public static final PalladiumProperty<Integer> RANGE = new IntegerProperty("range").configurable("Max angle for the looking range");

    private final ConditionSerializer serializer;
    private final Direction direction;
    private final int range;

    public LookingCondition(ConditionSerializer serializer, Direction direction, int range) {
        this.serializer = serializer;
        this.direction = direction;
        this.range = range;
    }

    @Override
    public boolean active(DataContext context) {
        if (!(context.getLivingEntity() instanceof Player player)) {
            return false;
        }

        return switch (this.direction) {
            case DOWN -> player.getXRot() >= this.range;
            case UP -> player.getXRot() <= -this.range;
            case RIGHT -> player.getYRot() >= this.range;
            case LEFT -> player.getYRot() <= -this.range;
        };
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public enum Direction {
        DOWN, UP, RIGHT, LEFT
    }

    public static class Serializer extends ConditionSerializer {

        private final Direction direction;

        public Serializer(Direction direction) {
            this.direction = direction;
            this.withProperty(RANGE, 90);
        }

        @Override
        public Condition make(JsonObject json) {
            return new LookingCondition(this, this.direction, this.getProperty(json, RANGE));
        }

        @Override
        public String getDocumentationDescription() {
            return "Active while the player looks " + this.direction.name().toLowerCase(Locale.ROOT) + " past the given angle.";
        }
    }
}
