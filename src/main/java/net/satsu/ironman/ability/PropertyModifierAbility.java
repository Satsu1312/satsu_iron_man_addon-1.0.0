package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.JsValues;
import net.satsu.ironman.util.PropertyAccess;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.OptionalDouble;

public class PropertyModifierAbility extends ServerAbility {

    public static final PalladiumProperty<String> PROPERTY_NAME = new StringProperty("property_name").configurable("Name of the property to modify");
    public static final PalladiumProperty<String> ADJUSTMENT_TYPE = new StringProperty("adjustment_type").configurable("add, subtract or set");
    public static final PalladiumProperty<Integer> ADJUSTMENT_AMOUNT = new IntegerProperty("adjustment_amount").configurable("Amount to adjust");

    public PropertyModifierAbility() {
        super(Items.COMMAND_BLOCK);
        this.withProperty(PROPERTY_NAME, "example_property");
        this.withProperty(ADJUSTMENT_TYPE, "add");
        this.withProperty(ADJUSTMENT_AMOUNT, 1);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity instanceof Player)) {
            return;
        }

        String name = entry.getProperty(PROPERTY_NAME);
        OptionalDouble current = JsValues.toNumber(PropertyAccess.get(entity, name));
        if (current.isEmpty()) {
            return;
        }

        adjust(entry.getProperty(ADJUSTMENT_TYPE), current.getAsDouble(), entry.getProperty(ADJUSTMENT_AMOUNT))
                .ifPresent(value -> PropertyAccess.set(entity, name, value));
    }

    @Override
    public String getDocumentationDescription() {
        return "Adds to, subtracts from or sets a numeric property every tick while enabled.";
    }
}
