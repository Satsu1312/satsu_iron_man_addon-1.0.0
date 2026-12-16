package net.satsu.ironman.tick;

import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

// Replaces the tick function that ran "kill @e[tag=sentinel_kill]" every tick. Sentinels are
// always armor stands or wolves, so checking the tag on living entities as they tick is enough.
public final class SentinelCleanup {

    private static final String KILL_TAG = "sentinel_kill";

    private SentinelCleanup() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        var entity = event.getEntity();
        if (!entity.level().isClientSide && entity.isAlive() && entity.getTags().contains(KILL_TAG)) {
            entity.kill();
        }
    }
}
