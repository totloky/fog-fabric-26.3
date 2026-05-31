package ru.toxic_dev;

import com.mojang.authlib.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys;
import net.minecraft.client.Minecraft;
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
}
