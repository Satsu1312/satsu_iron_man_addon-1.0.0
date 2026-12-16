package net.satsu.ironman.effect;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.satsu.ironman.SatsuIronMan;
import net.threetag.palladium.power.SuperpowerUtil;

// Each effect only hands out its matching power under effect/; the power itself does the work
// and is responsible for removing itself.
public class PowerGrantingEffect extends MobEffect {

    private final ResourceLocation power;

    public PowerGrantingEffect(String id, int color) {
        super(MobEffectCategory.NEUTRAL, color);
        this.power = new ResourceLocation(SatsuIronMan.MOD_ID, "effect/" + id);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide) {
            SuperpowerUtil.addSuperpower(entity, this.power);
        }
    }
}
