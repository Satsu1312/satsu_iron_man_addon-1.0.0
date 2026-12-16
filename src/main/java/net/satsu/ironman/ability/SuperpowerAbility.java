package net.satsu.ironman.ability;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.threetag.palladium.power.SuperpowerUtil;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class SuperpowerAbility extends ServerAbility {

    public static final PalladiumProperty<String> POWER = new StringProperty("power").configurable("Power ID");
    public static final PalladiumProperty<String> CAPACITY = new StringProperty("capacity").configurable("set, add or remove");

    public SuperpowerAbility() {
        super(Items.BREAD);
        this.withProperty(POWER, "test:example_power");
        this.withProperty(CAPACITY, "add");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        ResourceLocation power = id(entry.getProperty(POWER));
        if (!enabled || power == null) {
            return;
        }

        switch (entry.getProperty(CAPACITY)) {
            case "add" -> SuperpowerUtil.addSuperpower(entity, power);
            case "remove" -> SuperpowerUtil.removeSuperpower(entity, power);
            case "set" -> SuperpowerUtil.setSuperpower(entity, power);
            default -> {
            }
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Adds, removes or sets a power every tick while enabled.";
    }
}
