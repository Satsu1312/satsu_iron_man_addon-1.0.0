package net.satsu.ironman.ability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.satsu.ironman.util.ItemSlot;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

public class CurseOfBindingAbility extends ServerAbility {

    public static final PalladiumProperty<String> SLOT = new StringProperty("slot").configurable("Slot to check (mainhand, offhand, feet, legs, chest, head, curios:slot)");

    private static final String ENCHANTMENTS = "Enchantments";
    private static final String BINDING_CURSE = "minecraft:binding_curse";

    public CurseOfBindingAbility() {
        super(Items.ENCHANTED_BOOK);
        this.withProperty(SLOT, "chest");
    }

    @Override
    protected void onFirstTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!enabled) {
            return;
        }

        ItemSlot slot = ItemSlot.parse(entry.getProperty(SLOT));
        ItemStack stack = slot.get(entity);
        if (stack.isEmpty() || hasBinding(stack.getTag())) {
            return;
        }

        ItemStack changed = stack.copy();
        CompoundTag tag = changed.getOrCreateTag();
        ListTag enchantments = tag.getList(ENCHANTMENTS, Tag.TAG_COMPOUND);
        CompoundTag binding = new CompoundTag();
        binding.putString("id", BINDING_CURSE);
        binding.putShort("lvl", (short) 1);
        enchantments.add(binding);
        tag.put(ENCHANTMENTS, enchantments);
        slot.set(entity, changed);
    }

    @Override
    protected void onLastTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        ItemSlot slot = ItemSlot.parse(entry.getProperty(SLOT));
        ItemStack stack = slot.get(entity);
        if (stack.isEmpty() || !hasBinding(stack.getTag())) {
            return;
        }

        ItemStack changed = stack.copy();
        CompoundTag tag = changed.getOrCreateTag();
        ListTag enchantments = tag.getList(ENCHANTMENTS, Tag.TAG_COMPOUND);
        enchantments.removeIf(enchantment -> BINDING_CURSE.equals(((CompoundTag) enchantment).getString("id")));
        if (enchantments.isEmpty()) {
            tag.remove(ENCHANTMENTS);
        }
        slot.set(entity, changed);
    }

    private static boolean hasBinding(CompoundTag tag) {
        if (tag == null) {
            return false;
        }
        ListTag enchantments = tag.getList(ENCHANTMENTS, Tag.TAG_COMPOUND);
        for (int i = 0; i < enchantments.size(); i++) {
            if (BINDING_CURSE.equals(enchantments.getCompound(i).getString("id"))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getDocumentationDescription() {
        return "Puts Curse of Binding on the item in a slot while enabled and takes it off afterwards.";
    }
}
