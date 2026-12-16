package net.satsu.ironman.combat;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

// Hits are recorded as pending and only become visible at the start of the next player tick.
// Palladium checks conditions during that tick, so every ability sees the same hit exactly once,
// no matter whether the damage happened before or after the player ticked.
public final class CombatTracker {

    private static final Map<Player, State> STATES = new WeakHashMap<>();

    private CombatTracker() {
    }

    public static float lastDamage(Player player) {
        State state = player.level().isClientSide ? null : STATES.get(player);
        return state == null ? 0F : state.damage;
    }

    @Nullable
    public static HitType lastHit(Player player) {
        State state = player.level().isClientSide ? null : STATES.get(player);
        return state == null ? null : state.hit;
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        if (event.getEntity() instanceof Player victim) {
            state(victim).pendingDamage = event.getAmount();
        }

        if (event.getSource().getDirectEntity() instanceof Player attacker) {
            state(attacker).pendingHit = HitType.ENTITY;
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!event.getLevel().isClientSide) {
            state(event.getEntity()).pendingHit = HitType.BLOCK;
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && !event.player.level().isClientSide) {
            State state = STATES.get(event.player);

            if (state != null) {
                state.promote();
            }
        }
    }

    private static State state(Player player) {
        return STATES.computeIfAbsent(player, p -> new State());
    }

    public enum HitType {
        ENTITY, BLOCK
    }

    private static final class State {

        private float pendingDamage;
        private float damage;
        @Nullable
        private HitType pendingHit;
        @Nullable
        private HitType hit;

        private void promote() {
            this.damage = this.pendingDamage;
            this.hit = this.pendingHit;
            this.pendingDamage = 0F;
            this.pendingHit = null;
        }
    }
}
