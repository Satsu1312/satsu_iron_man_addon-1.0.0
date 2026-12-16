package net.satsu.ironman.ability;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.ItemSlot;
import net.satsu.ironman.util.JsValues;
import net.satsu.ironman.util.NbtValues;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.OptionalDouble;

public class NbtModifierAbility extends ServerAbility {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot to check (mainhand, offhand, feet, legs, chest, head, curios:slot)");
    public static final PalladiumProperty<String> NBT_KEY = new StringProperty("nbtKey").configurable("The NBT key to modify");
    public static final PalladiumProperty<String> ADJUSTMENT_TYPE = new StringProperty("adjustment_type").configurable("add, subtract or set");
    public static final PalladiumProperty<Integer> ADJUSTMENT_AMOUNT = new IntegerProperty("adjustment_amount").configurable("Amount to adjust");

    public NbtModifierAbility() {
        super(Items.COMMAND_BLOCK);
        this.withProperty(SLOT, "mainhand");
        this.withProperty(NBT_KEY, "energy");
        this.withProperty(ADJUSTMENT_TYPE, "add");
        this.withProperty(ADJUSTMENT_AMOUNT, 1);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled) {
            return;
        }

        ItemSlot slot = ItemSlot.parse(entry.getProperty(SLOT));
        ItemStack stack = slot.get(entity);
        if (stack.isEmpty()) {
            return;
        }

        String key = entry.getProperty(NBT_KEY);
        double current = JsValues.toNumberOrZero(NbtValues.find(stack, key));
        OptionalDouble next = adjust(entry.getProperty(ADJUSTMENT_TYPE), current, entry.getProperty(ADJUSTMENT_AMOUNT));
        if (next.isEmpty() || next.getAsDouble() == current) {
            return;
        }

        ItemStack changed = stack.copy();
        changed.getOrCreateTag().putDouble(key, next.getAsDouble());
        slot.set(entity, changed);
    }

    @Override
    public String getDocumentationDescription() {
        return "Adds to, subtracts from or sets a numeric NBT value on the item in a slot every tick while enabled.";
    }
}
