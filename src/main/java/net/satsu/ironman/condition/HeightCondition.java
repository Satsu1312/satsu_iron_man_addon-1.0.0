package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;

public class HeightCondition extends Condition {

    public static final PalladiumProperty<Integer> MIN_HEIGHT = new IntegerProperty("min_height").configurable("Minimum allowed height");
    public static final PalladiumProperty<Integer> MAX_HEIGHT = new IntegerProperty("max_height").configurable("Maximum allowed height");

    private final ConditionSerializer serializer;
    private final int minHeight;
    private final int maxHeight;

    public HeightCondition(ConditionSerializer serializer, int minHeight, int maxHeight) {
        this.serializer = serializer;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();

        if (entity == null) {
            return false;
        }

        double y = entity.getY();
        return y >= this.minHeight && y <= this.maxHeight;
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(MIN_HEIGHT, -64);
            this.withProperty(MAX_HEIGHT, 320);
        }

        @Override
        public Condition make(JsonObject json) {
            return new HeightCondition(this, this.getProperty(json, MIN_HEIGHT), this.getProperty(json, MAX_HEIGHT));
        }

        @Override
        public String getDocumentationDescription() {
            return "Active while the entity is between the given heights.";
        }
    }
}
