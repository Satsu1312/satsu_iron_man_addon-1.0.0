package net.satsu.ironman.ability;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.icon.ItemIcon;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.StringProperty;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public class TargetLockAbility extends Ability {

    public static final PalladiumProperty<Integer> RANGE = new IntegerProperty("range").configurable("search range for target");
    public static final PalladiumProperty<String> MODE = new StringProperty("mode").configurable("raytrace / nearest / random");

    private static final Set<EntityType<?>> IGNORED = Set.of(EntityType.ITEM, EntityType.ITEM_FRAME, EntityType.GLOW_ITEM_FRAME,
            EntityType.ARROW, EntityType.SPECTRAL_ARROW, EntityType.TRIDENT);
    private static final Map<Player, UUID> LOCKED = new WeakHashMap<>();

    public TargetLockAbility() {
        this.withProperty(ICON, new ItemIcon(Items.ENDER_EYE));
        this.withProperty(RANGE, 16);
        this.withProperty(MODE, "raytrace");
    }

    // The camera is turned on the client only, for the local player, which is where the old script ran too.
    @Override
    public void tick(LivingEntity entity, AbilityInstance entry, IPowerHolder holder, boolean enabled) {
        if (!entity.level().isClientSide || !(entity instanceof Player player) || !player.isLocalPlayer()) {
            return;
        }

        if (!enabled) {
            LOCKED.remove(player);
            return;
        }

        Entity target = LOCKED.containsKey(player) ? findLocked(player, LOCKED.get(player)) : pickTarget(player, entry);
        if (target == null || !target.isAlive()) {
            LOCKED.remove(player);
            return;
        }
        LOCKED.put(player, target.getUUID());

        double dx = target.getX() - player.getX();
        double dy = target.getY() + target.getBbHeight() * 0.5 - player.getEyeY();
        double dz = target.getZ() - player.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance == 0) {
            return;
        }

        player.setYRot((float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG));
        player.setXRot((float) (Math.asin(-dy / distance) * Mth.RAD_TO_DEG));
    }

    private static Entity findLocked(Player player, UUID uuid) {
        for (Entity entity : player.level().getEntities(player, player.getBoundingBox().inflate(256))) {
            if (entity.getUUID().equals(uuid)) {
                return entity;
            }
        }
        return null;
    }

    private static Entity pickTarget(Player player, AbilityInstance entry) {
        int range = entry.getProperty(RANGE);
        return switch (entry.getProperty(MODE)) {
            case "nearest" -> candidates(player, range).stream()
                    .min((a, b) -> Double.compare(a.distanceToSqr(player), b.distanceToSqr(player)))
                    .orElse(null);
            case "random" -> {
                List<Entity> candidates = candidates(player, range);
                yield candidates.isEmpty() ? null : candidates.get(player.getRandom().nextInt(candidates.size()));
            }
            case "raytrace" -> rayTrace(player, range);
            default -> null;
        };
    }

    private static Entity rayTrace(Player player, int range) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1F).scale(range));

        HitResult block = player.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) {
            end = block.getLocation();
        }

        AABB area = player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end, area, e -> !e.isSpectator() && e.isPickable());
        return hit != null ? hit.getEntity() : null;
    }

    private static List<Entity> candidates(Player player, int range) {
        double rangeSqr = (double) range * range;
        return player.level().getEntities(player, player.getBoundingBox().inflate(range), entity -> {
            if (!entity.isAlive() || IGNORED.contains(entity.getType()) || entity.distanceToSqr(player) > rangeSqr) {
                return false;
            }
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
            return !id.contains("fireball") && !id.contains("projectile");
        });
    }

    @Override
    public String getDocumentationDescription() {
        return "Keeps the camera locked on a target picked by raytrace, nearest or random.";
    }
}
