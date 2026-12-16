package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.player.Player;
import net.satsu.ironman.combat.CombatTracker;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;

public class IsHurtCondition extends Condition {

    public static final PalladiumProperty<Integer> MIN_DAMAGE = new IntegerProperty("min_damage").configurable("The minimum damage that needs to be taken to activate the ability");

    private final ConditionSerializer serializer;
    private final int minDamage;

    public IsHurtCondition(ConditionSerializer serializer, int minDamage) {
        this.serializer = serializer;
        this.minDamage = minDamage;
    }

    @Override
    public boolean active(DataContext context) {
        if (!(context.getLivingEntity() instanceof Player player)) {
            return false;
        }

        float damage = CombatTracker.lastDamage(player);
        return damage > 0F && damage >= this.minDamage;
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(MIN_DAMAGE, 1);
        }

        @Override
        public Condition make(JsonObject json) {
            return new IsHurtCondition(this, this.getProperty(json, MIN_DAMAGE));
        }

        @Override
        public String getDocumentationDescription() {
            return "Active for one tick after the player takes at least the given damage.";
        }
    }
}
