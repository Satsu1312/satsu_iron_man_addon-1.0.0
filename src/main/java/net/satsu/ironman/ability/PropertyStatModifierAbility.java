package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.JsValues;
import net.satsu.ironman.util.PropertyAccess;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.OptionalDouble;

public class PropertyStatModifierAbility extends ServerAbility {

    public static final PalladiumProperty<String> PROPERTY_VALUE = new StringProperty("property_value").configurable("Name of the Palladium property to use for value");
    public static final PalladiumProperty<String> DIVISION_AMOUNT = new StringProperty("Division_Amount").configurable("The amount the property value will be divided by");
    public static final PalladiumProperty<String> ATTRIBUTE_TYPE = new StringProperty("Attribute_Type").configurable("The attribute that will be used");
    public static final PalladiumProperty<String> UUID = new StringProperty("UUID").configurable("The UUID used for the attribute");
    public static final PalladiumProperty<String> ATTRIBUTE_MOD = new StringProperty("Attribute_Mod").configurable("addition, multiply_total or multiply_base");

    public PropertyStatModifierAbility() {
        super(Items.IRON_INGOT);
        this.withProperty(PROPERTY_VALUE, "Palladium.Property");
        this.withProperty(DIVISION_AMOUNT, "1");
        this.withProperty(ATTRIBUTE_TYPE, "palladium:levitation_speed");
        this.withProperty(UUID, "cc154bdc-21f8-11ee-be56-0242ac120002");
        this.withProperty(ATTRIBUTE_MOD, "addition");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity instanceof Player)) {
            return;
        }

        Object value = PropertyAccess.get(entity, entry.getProperty(PROPERTY_VALUE));
        AttributeModifier.Operation operation = AttributeModifiers.operation(entry.getProperty(ATTRIBUTE_MOD));
        OptionalDouble number = JsValues.toNumber(value);
        OptionalDouble division = JsValues.parse(entry.getProperty(DIVISION_AMOUNT));
        if (value == null || operation == null || number.isEmpty() || division.isEmpty()) {
            return;
        }

        double amount = number.getAsDouble() / division.getAsDouble();
        if (Double.isFinite(amount)) {
            AttributeModifiers.apply(entity, entry.getProperty(ATTRIBUTE_TYPE), entry.getProperty(UUID), amount, operation);
        }
    }

    @Override
    protected void onLastTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (enabled && PropertyAccess.get(entity, entry.getProperty(PROPERTY_VALUE)) != null) {
            AttributeModifiers.remove(entity, entry.getProperty(ATTRIBUTE_TYPE), entry.getProperty(UUID));
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Applies an attribute modifier whose amount is a property divided by a number.";
    }
}
