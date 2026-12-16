package net.satsu.ironman.ability;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.satsu.ironman.util.CommandRunner;
import net.satsu.ironman.util.LookTrace;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class EntityDamageAbility extends ServerAbility {

    public static final PalladiumProperty<Float> DAMAGE = new FloatProperty("damage").configurable("The amount of damage the ability does");
    public static final PalladiumProperty<String> DAMAGE_TYPE = new StringProperty("damage_type").configurable("The type of damage that is done");
    public static final PalladiumProperty<String> EFFECT = new StringProperty("effect").configurable("Effect given to the target, or null");
    public static final PalladiumProperty<Float> FIRE_SECONDS = new FloatProperty("fire_seconds").configurable("How many seconds the target is set on fire");
    public static final PalladiumProperty<Integer> POTION_SECONDS = new IntegerProperty("potion_seconds").configurable("How many seconds the effect lasts");
    public static final PalladiumProperty<Integer> POTION_AMPLIFIER = new IntegerProperty("potion_amplifier").configurable("Effect level");
    public static final PalladiumProperty<Boolean> HIDE_PARTICLES = new BooleanProperty("hide_particles").configurable("Hides the effect particles");
    public static final PalladiumProperty<Float> RANGE = new FloatProperty("range").configurable("The range of the ability");
    public static final PalladiumProperty<String> AT = new StringProperty("at").configurable("Position the damage comes from (by and from are ignored unless this is null)");
    public static final PalladiumProperty<String> BY = new StringProperty("by").configurable("Entity doing the damage");
    public static final PalladiumProperty<String> FROM = new StringProperty("from").configurable("Entity the damage is from");
    public static final PalladiumProperty<String> COMMAND_AS_ENTITY = new StringProperty("command_as_entity").configurable("Command run as the target, or null");
    public static final PalladiumProperty<String> EXCLUDED_TAG = new StringProperty("excluded_tag").configurable("Targets with this tag are skipped");

    private static final String NONE = "null";
    private static final String SELF = "@s";

    public EntityDamageAbility() {
        super(Items.IRON_SWORD);
        this.withProperty(DAMAGE, 0.0F);
        this.withProperty(DAMAGE_TYPE, "minecraft:player_attack");
        this.withProperty(EFFECT, NONE);
        this.withProperty(FIRE_SECONDS, 0.0F);
        this.withProperty(POTION_SECONDS, 0);
        this.withProperty(POTION_AMPLIFIER, 0);
        this.withProperty(HIDE_PARTICLES, false);
        this.withProperty(RANGE, 0.0F);
        this.withProperty(AT, NONE);
        this.withProperty(BY, SELF);
        this.withProperty(FROM, SELF);
        this.withProperty(COMMAND_AS_ENTITY, NONE);
        this.withProperty(EXCLUDED_TAG, "damage_excluded_tag");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled) {
            return;
        }

        Entity target = LookTrace.of(entity, entry.getProperty(RANGE)).entity();
        if (target == null || target.getTags().contains(entry.getProperty(EXCLUDED_TAG))) {
            return;
        }

        String command = entry.getProperty(COMMAND_AS_ENTITY);
        if (isSet(command)) {
            CommandRunner.runAs(entity, "execute as " + target.getStringUUID() + " at " + target.getStringUUID() + " run " + command);
        }

        this.damage(entity, target, entry);

        float fire = entry.getProperty(FIRE_SECONDS);
        if (fire > 0) {
            target.setSecondsOnFire((int) fire);
        }

        ResourceLocation effectId = isSet(entry.getProperty(EFFECT)) ? id(entry.getProperty(EFFECT)) : null;
        MobEffect effect = effectId == null ? null : ForgeRegistries.MOB_EFFECTS.getValue(effectId);
        int seconds = entry.getProperty(POTION_SECONDS);
        if (effect != null && seconds > 0 && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(effect, seconds * 20, entry.getProperty(POTION_AMPLIFIER), false, !entry.getProperty(HIDE_PARTICLES)));
        }
    }

    private void damage(LivingEntity entity, Entity target, AbilityInstance entry) {
        float amount = entry.getProperty(DAMAGE);
        String type = entry.getProperty(DAMAGE_TYPE);
        String at = entry.getProperty(AT);
        String by = entry.getProperty(BY);
        String from = entry.getProperty(FROM);

        if (isSet(at) || !SELF.equals(by) || !SELF.equals(from)) {
            String source = isSet(at) ? "at " + at : "by " + by + " from " + from;
            CommandRunner.runAs(entity, "damage " + target.getStringUUID() + " " + amount + " " + type + " " + source);
            return;
        }

        ResourceLocation typeId = id(type);
        var damageType = typeId == null ? null : entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolder(ResourceKey.<DamageType>create(Registries.DAMAGE_TYPE, typeId)).orElse(null);
        if (damageType != null) {
            target.hurt(new DamageSource(damageType, entity, entity), amount);
        }
    }

    private static boolean isSet(String value) {
        return value != null && !value.isEmpty() && !NONE.equals(value);
    }

    @Override
    public String getDocumentationDescription() {
        return "Damages the entity the user is looking at, optionally setting it on fire or giving it an effect.";
    }
}
