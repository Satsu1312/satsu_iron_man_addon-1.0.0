package net.satsu.ironman.ability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.ItemSlot;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class ItemNbtModifierAbility extends ServerAbility {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot to check (mainhand, offhand, feet, legs, chest, head, curios:slot)");
    public static final PalladiumProperty<String> NBT_KEY = new StringProperty("nbtKey").configurable("The NBT key to modify");
    public static final PalladiumProperty<String> NBT_VALUE = new StringProperty("nbtValue").configurable("The value to set for the NBT key, or \"remove\"");

    public ItemNbtModifierAbility() {
        super(Items.DIAMOND);
        this.withProperty(SLOT, "mainhand");
        this.withProperty(NBT_KEY, "CustomTag");
        this.withProperty(NBT_VALUE, "Active");
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (enabled) {
            writeString(entity, ItemSlot.parse(entry.getProperty(SLOT)), entry.getProperty(NBT_KEY), entry.getProperty(NBT_VALUE));
        }
    }

    static void writeString(LivingEntity entity, ItemSlot slot, String key, String value) {
        ItemStack stack = slot.get(entity);
        if (stack.isEmpty()) {
            return;
        }

        CompoundTag tag = stack.getTag();
        boolean present = tag != null && tag.contains(key);
        if ("remove".equals(value)) {
            if (!present) {
                return;
            }
            ItemStack changed = stack.copy();
            changed.getOrCreateTag().remove(key);
            slot.set(entity, changed);
            return;
        }

        if (present && tag.get(key) instanceof StringTag current && current.getAsString().equals(value)) {
            return;
        }

        ItemStack changed = stack.copy();
        changed.getOrCreateTag().putString(key, value);
        slot.set(entity, changed);
    }

    @Override
    public String getDocumentationDescription() {
        return "Writes or removes a text NBT value on the item in a slot while enabled.";
    }
}
