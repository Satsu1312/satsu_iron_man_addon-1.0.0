package net.satsu.ironman.ability;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ParticleDomeAbility extends ServerAbility {

    public static final PalladiumProperty<Boolean> PARTICLES = new BooleanProperty("particles").configurable("Spawn particles");
    public static final PalladiumProperty<String> PARTICLE_TYPE = new StringProperty("particletype").configurable("Particle, written like in the /particle command");
    public static final PalladiumProperty<Boolean> RANDOM = new BooleanProperty("random").configurable("Spread the particles over the whole sphere instead of a ring");
    public static final PalladiumProperty<Integer> PARTICLE_COUNT = new IntegerProperty("particle_count").configurable("Number of particles to spawn");
    public static final PalladiumProperty<Float> RADIUS = new FloatProperty("radius").configurable("Radius of the particle sphere");
    public static final PalladiumProperty<Float> HEIGHT_CENTER = new FloatProperty("height_center").configurable("Height of the center");
    public static final PalladiumProperty<Boolean> STILL = new BooleanProperty("still").configurable("Apply slowness while active");

    private static final Map<String, Optional<ParticleOptions>> PARSED = new HashMap<>();

    public ParticleDomeAbility() {
        super(Items.SHIELD);
        this.withProperty(PARTICLES, true);
        this.withProperty(PARTICLE_TYPE, "dust 0 0 0 1");
        this.withProperty(RANDOM, true);
        this.withProperty(PARTICLE_COUNT, 20);
        this.withProperty(RADIUS, 1.05F);
        this.withProperty(HEIGHT_CENTER, 1.1F);
        this.withProperty(STILL, true);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity.level() instanceof ServerLevel level)) {
            return;
        }

        if (entry.getProperty(STILL)) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 10, false, false));
        }

        ParticleOptions particle = entry.getProperty(PARTICLES) ? parse(level, entry.getProperty(PARTICLE_TYPE)) : null;
        if (particle == null) {
            return;
        }

        double radius = entry.getProperty(RADIUS);
        int count = entry.getProperty(PARTICLE_COUNT) == 0 ? 20 : entry.getProperty(PARTICLE_COUNT);
        boolean sphere = entry.getProperty(RANDOM);
        double height = sphere || entry.getProperty(HEIGHT_CENTER) != 0 ? entry.getProperty(HEIGHT_CENTER) : 1.1;
        RandomSource random = entity.getRandom();

        for (int i = 0; i < count; i++) {
            double x;
            double y;
            double z;
            if (sphere) {
                double theta = Math.acos(2 * random.nextDouble() - 1);
                double phi = 2 * Math.PI * random.nextDouble();
                x = radius * Math.sin(theta) * Math.cos(phi);
                y = radius * Math.sin(theta) * Math.sin(phi);
                z = radius * Math.cos(theta);
            } else {
                double theta = (double) i / count * 2 * Math.PI;
                x = radius * Math.cos(theta);
                y = 0;
                z = radius * Math.sin(theta);
            }
            for (ServerPlayer player : level.players()) {
                level.sendParticles(player, particle, true, entity.getX() + x, entity.getY() + y + height, entity.getZ() + z, 1, 0, 0, 0, 0);
            }
        }
    }

    @Override
    protected void onLastTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (entry.getProperty(STILL)) {
            entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
    }

    private static ParticleOptions parse(ServerLevel level, String text) {
        return PARSED.computeIfAbsent(text, key -> {
            try {
                return Optional.of(ParticleArgument.readParticle(new StringReader(key), level.registryAccess().lookupOrThrow(Registries.PARTICLE_TYPE)));
            } catch (CommandSyntaxException e) {
                return Optional.empty();
            }
        }).orElse(null);
    }

    @Override
    public String getDocumentationDescription() {
        return "Draws a sphere or ring of particles around the user and can keep them still.";
    }
}
