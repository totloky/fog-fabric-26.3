package ru.toxic_dev;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class ActionUtil {
    public static Optional<Entity> raycastEntity(Entity attacker, double rayLength) {
        Predicate<Entity> filter = entity -> entity != attacker && entity.isAlive() && !entity.isSpectator() && !(entity instanceof ItemEntity);

        Vec3 look = attacker.getHeadLookAngle();
        Vec3 eyePosition = attacker.getEyePosition();
        Vec3 rayEnd = eyePosition.add(look.scale(rayLength));

        BlockHitResult blockHit = attacker.level().clip(new ClipContext(
                eyePosition,
                rayEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                attacker
        ));

        if (blockHit.getType() != HitResult.Type.MISS) {
            rayEnd = blockHit.getLocation();
        }

        AABB searchBox = attacker.getBoundingBox().expandTowards(look.scale(rayLength)).inflate(1.0);

        List<Entity> entities = attacker.level().getEntities(attacker, searchBox, filter);

        Entity closestEntity = null;
        double closestDistance = rayLength + 1.0;

        for (Entity target : entities) {
            Optional<Vec3> hitPoint = target.getBoundingBox().clip(eyePosition, rayEnd);

            if (hitPoint.isPresent()) {
                double distance = eyePosition.distanceTo(hitPoint.get());
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closestEntity = target;
                }
            }
        }

        return Optional.ofNullable(closestEntity);
    }


    public static Optional<HitResult> raycastBlockOrEntity(Entity attacker, double rayLength) {
        Predicate<Entity> filter = entity ->
                entity != attacker && entity.isAlive() && !entity.isSpectator() && !(entity instanceof ItemEntity);

        Vec3 look = attacker.getHeadLookAngle();
        Vec3 eyePosition = attacker.getEyePosition();
        Vec3 rayEnd = eyePosition.add(look.scale(rayLength));

        BlockHitResult blockHit = attacker.level().clip(new ClipContext(
                eyePosition,
                rayEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                attacker
        ));

        AABB searchBox = attacker.getBoundingBox().expandTowards(look.scale(rayLength)).inflate(1.0);
        List<Entity> entities = attacker.level().getEntities(attacker, searchBox, filter);

        Entity closestEntity = null;
        double closestEntityDistance = rayLength + 1.0;
        Vec3 closestEntityHitPoint = null;

        for (Entity target : entities) {
            Optional<Vec3> hitPoint = target.getBoundingBox().clip(eyePosition, rayEnd);
            if (hitPoint.isPresent()) {
                double distance = eyePosition.distanceTo(hitPoint.get());
                if (distance < closestEntityDistance) {
                    closestEntityDistance = distance;
                    closestEntity = target;
                    closestEntityHitPoint = hitPoint.get();
                }
            }
        }

        double blockDistance = blockHit.getType() != HitResult.Type.MISS
                ? eyePosition.distanceTo(blockHit.getLocation())
                : Double.MAX_VALUE;

        if (closestEntity != null && closestEntityDistance < blockDistance) {
            return Optional.of(new EntityHitResult(closestEntity, closestEntityHitPoint));
        } else if (blockHit.getType() != HitResult.Type.MISS) {
            return Optional.of(blockHit);
        }

        return Optional.empty();
    }
}
