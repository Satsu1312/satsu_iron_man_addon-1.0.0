package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;

public class TeleportAbility extends ServerAbility {

    public static final PalladiumProperty<Integer> MAX_DISTANCE = new IntegerProperty("max_distance").configurable("Distance the player is moved forward");

    public TeleportAbility() {
        super(Items.ENDER_PEARL);
        this.withProperty(MAX_DISTANCE, 10);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity instanceof Player)) {
            return;
        }

        Vec3 target = entity.position().add(entity.getLookAngle().scale(entry.getProperty(MAX_DISTANCE)));
        if (!entity.isFallFlying()) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, 0, 1));
            entity.setOnGround(true);
        }
        entity.teleportTo(target.x, target.y, target.z);
    }

    @Override
    public String getDocumentationDescription() {
        return "Moves the player forward along where they are looking, like tp ^ ^ ^distance.";
    }
}
