package net.satsu.ironman.ability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.satsu.ironman.util.PropertyAccess;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.CompoundTagProperty;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class ProjectileWithOffsetAbility extends ServerAbility {

    public static final PalladiumProperty<String> ENTITY_TYPE = new StringProperty("entity_type").configurable("The entity ID of the projectile");
    public static final PalladiumProperty<CompoundTag> ENTITY_DATA = new CompoundTagProperty("entity_data").configurable("NBT data for the projectile entity");
    public static final PalladiumProperty<Float> YAW_OFFSET = new FloatProperty("yawOffset").configurable("Added to the user's yaw to move where the projectile starts");
    public static final PalladiumProperty<Float> PITCH_OFFSET = new FloatProperty("pitchOffset").configurable("Added to the user's pitch to move where the projectile starts");
    public static final PalladiumProperty<Float> YAW_INACCURACY = new FloatProperty("yaw_inaccuracy").configurable("Largest random change to the yaw");
    public static final PalladiumProperty<Float> PITCH_INACCURACY = new FloatProperty("pitch_inaccuracy").configurable("Largest random change to the pitch");
    public static final PalladiumProperty<Float> YAW_OVERRIDE = new FloatProperty("yaw_override").configurable("Fixed yaw used instead of the calculated one, or null");
    public static final PalladiumProperty<Float> PITCH_OVERRIDE = new FloatProperty("pitch_override").configurable("Fixed pitch used instead of the calculated one, or null");
    public static final PalladiumProperty<Integer> COUNT = new IntegerProperty("count").configurable("Projectiles fired each tick");
    public static final PalladiumProperty<Float> VELOCITY = new FloatProperty("velocity").configurable("The velocity of the projectile");
    public static final PalladiumProperty<Boolean> ALIGN_VELOCITY = new BooleanProperty("align_velocity_with_calculated_rotation").configurable("Fire along the offset rotation instead of where the user looks");
    public static final PalladiumProperty<String> SOURCE_PROPERTY = new StringProperty("source_property").configurable("Property read from the user");
    public static final PalladiumProperty<String> PROJECTILE_PROPERTY = new StringProperty("projectile_property").configurable("Property written onto the projectile");
    public static final PalladiumProperty<String> SOURCE_PROPERTY_2 = new StringProperty("source_property_2").configurable("Second property read from the user");
    public static final PalladiumProperty<String> PROJECTILE_PROPERTY_2 = new StringProperty("projectile_property_2").configurable("Second property written onto the projectile");

    public ProjectileWithOffsetAbility() {
        super(Items.EGG);
        this.withProperty(ENTITY_TYPE, "minecraft:snowball");
        this.withProperty(ENTITY_DATA, null);
        this.withProperty(YAW_OFFSET, 0.0F);
        this.withProperty(PITCH_OFFSET, 0.0F);
        this.withProperty(YAW_INACCURACY, 0.0F);
        this.withProperty(PITCH_INACCURACY, 0.0F);
        this.withProperty(YAW_OVERRIDE, null);
        this.withProperty(PITCH_OVERRIDE, null);
        this.withProperty(COUNT, 1);
        this.withProperty(VELOCITY, 5.0F);
        this.withProperty(ALIGN_VELOCITY, false);
        this.withProperty(SOURCE_PROPERTY, "");
        this.withProperty(PROJECTILE_PROPERTY, "");
        this.withProperty(SOURCE_PROPERTY_2, "");
        this.withProperty(PROJECTILE_PROPERTY_2, "");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        ResourceLocation typeId = id(entry.getProperty(ENTITY_TYPE));
        EntityType<?> type = enabled && typeId != null ? ForgeRegistries.ENTITY_TYPES.getValue(typeId) : null;
        if (type == null) {
            return;
        }

        for (int i = 0; i < entry.getProperty(COUNT); i++) {
            Entity projectile = type.create(entity.level());
            if (projectile != null) {
                this.fire(entity, projectile, entry);
            }
        }
    }

    private void fire(LivingEntity entity, Entity projectile, AbilityInstance entry) {
        CompoundTag data = entry.getProperty(ENTITY_DATA);
        if (data != null) {
            CompoundTag merged = projectile.saveWithoutId(new CompoundTag());
            merged.merge(data);
            projectile.load(merged);
        }

        RandomSource random = entity.getRandom();
        Float yawOverride = entry.getProperty(YAW_OVERRIDE);
        Float pitchOverride = entry.getProperty(PITCH_OVERRIDE);
        double yaw = yawOverride != null ? Math.toRadians(yawOverride)
                : -Math.toRadians(entity.getYRot() + entry.getProperty(YAW_OFFSET) + spread(random, entry.getProperty(YAW_INACCURACY)));
        double pitch = pitchOverride != null ? Math.toRadians(pitchOverride)
                : -Math.toRadians(entity.getXRot() + entry.getProperty(PITCH_OFFSET) + spread(random, entry.getProperty(PITCH_INACCURACY)));

        projectile.setPos(
                entity.getX() + Math.cos(pitch) * Math.sin(yaw),
                entity.getY() + entity.getEyeHeight() + Math.sin(pitch),
                entity.getZ() + Math.cos(pitch) * Math.cos(yaw));

        Vec3 direction = entry.getProperty(ALIGN_VELOCITY)
                ? Vec3.directionFromRotation((float) Math.toDegrees(-pitch), (float) Math.toDegrees(-yaw))
                : entity.getLookAngle();
        projectile.setDeltaMovement(direction.scale(entry.getProperty(VELOCITY)).add(entity.getDeltaMovement()));

        if (projectile instanceof Projectile owned) {
            owned.setOwner(entity);
        }
        entity.level().addFreshEntity(projectile);

        copyProperty(entity, projectile, entry.getProperty(SOURCE_PROPERTY), entry.getProperty(PROJECTILE_PROPERTY));
        copyProperty(entity, projectile, entry.getProperty(SOURCE_PROPERTY_2), entry.getProperty(PROJECTILE_PROPERTY_2));
    }

    private static double spread(RandomSource random, float inaccuracy) {
        return (random.nextDouble() * 2 - 1) * inaccuracy;
    }

    private static void copyProperty(Entity source, Entity target, String from, String to) {
        if (from == null || from.isEmpty() || to == null || to.isEmpty()) {
            return;
        }
        Object value = PropertyAccess.get(source, from);
        if (value != null) {
            PropertyAccess.set(target, to, value);
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Fires projectiles from an offset around the user, still aimed where the user is looking.";
    }
}
