package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringArrayProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.UUID;

public class MultiAttributeModifierAbility extends ServerAbility {

    public static final PalladiumProperty<String[]> ATTRIBUTES = new StringArrayProperty("attributes").configurable("List of attribute IDs");
    public static final PalladiumProperty<String[]> AMOUNTS = new StringArrayProperty("amounts").configurable("List of values");
    public static final PalladiumProperty<String[]> OPERATIONS = new StringArrayProperty("operations").configurable("List of operations");
    public static final PalladiumProperty<String[]> UUIDS = new StringArrayProperty("uuids").configurable("List of UUIDs");
    public static final PalladiumProperty<String> DUMMY = new StringProperty("dummy").configurable("Does nothing, only keeps the property order");

    public MultiAttributeModifierAbility() {
        super(Items.GOLDEN_APPLE);
        this.withProperty(ATTRIBUTES, new String[0]);
        this.withProperty(AMOUNTS, new String[0]);
        this.withProperty(OPERATIONS, new String[0]);
        this.withProperty(UUIDS, new String[0]);
        this.withProperty(DUMMY, "0");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled || !(entity instanceof Player)) {
            return;
        }

        String[] attributes = entry.getProperty(ATTRIBUTES);
        String[] amounts = entry.getProperty(AMOUNTS);
        String[] operations = entry.getProperty(OPERATIONS);
        String[] uuids = entry.getProperty(UUIDS);
        if (attributes.length != amounts.length || attributes.length != operations.length || attributes.length != uuids.length) {
            return;
        }

        for (int i = 0; i < attributes.length; i++) {
            AttributeModifier.Operation operation = AttributeModifiers.operation(operations[i]);
            String identifier = identifier(uuids[i]);
            if (operation == null || identifier == null) {
                continue;
            }
            try {
                AttributeModifiers.apply(entity, attributes[i], identifier, Double.parseDouble(amounts[i].trim()), operation);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    @Override
    protected void onLastTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!(entity instanceof Player)) {
            return;
        }

        String[] attributes = entry.getProperty(ATTRIBUTES);
        String[] uuids = entry.getProperty(UUIDS);
        for (int i = 0; i < attributes.length && i < uuids.length; i++) {
            String identifier = identifier(uuids[i]);
            if (identifier != null) {
                AttributeModifiers.remove(entity, attributes[i], identifier);
            }
        }
    }

    private static String identifier(String uuid) {
        try {
            return UUID.fromString(uuid.trim()).toString();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Applies several attribute modifiers while enabled.";
    }
}
