package net.satsu.ironman.util;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Locale;
import java.util.Optional;

public sealed interface ItemSlot {

    String CURIOS_PREFIX = "curios:";

    ItemStack get(LivingEntity entity);

    void set(LivingEntity entity, ItemStack stack);

    static ItemSlot parse(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);

        if (normalized.startsWith(CURIOS_PREFIX)) {
            return new Curio(normalized.substring(CURIOS_PREFIX.length()));
        }

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getName().equals(normalized)) {
                return new Equipment(slot);
            }
        }

        return new Curio(normalized);
    }

    record Equipment(EquipmentSlot slot) implements ItemSlot {

        @Override
        public ItemStack get(LivingEntity entity) {
            return entity.getItemBySlot(this.slot);
        }

        @Override
        public void set(LivingEntity entity, ItemStack stack) {
            if (entity instanceof Player player && this.slot.getType() == EquipmentSlot.Type.ARMOR) {
                player.getInventory().armor.set(this.slot.getIndex(), stack);
            } else {
                entity.setItemSlot(this.slot, stack);
            }
        }
    }

    record Curio(String identifier) implements ItemSlot {

        @Override
        public ItemStack get(LivingEntity entity) {
            return this.stacks(entity)
                    .filter(stacks -> stacks.getSlots() > 0)
                    .map(stacks -> stacks.getStackInSlot(0))
                    .orElse(ItemStack.EMPTY);
        }

        @Override
        public void set(LivingEntity entity, ItemStack stack) {
            this.stacks(entity)
                    .filter(stacks -> stacks.getSlots() > 0)
                    .ifPresent(stacks -> stacks.setStackInSlot(0, stack));
        }

        public Optional<IItemHandlerModifiable> stacks(LivingEntity entity) {
            return CuriosApi.getCuriosInventory(entity).resolve()
                    .flatMap(inventory -> inventory.getStacksHandler(this.identifier))
                    .map(handler -> handler.getStacks());
        }
    }
}
