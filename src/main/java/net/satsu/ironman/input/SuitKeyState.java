package net.satsu.ironman.input;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;

public final class SuitKeyState {

    private static final Map<Player, EnumSet<SuitKey>> ACTIVE = new WeakHashMap<>();

    private SuitKeyState() {
    }

    public static void handle(Player player, SuitKey key, boolean pressed) {
        switch (key.mode()) {
            case PULSE -> active(player).add(key);
            case HOLD -> {
                if (pressed) {
                    active(player).add(key);
                } else {
                    active(player).remove(key);
                }
            }
            case TOGGLE -> {
                var data = player.getPersistentData();
                data.putBoolean(key.dataKey(), !data.getBoolean(key.dataKey()));
            }
        }
    }

    public static boolean isActive(Entity entity, SuitKey key) {
        if (key.mode() == SuitKey.Mode.TOGGLE) {
            return entity.getPersistentData().getBoolean(key.dataKey());
        }
        if (!(entity instanceof Player player)) {
            return false;
        }
        EnumSet<SuitKey> keys = ACTIVE.get(player);
        return keys != null && keys.contains(key);
    }

    // A press stays visible for the whole server tick after it arrives, the same window the old
    // KubeJS flags had before ServerEvents.tick reset them.
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        for (EnumSet<SuitKey> keys : ACTIVE.values()) {
            keys.removeIf(key -> key.mode() == SuitKey.Mode.PULSE);
        }
    }

    private static EnumSet<SuitKey> active(Player player) {
        return ACTIVE.computeIfAbsent(player, p -> EnumSet.noneOf(SuitKey.class));
    }
}
