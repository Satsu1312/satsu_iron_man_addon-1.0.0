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

public class ItemRepairerAbility extends ServerAbility {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot to check (mainhand, offhand, feet, legs, chest, head, curios:slot)");
    public static final PalladiumProperty<Integer> REPAIR_AMOUNT = new IntegerProperty("repair_amount").configurable("Durability restored per tick (negative values damage the item)");

    public ItemRepairerAbility() {
        super(Items.ANVIL);
        this.withProperty(SLOT, "mainhand");
        this.withProperty(REPAIR_AMOUNT, 1);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        int repair = entry.getProperty(REPAIR_AMOUNT);
        if (!enabled || repair == 0) {
            return;
        }

        ItemSlot slot = ItemSlot.parse(entry.getProperty(SLOT));
        ItemStack stack = slot.get(entity);
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return;
        }

        double damage = JsValues.toNumberOrZero(NbtValues.find(stack, ItemStack.TAG_DAMAGE));
        int max = stack.getMaxDamage();
        if ((repair > 0 && damage <= 0) || (repair < 0 && damage >= max)) {
            return;
        }

        double newDamage = damage - repair;
        if (newDamage >= max) {
            slot.set(entity, ItemStack.EMPTY);
            return;
        }

        ItemStack changed = stack.copy();
        if (newDamage <= 0) {
            changed.getOrCreateTag().remove(ItemStack.TAG_DAMAGE);
        } else {
            changed.setDamageValue((int) newDamage);
        }
        slot.set(entity, changed);
    }

    @Override
    public String getDocumentationDescription() {
        return "Repairs or damages the item in a slot every tick while enabled.";
    }
}
