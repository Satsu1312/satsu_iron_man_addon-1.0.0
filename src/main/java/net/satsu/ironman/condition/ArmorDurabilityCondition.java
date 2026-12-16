package net.satsu.ironman.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.satsu.ironman.util.Comparison;
import net.satsu.ironman.util.ItemSlot;
import net.satsu.ironman.util.Named;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.FloatProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class ArmorDurabilityCondition extends Condition {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot name: head, chest, legs, feet, or a curios slot name");
    public static final PalladiumProperty<Float> DIVIDER = new FloatProperty("divider").configurable("Division factor");
    public static final PalladiumProperty<String> OPERATION = new StringProperty("operation_type").configurable("Operators: >, >=, <, <=");

    private final ConditionSerializer serializer;
    private final ItemSlot slot;
    private final float divider;
    private final Comparison comparison;

    public ArmorDurabilityCondition(ConditionSerializer serializer, ItemSlot slot, float divider, Comparison comparison) {
        this.serializer = serializer;
        this.slot = slot;
        this.divider = divider;
        this.comparison = comparison;
    }

    @Override
    public boolean active(DataContext context) {
        LivingEntity entity = context.getLivingEntity();

        if (entity == null || this.divider <= 0F || this.comparison == null) {
            return false;
        }

        ItemStack stack = this.slot.get(entity);
        int maxDurability = stack.getMaxDamage();

        if (stack.isEmpty() || maxDurability <= 0) {
            return false;
        }

        int durabilityLeft = maxDurability - stack.getDamageValue();
        return this.comparison.test(durabilityLeft, maxDurability / this.divider);
    }

    @Override
    public ConditionSerializer getSerializer() {
        return this.serializer;
    }

    public static class Serializer extends ConditionSerializer {

        public Serializer() {
            this.withProperty(SLOT, "head");
            this.withProperty(DIVIDER, 1F);
            this.withProperty(OPERATION, ">=");
        }

        @Override
        public Condition make(JsonObject json) {
            return new ArmorDurabilityCondition(this,
                    ItemSlot.parse(this.getProperty(json, SLOT)),
                    this.getProperty(json, DIVIDER),
                    Named.byName(Comparison.values(), this.getProperty(json, OPERATION)));
        }

        @Override
        public String getDocumentationDescription() {
            return "Compares the remaining durability of the item in a slot against its max durability divided by a factor.";
        }
    }
}
