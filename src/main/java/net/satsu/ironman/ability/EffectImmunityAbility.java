package net.satsu.ironman.ability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class EffectImmunityAbility extends ServerAbility {

    public static final PalladiumProperty<String> EFFECT = new StringProperty("effect").configurable("The effect the entity is immune to");

    public EffectImmunityAbility() {
        super(Items.DIAMOND);
        this.withProperty(EFFECT, "minecraft:poison");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled) {
            return;
        }

        ResourceLocation id = id(entry.getProperty(EFFECT));
        MobEffect effect = id == null ? null : ForgeRegistries.MOB_EFFECTS.getValue(id);
        if (effect != null && entity.hasEffect(effect)) {
            entity.removeEffect(effect);
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Removes an effect from the entity every tick while enabled.";
    }
}
