package net.satsu.ironman.client.hud;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

final class SpeedTracker {

    private static final int TICKS_PER_SECOND = 20;

    private static Vec3 last;
    private static double metersPerSecond;

    private SpeedTracker() {
    }

    static void tick(Player player) {
        if (player == null) {
            last = null;
            metersPerSecond = 0;
            return;
        }

        Vec3 now = player.position();
        if (last != null) {
            metersPerSecond = now.distanceTo(last) * TICKS_PER_SECOND;
        }
        last = now;
    }

    static double metersPerSecond() {
        return metersPerSecond;
    }
}
