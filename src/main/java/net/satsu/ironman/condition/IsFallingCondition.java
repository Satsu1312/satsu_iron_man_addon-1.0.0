package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.LivingEntity;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;

public class IsFallingCondition extends Condition {

    public static final PalladiumProperty<Integer> DISTANCE = new IntegerProperty("distance").configurable("Distance in blocks the entity has to be falling");

    private final ConditionSerializer serializer;
    private final int distance;

    public IsFallingCondition(ConditionSerializer serializer, int distance) {
        this.serializer = serializer;
        this.distance = distance;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();
        return entity != null && entity.fallDistance > this.distance;
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(DISTANCE, 1);
        }

        @Override
        public Condition make(JsonObject json) {
            return new IsFallingCondition(this, this.getProperty(json, DISTANCE));
        }

        @Override
        public String getDocumentationDescription() {
            return "Active while the entity has fallen more than the given distance.";
        }
    }
}
