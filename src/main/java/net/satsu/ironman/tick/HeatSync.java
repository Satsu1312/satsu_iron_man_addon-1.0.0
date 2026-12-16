package net.satsu.ironman.tick;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.satsu.ironman.SatsuProperties;
import net.threetag.palladium.util.property.PalladiumProperty;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.Optional;

public final class HeatSync {

    private static final int INTERVAL = 10;

    private HeatSync() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide || player.tickCount % INTERVAL != 0) {
            return;
        }

        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            lastTagged(inventory.getStacksHandler("tecnology_armor")).ifPresent(tag -> {
                update(player, SatsuProperties.SATSU_IRON_MAN_ADDON_HEAT_REPULSOR_RIGHT, tag.getFloat("right_repulsor_heat"));
                update(player, SatsuProperties.SATSU_IRON_MAN_ADDON_HEAT_REPULSOR_LEFT, tag.getFloat("left_repulsor_heat"));
                update(player, SatsuProperties.SATSU_IRON_MAN_ADDON_BODY_HEAT, tag.getFloat("body_heat"));
            });
            lastTagged(inventory.getStacksHandler("hands")).ifPresent(tag ->
                    update(player, SatsuProperties.SATSU_IRON_MAN_ADDON_HEAT_REPULSOR_WATCH, tag.getFloat("repulsor_heat")));
        });
    }

    private static Optional<CompoundTag> lastTagged(Optional<ICurioStacksHandler> handler) {
        return handler.map(h -> {
            var stacks = h.getStacks();
            for (int i = stacks.getSlots() - 1; i >= 0; i--) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (stack.hasTag()) {
                    return stack.getTag();
                }
            }
            return null;
        });
    }

    private static void update(Player player, PalladiumProperty<Integer> property, float heat) {
        int value = (int) heat;
        if (property.get(player) != value) {
            property.set(player, value);
        }
    }
}
