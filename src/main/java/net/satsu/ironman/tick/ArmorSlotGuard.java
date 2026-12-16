package net.satsu.ironman.tick;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.satsu.ironman.SatsuIronMan;

public final class ArmorSlotGuard {

    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ResourceLocation MARK_01_CHEST = new ResourceLocation(SatsuIronMan.MOD_ID, "marks/mark_01/mark_01_chest");

    private static final TagKey<Item> SUIT_ARMOR = tag(SatsuIronMan.MOD_ID, "armors/main");
    private static final TagKey<Item> HULKBUSTER_ARMOR = tag(SatsuIronMan.MOD_ID, "armors/iron_man/hulkbusters/main");
    private static final TagKey<Item> CURIOS_ARMOR = tag("curios", "armor");
    private static final TagKey<Item> CURIOS_CURIO = tag("curios", "curio");

    private ArmorSlotGuard() {
    }

    // Suit pieces belong in Curios slots; anything that lands in a vanilla armor slot goes back
    // to the inventory.
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }

        Player player = event.player;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && belongsInCurios(stack)) {
                player.setItemSlot(slot, ItemStack.EMPTY);
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARMOR_EQUIP_GENERIC, player.getSoundSource(), 1.0F, 1.0F);
            }
        }
    }

    private static boolean belongsInCurios(ItemStack stack) {
        if (!stack.is(SUIT_ARMOR) && !stack.is(HULKBUSTER_ARMOR)) {
            return false;
        }

        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id.equals(MARK_01_CHEST)) {
            return false;
        }

        String name = id.toString();
        return stack.is(CURIOS_ARMOR) || stack.is(CURIOS_CURIO) || name.contains("bracelet") || name.contains("mark");
    }

    private static TagKey<Item> tag(String namespace, String path) {
        return ItemTags.create(new ResourceLocation(namespace, path));
    }
}
