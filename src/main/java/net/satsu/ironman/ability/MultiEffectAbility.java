package net.satsu.ironman.ability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringArrayProperty;
import net.threetag.palladium.util.property.StringProperty;
import org.jetbrains.annotations.Nullable;

public class MultiEffectAbility extends ServerAbility {

    public static final PalladiumProperty<String[]> EFFECTS = new StringArrayProperty("effects").configurable("List of effect IDs");
    public static final PalladiumProperty<String[]> AMPLIFIERS = new StringArrayProperty("amplifiers").configurable("List of amplifiers (0 = level I)");
    public static final PalladiumProperty<String[]> SHOW_PARTICLES = new StringArrayProperty("show_particles").configurable("true or false for each effect");
    public static final PalladiumProperty<String> DUMMY = new StringProperty("dummy").configurable("Does nothing, only keeps the property order");

    public MultiEffectAbility() {
        super(Items.POTION);
        this.withProperty(EFFECTS, new String[0]);
        this.withProperty(AMPLIFIERS, new String[0]);
        this.withProperty(SHOW_PARTICLES, new String[0]);
        this.withProperty(DUMMY, "0");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity instanceof Player) || entity.tickCount % 20 != 0) {
            return;
        }

        String[] effects = entry.getProperty(EFFECTS);
        String[] amplifiers = entry.getProperty(AMPLIFIERS);
        String[] particles = entry.getProperty(SHOW_PARTICLES);
        if (effects.length != amplifiers.length) {
            return;
        }

        for (int i = 0; i < effects.length; i++) {
            MobEffect effect = effect(effects[i]);
            if (effect != null) {
                boolean visible = i < particles.length && "true".equals(particles[i]);
                entity.addEffect(new MobEffectInstance(effect, 40, amplifier(amplifiers[i]), false, visible));
            }
        }
    }

    @Override
    protected void onLastTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!(entity instanceof Player)) {
            return;
        }

        for (String id : entry.getProperty(EFFECTS)) {
            MobEffect effect = effect(id);
            if (effect != null) {
                entity.removeEffect(effect);
            }
        }
    }

    @Nullable
    private static MobEffect effect(String id) {
        ResourceLocation location = id(id);
        return location == null ? null : ForgeRegistries.MOB_EFFECTS.getValue(location);
    }

    private static int amplifier(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Keeps several effects on the player while enabled.";
    }
}
