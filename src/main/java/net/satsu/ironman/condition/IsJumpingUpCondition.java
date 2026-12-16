package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.player.Player;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;

public class IsJumpingUpCondition extends Condition {

    private static final double MIN_VERTICAL_SPEED = 0.01D;

    private final ConditionSerializer serializer;

    public IsJumpingUpCondition(ConditionSerializer serializer) {
        this.serializer = serializer;
    }

    @Override
    public boolean active(DataContext context) {
        return context.getLivingEntity() instanceof Player player && player.getDeltaMovement().y > MIN_VERTICAL_SPEED;
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        @Override
        public Condition make(JsonObject json) {
            return new IsJumpingUpCondition(this);
        }

        @Override
        public String getDocumentationDescription() {
            return "Active while the player is moving upwards.";
        }
    }
}
