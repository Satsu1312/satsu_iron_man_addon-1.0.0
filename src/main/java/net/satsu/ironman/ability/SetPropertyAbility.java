package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.PropertyAccess;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class SetPropertyAbility<T> extends ServerAbility {

    public static final PalladiumProperty<String> NAME = new StringProperty("name").configurable("Name of the property to set");

    private final PalladiumProperty<T> value;

    public SetPropertyAbility(PalladiumProperty<T> value, T defaultValue) {
        super(Items.BREAD);
        this.value = value;
        this.withProperty(NAME, "satsu_nano_weapons");
        this.withProperty(value, defaultValue);
    }

    @Override
    protected void onFirstTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        T newValue = entry.getProperty(this.value);
        if (enabled && newValue != null) {
            PropertyAccess.set(entity, entry.getProperty(NAME), newValue);
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Sets a property once when the ability turns on.";
    }
}
