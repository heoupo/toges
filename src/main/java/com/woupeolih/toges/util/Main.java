package com.woupeolih.toges.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class Main {
    public Main() {
    }
    public static Entity getTargetedEntityBase(Player player, double maxDistance, boolean bl) {
        Level world = player.level();
        Vec3 startVec = player.getEyePosition(1.0F);
        Vec3 lookVec = player.getViewVector(1.0F).scale(maxDistance);
        Vec3 endVec = startVec.add(lookVec);
        AABB searchBox = (new AABB(startVec, endVec)).inflate((double)1.0F);
        List<Entity> entities = world.getEntities(player, searchBox, (entityx) -> entityx.isPickable() && entityx != player);
        Entity closestEntity = null;
        double closestDistance = maxDistance;

        for(Entity entity : entities) {
            AABB entityBox = entity.getBoundingBox().inflate((double)0.5F);
            Optional<Vec3> optionalHit = entityBox.clip(startVec, endVec);
            if (optionalHit.isPresent()) {
                double distance = startVec.distanceTo((Vec3)optionalHit.get());
                if (distance < closestDistance && (!bl || !entity.isInvisible() && player.hasLineOfSight(entity))) {
                    closestDistance = distance;
                    closestEntity = entity;
                }
            }
        }

        return closestEntity;
    }

    public static Entity getTargetedEntity(Player player, double maxDistance) {
        return getTargetedEntity(player, maxDistance, false);
    }

    public static Entity getTargetedEntity(Player player, double maxDistance, boolean bl) {
        Entity entity = getTargetedEntityBase(player, maxDistance, bl);
        if (bl && entity != null && entity.isInvisible()) {
            return null;
        } else {
            return bl && entity != null && !player.hasLineOfSight(entity) ? null : entity;
        }
    }

}
