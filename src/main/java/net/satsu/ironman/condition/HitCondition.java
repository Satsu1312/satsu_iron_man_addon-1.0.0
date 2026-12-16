package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.player.Player;
import net.satsu.ironman.combat.CombatTracker;
import net.satsu.ironman.util.Named;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class HitCondition extends Condition {

    public static final PalladiumProperty<String> MODE = new StringProperty("mode").configurable("Mode: 'block' (block hits), 'entity' (entity hits), or 'both' (block or entity hits)");

    private final ConditionSerializer serializer;
    private final Mode mode;

    public HitCondition(ConditionSerializer serializer, Mode mode) {
        this.serializer = serializer;
        this.mode = mode;
    }

    @Override
    public boolean active(DataContext context) {
        if (this.mode == null || !(context.getLivingEntity() instanceof Player player)) {
            return false;
        }

        CombatTracker.HitType hit = CombatTracker.lastHit(player);

        if (hit == null) {
            return false;
        }

        return switch (this.mode) {
            case ENTITY -> hit == CombatTracker.HitType.ENTITY;
            case BLOCK -> hit == CombatTracker.HitType.BLOCK;
            case BOTH -> true;
        };
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public enum Mode implements Named {

        ENTITY("entity"),
        BLOCK("block"),
        BOTH("both");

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
            this.withProperty(MODE, "both");
        }

        @Override
        public Condition make(JsonObject json) {
            return new HitCondition(this, Named.byName(Mode.values(), this.getProperty(json, MODE)));
        }

        @Override
        public String getDocumentationDescription() {
            return "Active for one tick after the player hits an entity or a block.";
        }
    }
}
