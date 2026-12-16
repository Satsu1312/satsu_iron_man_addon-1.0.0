package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.LivingEntity;
import net.satsu.ironman.input.SuitKey;
import net.satsu.ironman.input.SuitKeyState;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;
import org.jetbrains.annotations.Nullable;

public class PersistentBooleanCondition extends Condition {

    public static final PalladiumProperty<String> DATA = new StringProperty("data").configurable("The persistent data boolean to check");
    public static final PalladiumProperty<Boolean> VALUE = new BooleanProperty("value").configurable("The value required for a true result");

    private final ConditionSerializer serializer;
    private final String dataKey;
    @Nullable
    private final SuitKey suitKey;
    private final boolean value;

    public PersistentBooleanCondition(ConditionSerializer serializer, String dataKey, boolean value) {
        this.serializer = serializer;
        this.dataKey = dataKey;
        this.suitKey = SuitKey.byDataKey(dataKey).orElse(null);
        this.value = value;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();
        if (entity == null) {
            return false;
        }
        boolean current = this.suitKey != null
                ? SuitKeyState.isActive(entity, this.suitKey)
                : entity.getPersistentData().getBoolean(this.dataKey);
        return current == this.value;
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer(String defaultData) {
            this.withProperty(DATA, defaultData);
            this.withProperty(VALUE, true);
        }

        @Override
        public Condition make(JsonObject json) {
            return new PersistentBooleanCondition(this, this.getProperty(json, DATA), this.getProperty(json, VALUE));
        }

        @Override
        public String getDocumentationDescription() {
            return "Checks a boolean stored in the entity's persistent data. Suit key flags are read from the key state directly.";
        }
    }
}
