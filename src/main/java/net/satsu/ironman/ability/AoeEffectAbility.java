package net.satsu.ironman.ability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.DoubleProperty;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class AoeEffectAbility extends ServerAbility {

    public static final PalladiumProperty<String> EFFECT = new StringProperty("effect").configurable("Effect ID, for example minecraft:slowness");
    public static final PalladiumProperty<Integer> AMPLIFIER = new IntegerProperty("amplifier").configurable("Effect level (0 = level I)");
    public static final PalladiumProperty<Double> RANGE = new DoubleProperty("range").configurable("Radius of the area in blocks");
    public static final PalladiumProperty<Integer> DURATION = new IntegerProperty("duration").configurable("Effect duration in ticks");
    public static final PalladiumProperty<Boolean> SHOW_PARTICLES = new BooleanProperty("show_particles").configurable("Shows the potion particles");

    public AoeEffectAbility() {
        super(Items.POTION);
        this.withProperty(EFFECT, "minecraft:slowness");
        this.withProperty(AMPLIFIER, 0);
        this.withProperty(RANGE, 10.0);
        this.withProperty(DURATION, 40);
        this.withProperty(SHOW_PARTICLES, true);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || entity.tickCount % 20 != 0) {
            return;
        }

        ResourceLocation id = id(entry.getProperty(EFFECT));
        MobEffect effect = id == null ? null : ForgeRegistries.MOB_EFFECTS.getValue(id);
        if (effect == null) {
            return;
        }

        double range = entry.getProperty(RANGE) == 0 ? 5.0 : entry.getProperty(RANGE);
        int duration = entry.getProperty(DURATION) == 0 ? 40 : entry.getProperty(DURATION);
        int amplifier = entry.getProperty(AMPLIFIER);
        boolean particles = entry.getProperty(SHOW_PARTICLES);
        for (LivingEntity target : entity.level().getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(range), target -> target != entity)) {
            target.addEffect(new MobEffectInstance(effect, duration, amplifier, false, particles));
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Gives an effect to every nearby living entity except the user, once a second.";
    }
}
