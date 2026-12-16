package net.satsu.ironman.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

public enum MineMode {
    NONE,
    SILK_TOUCH,
    FORTUNE;

    private static final ItemSlot.Curio SUIT = new ItemSlot.Curio("tecnology_armor");

    public static MineMode of(LivingEntity entity) {
        MineMode mode = NONE;
        var stacks = SUIT.stacks(entity).orElse(null);
        if (stacks == null) {
            return mode;
        }

        for (int i = 0; i < stacks.getSlots(); i++) {
            CompoundTag tag = stacks.getStackInSlot(i).getTag();
            if (tag == null) {
                continue;
            }
            String enabled = tag.getString("enabled_mine");
            if (!enabled.equals("true") && !enabled.equals("1")) {
                continue;
            }
            switch (tag.getString("mine_mode")) {
                case "silk_touch" -> mode = SILK_TOUCH;
                case "fortune" -> mode = FORTUNE;
                default -> {
                }
            }
        }
        return mode;
    }

    public ItemStack tool() {
        ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
        switch (this) {
            case SILK_TOUCH -> tool.enchant(Enchantments.SILK_TOUCH, 1);
            case FORTUNE -> tool.enchant(Enchantments.BLOCK_FORTUNE, 3);
            default -> {
            }
        }
        return tool;
    }
}
