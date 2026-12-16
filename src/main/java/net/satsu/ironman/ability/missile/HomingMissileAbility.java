package net.satsu.ironman.ability.missile;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.icon.ItemIcon;
import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.CompoundTagProperty;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.List;

public class HomingMissileAbility extends Ability {

    public static final PalladiumProperty<String> ENTITY_TYPE = new StringProperty("entity_type").configurable("The entity ID for the projectile");
    public static final PalladiumProperty<CompoundTag> ENTITY_DATA = new CompoundTagProperty("entity_data").configurable("NBT data for the projectile entity");
    public static final PalladiumProperty<Integer> MISSILES_COUNT = new IntegerProperty("missiles_count").configurable("Number of missiles fired per volley");
    public static final PalladiumProperty<Float> YAW_OFFSET = new FloatProperty("yaw_offset").configurable("Yaw offset for shoulder separation");
    public static final PalladiumProperty<Float> PITCH_OFFSET = new FloatProperty("pitch_offset").configurable("Pitch offset");
    public static final PalladiumProperty<Float> YAW_INACCURACY = new FloatProperty("yaw_inaccuracy").configurable("Yaw inaccuracy");
    public static final PalladiumProperty<Float> PITCH_INACCURACY = new FloatProperty("pitch_inaccuracy").configurable("Pitch inaccuracy");
    public static final PalladiumProperty<String> TRAIL_PARTICLE = new StringProperty("trail_particle").configurable("The particle to show along the missile path");
    public static final PalladiumProperty<Float> RANGE = new FloatProperty("range").configurable("Target search range");
    public static final PalladiumProperty<Integer> MAX_TARGETS = new IntegerProperty("max_targets").configurable("Max targets to split missiles across");
    public static final PalladiumProperty<Float> SPEED = new FloatProperty("speed").configurable("Speed of the missile");
    public static final PalladiumProperty<Float> TURN = new FloatProperty("turn").configurable("Steering turn rate");
    public static final PalladiumProperty<Integer> LAUNCH_TICKS = new IntegerProperty("launch_ticks").configurable("Ticks flying upward before homing");
    public static final PalladiumProperty<Integer> LIFE = new IntegerProperty("life").configurable("Max lifetime ticks");
    public static final PalladiumProperty<Boolean> REAL_EXPLOSION = new BooleanProperty("real_explosion").configurable("Enable area blast damage on detonation");
    public static final PalladiumProperty<Float> EXPLOSION_STRENGTH = new FloatProperty("explosion_strength").configurable("Blast radius and power");
    public static final PalladiumProperty<Boolean> EXPLOSION_BREAKS_BLOCKS = new BooleanProperty("explosion_breaks_blocks").configurable("Destroy blocks within blast area when enabled");

    public HomingMissileAbility() {
        this.withProperty(ICON, new ItemIcon(Items.FIREWORK_ROCKET));
        this.withProperty(ENTITY_TYPE, "minecraft:snowball");
        this.withProperty(ENTITY_DATA, null);
        this.withProperty(MISSILES_COUNT, 24);
        this.withProperty(YAW_OFFSET, 0.0F);
        this.withProperty(PITCH_OFFSET, -5.0F);
        this.withProperty(YAW_INACCURACY, 4.0F);
        this.withProperty(PITCH_INACCURACY, 4.0F);
        this.withProperty(TRAIL_PARTICLE, "minecraft:flame");
        this.withProperty(RANGE, 40.0F);
        this.withProperty(MAX_TARGETS, 10);
        this.withProperty(SPEED, 2.75F);
        this.withProperty(TURN, 0.3F);
        this.withProperty(LAUNCH_TICKS, 8);
        this.withProperty(LIFE, 140);
        this.withProperty(REAL_EXPLOSION, true);
        this.withProperty(EXPLOSION_STRENGTH, 0.85F);
        this.withProperty(EXPLOSION_BREAKS_BLOCKS, true);
    }

    @Override
    public void tick(LivingEntity entity, AbilityInstance entry, IPowerHolder holder, boolean enabled) {
        if (!enabled || !(entity instanceof Player player) || !(player.level() instanceof ServerLevel level)) {
            return;
        }

        List<Entity> targets = HomingMissiles.findTargets(player, entry.getProperty(RANGE), entry.getProperty(MAX_TARGETS));
        if (targets.isEmpty()) {
            return;
        }

        var type = EntityType.byString(entry.getProperty(ENTITY_TYPE));
        if (type.isEmpty()) {
            return;
        }

        var settings = new HomingMissiles.Settings(
                entry.getProperty(SPEED),
                entry.getProperty(TURN),
                entry.getProperty(LAUNCH_TICKS),
                entry.getProperty(LIFE),
                HomingMissiles.parseParticle(level, entry.getProperty(TRAIL_PARTICLE)),
                entry.getProperty(REAL_EXPLOSION),
                entry.getProperty(EXPLOSION_STRENGTH),
                entry.getProperty(EXPLOSION_BREAKS_BLOCKS)
        );

        CompoundTag data = entry.getProperty(ENTITY_DATA);
        RandomSource random = player.getRandom();
        int count = entry.getProperty(MISSILES_COUNT);
        float yawOffset = entry.getProperty(YAW_OFFSET);
        float yawInaccuracy = entry.getProperty(YAW_INACCURACY);
        float pitchInaccuracy = entry.getProperty(PITCH_INACCURACY);

        for (int i = 0; i < count; i++) {
            Entity missile = createMissile(level, type.get(), data);
            if (missile == null) {
                continue;
            }

            float side = i % 2 == 0 ? yawOffset : -yawOffset;
            float yaw = -(player.getYRot() + side + spread(random, yawInaccuracy)) * Mth.DEG_TO_RAD;
            float pitch = -(player.getXRot() + entry.getProperty(PITCH_OFFSET) + spread(random, pitchInaccuracy)) * Mth.DEG_TO_RAD;

            missile.setPos(
                    player.getX() + Mth.cos(pitch) * Mth.sin(yaw),
                    player.getY() + player.getEyeHeight() * 0.85 + Mth.sin(pitch),
                    player.getZ() + Mth.cos(pitch) * Mth.cos(yaw)
            );

            Vec3 velocity = new Vec3((random.nextDouble() - 0.5) * 0.8, 0.5 + random.nextDouble() * 0.3, (random.nextDouble() - 0.5) * 0.8);
            missile.setDeltaMovement(velocity);
            if (missile instanceof Projectile projectile) {
                projectile.setOwner(player);
            }

            if (level.addFreshEntity(missile)) {
                HomingMissiles.track(new HomingMissiles.Missile(missile, player, targets.get(i % targets.size()), velocity, settings));
            }
        }
    }

    private static Entity createMissile(ServerLevel level, EntityType<?> type, CompoundTag data) {
        CompoundTag tag = data != null ? data.copy() : defaultData();
        tag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
        return EntityType.create(tag, level).orElse(null);
    }

    private static CompoundTag defaultData() {
        CompoundTag item = new CompoundTag();
        item.putString("id", "satsu_iron_man_addon:homing_micro_missile");
        item.putByte("Count", (byte) 1);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("NoGravity", true);
        tag.put("Item", item);
        return tag;
    }

    private static float spread(RandomSource random, float amount) {
        return random.nextFloat() * 2.0F * amount - amount;
    }

    @Override
    public String getDocumentationDescription() {
        return "Fires configurable homing micro-missiles from shoulder offsets.";
    }
}
