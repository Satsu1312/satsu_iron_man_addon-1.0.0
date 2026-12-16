package net.satsu.ironman.ability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.threetag.palladium.power.SuperpowerUtil;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class AddPowerPerTickAbility extends ServerAbility {

    public static final PalladiumProperty<String> POWER = new StringProperty("power").configurable("Power added when the ability turns on and removed when it turns off");

    public AddPowerPerTickAbility() {
        super(Items.BREAD);
        this.withProperty(POWER, "palladium");
    }

    @Override
    protected void onFirstTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        ResourceLocation power = id(entry.getProperty(POWER));
        if (enabled && power != null) {
            SuperpowerUtil.addSuperpower(entity, power);
        }
    }

    @Override
    protected void onLastTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        ResourceLocation power = id(entry.getProperty(POWER));
        if (enabled && power != null) {
            SuperpowerUtil.removeSuperpower(entity, power);
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Adds a power while the ability is enabled and removes it afterwards.";
    }
}
