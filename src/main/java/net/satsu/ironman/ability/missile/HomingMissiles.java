package net.satsu.ironman.ability.missile;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class HomingMissiles {

    private static final double RETARGET_RANGE = 20.0;
    private static final double DIRECT_HIT_RANGE = 2.5;
    private static final float DIRECT_DAMAGE = 0.1F;
    private static final Set<Block> PROTECTED_BLOCKS = Set.of(
            Blocks.BEDROCK, Blocks.BARRIER, Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK, Blocks.REPEATING_COMMAND_BLOCK,
            Blocks.STRUCTURE_BLOCK, Blocks.STRUCTURE_VOID, Blocks.LIGHT, Blocks.JIGSAW, Blocks.END_PORTAL,
            Blocks.END_PORTAL_FRAME, Blocks.END_GATEWAY, Blocks.NETHER_PORTAL
    );

    private static final List<Missile> MISSILES = new ArrayList<>();
    private static final Map<String, Optional<ParticleOptions>> PARTICLES = new HashMap<>();

    private HomingMissiles() {
    }

    public static void track(Missile missile) {
        MISSILES.add(missile);
    }

    public static List<Entity> findTargets(Player player, double range, int maxTargets) {
        double rangeSq = range * range;
        Vec3 origin = player.position();
        return player.level().getEntities(player, new AABB(origin, origin).inflate(range), entity -> isTarget(entity, player)).stream()
                .filter(entity -> entity.position().distanceToSqr(origin) <= rangeSq)
                .sorted(Comparator.comparingDouble(entity -> entity.position().distanceToSqr(origin)))
                .limit(maxTargets)
                .toList();
    }

    @Nullable
    public static ParticleOptions parseParticle(ServerLevel level, String particle) {
        if (particle == null || particle.isBlank()) {
            return null;
        }
        return PARTICLES.computeIfAbsent(particle, text -> {
            try {
                return Optional.of(ParticleArgument.readParticle(new StringReader(text), level.holderLookup(Registries.PARTICLE_TYPE)));
            } catch (CommandSyntaxException e) {
                return Optional.empty();
            }
        }).orElse(null);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || MISSILES.isEmpty()) {
            return;
        }
        Iterator<Missile> iterator = MISSILES.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().tick()) {
                iterator.remove();
            }
        }
    }

    private static boolean isTarget(@Nullable Entity entity, @Nullable Entity owner) {
        if (entity == null || entity == owner || !entity.isAlive()) {
            return false;
        }
        String type = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if (type.contains("item") || type.contains("experience_orb")) {
            return false;
        }
        return entity instanceof Player || !entity.getType().getCategory().isFriendly();
    }

    private static Vec3 center(Entity entity) {
        return new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ());
    }

    private static void hurt(Entity target, float amount) {
        target.invulnerableTime = 0;
        target.hurt(target.damageSources().generic(), amount);
        target.invulnerableTime = 0;
    }

    public record Settings(float speed, float turn, int launchTicks, int life, @Nullable ParticleOptions trail,
                           boolean realExplosion, float explosionStrength, boolean breaksBlocks) {
    }

    public static final class Missile {

        private final Entity entity;
        private final Entity owner;
        private final Settings settings;
        private Entity target;
        private Vec3 velocity;
        private Vec3 lastPosition;
        private int age;

        public Missile(Entity entity, Entity owner, Entity target, Vec3 velocity, Settings settings) {
            this.entity = entity;
            this.owner = owner;
            this.target = target;
            this.velocity = velocity;
            this.settings = settings;
            this.lastPosition = entity.position();
        }

        private boolean tick() {
            if (this.entity.isAlive()) {
                this.lastPosition = this.entity.position();
            }
            if (!this.entity.isAlive() || this.age >= this.settings.life) {
                this.detonate();
                return true;
            }

            this.age++;
            if (this.age >= this.settings.launchTicks && this.steer()) {
                this.detonate();
                return true;
            }

            this.entity.setDeltaMovement(this.velocity);
            this.entity.hurtMarked = true;
            this.spawnTrail();
            return false;
        }

        private boolean steer() {
            if (this.target == null || !this.target.isAlive()) {
                this.target = this.nearestTarget();
            }
            if (this.target == null) {
                return false;
            }

            Vec3 toTarget = center(this.target).subtract(this.entity.position());
            double lengthSq = toTarget.lengthSqr();
            double ownerDistanceSq = this.owner != null ? center(this.owner).distanceToSqr(this.entity.position()) : 999.0;

            if (lengthSq < 2.25 && (ownerDistanceSq > 4.0 || this.age > this.settings.launchTicks + 8)) {
                return true;
            }
            if (lengthSq > 1.0E-6) {
                Vec3 desired = toTarget.scale(this.settings.speed / Math.sqrt(lengthSq));
                this.velocity = this.velocity.add(desired.subtract(this.velocity).scale(this.settings.turn));
            }
            return false;
        }

        @Nullable
        private Entity nearestTarget() {
            Vec3 position = this.entity.position();
            Entity best = null;
            double bestDistanceSq = RETARGET_RANGE * RETARGET_RANGE;
            for (Entity candidate : this.entity.level().getEntities(this.entity, new AABB(position, position).inflate(RETARGET_RANGE))) {
                if (!isTarget(candidate, this.owner)) {
                    continue;
                }
                double distanceSq = candidate.position().distanceToSqr(position);
                if (distanceSq < bestDistanceSq) {
                    bestDistanceSq = distanceSq;
                    best = candidate;
                }
            }
            return best;
        }

        private void spawnTrail() {
            if (this.settings.trail == null || !(this.entity.level() instanceof ServerLevel level)) {
                return;
            }
            for (ServerPlayer player : level.players()) {
                level.sendParticles(player, this.settings.trail, true, this.entity.getX(), this.entity.getY(), this.entity.getZ(), 1, 0, 0, 0, 0);
            }
        }

        private void detonate() {
            Level level = this.entity.level();
            Vec3 at = this.lastPosition;
            float strength = this.settings.explosionStrength;

            for (Entity candidate : level.getEntities(this.entity, new AABB(at, at).inflate(DIRECT_HIT_RANGE))) {
                if (isTarget(candidate, this.owner) && center(candidate).distanceToSqr(at) <= DIRECT_HIT_RANGE * DIRECT_HIT_RANGE) {
                    hurt(candidate, DIRECT_DAMAGE);
                    break;
                }
            }

            if (this.settings.realExplosion && strength > 0) {
                double radius = Math.max(1.5, strength * 2.5);
                for (Entity candidate : level.getEntities(this.entity, new AABB(at, at).inflate(radius))) {
                    double distanceSq = center(candidate).distanceToSqr(at);
                    if (isTarget(candidate, this.owner) && distanceSq <= radius * radius) {
                        double falloff = 1.0 - Math.sqrt(distanceSq) / radius;
                        hurt(candidate, (float) Math.max(0.5, strength * 3.0 * falloff));
                    }
                }
            }

            if (this.settings.breaksBlocks && strength > 0) {
                destroyBlocks(level, at, Math.max(0.75, strength * 1.6));
            }

            if (this.entity.isAlive()) {
                this.entity.discard();
            }
        }
    }

    private static void destroyBlocks(Level level, Vec3 center, double radius) {
        int reach = Mth.ceil(radius);
        double radiusSq = radius * radius;
        BlockPos origin = BlockPos.containing(center);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = -reach; x <= reach; x++) {
            for (int y = -reach; y <= reach; y++) {
                for (int z = -reach; z <= reach; z++) {
                    if (x * x + y * y + z * z > radiusSq) {
                        continue;
                    }
                    pos.setWithOffset(origin, x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || PROTECTED_BLOCKS.contains(state.getBlock())) {
                        continue;
                    }
                    ItemStack drop = new ItemStack(state.getBlock());
                    if (!drop.isEmpty()) {
                        Block.popResourceFromFace(level, pos.immutable(), Direction.UP, drop);
                    }
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
    }
}
