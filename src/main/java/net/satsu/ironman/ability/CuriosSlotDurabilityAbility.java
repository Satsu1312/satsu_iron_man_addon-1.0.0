package net.satsu.ironman.ability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;
import net.satsu.ironman.util.ItemSlot;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringArrayProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.Arrays;
import java.util.List;

// The watched slots live in the player's persistent data, under the same key the old script used,
// so the hurt event can find them without walking every power.
public class CuriosSlotDurabilityAbility extends ServerAbility {

    public static final PalladiumProperty<String> CURIOS_SLOT = new StringProperty("curios_slot").configurable("Curios slot ID to watch");
    public static final PalladiumProperty<String[]> ITEMS = new StringArrayProperty("items").configurable("Item IDs that lose durability, or empty for every damageable item");
    public static final PalladiumProperty<Integer> DURABILITY_LOSS = new IntegerProperty("durability_loss").configurable("Durability removed each time the player is hurt");

    private static final String ROOT = "satsu_iron_man_addon:curios_slot_durability";

    public CuriosSlotDurabilityAbility() {
        super(Items.SHIELD);
        this.withProperty(CURIOS_SLOT, "ring");
        this.withProperty(ITEMS, new String[0]);
        this.withProperty(DURABILITY_LOSS, 1);
    }

    @Override
    protected void onTick(LivingEntity entity, AbilityInstance entry, boolean enabled) {
        if (!(entity instanceof Player)) {
            return;
        }

        CompoundTag data = entity.getPersistentData();
        String slot = entry.getProperty(CURIOS_SLOT);
        if (!enabled) {
            if (data.contains(ROOT)) {
                CompoundTag root = data.getCompound(ROOT);
                root.remove(slot);
                if (root.isEmpty()) {
                    data.remove(ROOT);
                }
            }
            return;
        }

        CompoundTag watched = new CompoundTag();
        int loss = entry.getProperty(DURABILITY_LOSS);
        watched.putInt("loss", loss == 0 ? 1 : loss);
        watched.putString("items", String.join(",", entry.getProperty(ITEMS)));
        CompoundTag root = data.getCompound(ROOT);
        root.put(slot, watched);
        data.put(ROOT, root);

        new ItemSlot.Curio(slot).stacks(entity).ifPresent(stacks -> {
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.isEmpty() && stack.getMaxDamage() > 0 && stack.getDamageValue() >= stack.getMaxDamage()) {
                    stacks.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        });
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player) || !player.getPersistentData().contains(ROOT)) {
            return;
        }

        CompoundTag root = player.getPersistentData().getCompound(ROOT);
        for (String slot : root.getAllKeys()) {
            CompoundTag watched = root.getCompound(slot);
            int loss = watched.getInt("loss") == 0 ? 1 : watched.getInt("loss");
            String items = watched.getString("items");
            List<String> allowed = items.isEmpty() ? List.of() : Arrays.stream(items.split(",")).filter(id -> !id.isEmpty()).toList();
            new ItemSlot.Curio(slot).stacks(player).ifPresent(stacks -> damage(stacks, loss, allowed));
        }
    }

    private static void damage(IItemHandlerModifiable stacks, int loss, List<String> allowed) {
        for (int i = 0; i < stacks.getSlots(); i++) {
            ItemStack stack = stacks.getStackInSlot(i);
            if (stack.isEmpty() || stack.getMaxDamage() <= 0) {
                continue;
            }
            if (!allowed.isEmpty() && !allowed.contains(String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem())))) {
                continue;
            }
            stack.setDamageValue(Math.min(stack.getDamageValue() + loss, stack.getMaxDamage()));
        }
    }

    @Override
    public String getDocumentationDescription() {
        return "Items in a Curios slot lose durability when the player is hurt, like armor.";
    }
}
