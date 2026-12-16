package net.satsu.ironman.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

// Same trace the old scripts got from entity.rayTrace(distance): blocks and fluids first, then the
// closest pickable entity in front of that hit.
public record LookTrace(HitResult hit) {

    public static LookTrace of(Entity entity, double distance) {
        HitResult blockHit = entity.pick(distance, 0, true);
        Vec3 eye = entity.getEyePosition();
        Vec3 view = entity.getViewVector(1);
        Vec3 end = eye.add(view.x * distance, view.y * distance, view.z * distance);
        double reach = blockHit.getType() == HitResult.Type.MISS ? distance * distance : blockHit.getLocation().distanceToSqr(eye);
        AABB area = entity.getBoundingBox().expandTowards(view.scale(distance)).inflate(1);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(entity, eye, end, area, target -> !target.isSpectator() && target.isPickable(), reach);

        if (entityHit != null && entityHit.getLocation().distanceToSqr(eye) < reach) {
            return new LookTrace(entityHit);
        }
        return new LookTrace(blockHit);
    }

    @Nullable
    public BlockHitResult block() {
        return this.hit instanceof BlockHitResult result && result.getType() == HitResult.Type.BLOCK ? result : null;
    }

    @Nullable
    public Entity entity() {
        return this.hit instanceof EntityHitResult result ? result.getEntity() : null;
    }
}
