package net.satsu.ironman.ability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.ItemSlot;
import net.satsu.ironman.util.JsValues;
import net.satsu.ironman.util.NbtValues;
import net.satsu.ironman.util.PropertyAccess;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalDouble;

public class ItemNbtPropertySyncAbility extends ServerAbility {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot to sync (mainhand, offhand, feet, legs, chest, head, curios:slot)");
    public static final PalladiumProperty<String> NBT_KEY = new StringProperty("nbtKey").configurable("The NBT key to sync");
    public static final PalladiumProperty<String> PROPERTY_KEY = new StringProperty("propertyKey").configurable("The Palladium property to sync");
    public static final PalladiumProperty<String> SYNC_MODE = new StringProperty("syncMode").configurable("Which side wins: property, nbt or mixed (the lower number)");

    public ItemNbtPropertySyncAbility() {
        super(Items.DIAMOND);
        this.withProperty(SLOT, "mainhand");
        this.withProperty(NBT_KEY, "energy");
        this.withProperty(PROPERTY_KEY, "satsu_iron_man_addon_mod.property");
        this.withProperty(SYNC_MODE, "property");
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

        String nbtKey = entry.getProperty(NBT_KEY);
        String propertyKey = entry.getProperty(PROPERTY_KEY);
        Object fromNbt = numberIfPossible(JsValues.fromTag(NbtValues.find(stack, nbtKey)));
        Object fromProperty = numberIfPossible(PropertyAccess.get(entity, propertyKey));
        Object value = switch (entry.getProperty(SYNC_MODE)) {
            case "property" -> fromProperty;
            case "nbt" -> fromNbt;
            case "mixed" -> fromNbt instanceof Double a && fromProperty instanceof Double b ? Math.min(a, b) : fromNbt != null ? fromNbt : fromProperty;
            default -> null;
        };
        if (value == null) {
            return;
        }

        OptionalDouble target = JsValues.toNumber(value);
        OptionalDouble stored = JsValues.toNumber(NbtValues.find(stack, nbtKey));
        OptionalDouble property = JsValues.toNumber(PropertyAccess.get(entity, propertyKey));
        if (target.isPresent() && same(stored, target) && same(property, target)) {
            return;
        }

        PropertyAccess.set(entity, propertyKey, value);
        ItemStack changed = stack.copy();
        CompoundTag tag = changed.getOrCreateTag();
        if (value instanceof Double number) {
            tag.putDouble(nbtKey, number);
        } else {
            tag.putString(nbtKey, value.toString());
        }
        if (!ItemStack.isSameItemSameTags(stack, changed)) {
            slot.set(entity, changed);
        }
    }

    @Nullable
    private static Object numberIfPossible(@Nullable Object value) {
        if (value == null) {
            return null;
        }
        OptionalDouble number = JsValues.toNumber(value);
        return number.isPresent() ? (Object) number.getAsDouble() : value;
    }

    private static boolean same(OptionalDouble a, OptionalDouble b) {
        return a.isPresent() && b.isPresent() && a.getAsDouble() == b.getAsDouble();
    }

    @Override
    public String getDocumentationDescription() {
        return "Keeps an item NBT value and a property in sync while enabled.";
    }
}
