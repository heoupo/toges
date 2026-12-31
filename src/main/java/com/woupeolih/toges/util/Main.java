package com.woupeolih.toges.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class Main {
    public Main() {
    }
    public static boolean canSee(Entity target, Entity self) {
        float f = 0.0f * ((float)Math.PI / 180F);
        float f1 = -self.getYHeadRot() * ((float)Math.PI / 180F);
        float f2 = Mth.cos(f1);
        float f3 = Mth.sin(f1);
        float f4 = Mth.cos(f);
        float f5 = Mth.sin(f);
        Vec3 vec3 = new Vec3((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
        Vec3 object = target.getPosition(0.5f);
        Vec3 vec32 = object.vectorTo(self.position());
        vec32 = new Vec3(vec32.x, 0.0, vec32.z).normalize();
        return vec32.dot(vec3) < 0.0;
    }
    public static BlockPos findSpawnPositionNearFillOnBlock(Entity entity, int n) {
        return findSpawnPositionNearFillOnBlock(entity.level(), entity.blockPosition(), n);
    }
    public static BlockPos findSpawnPositionNearFillOnBlock(LevelReader levelReader, BlockPos blockPos, int n) {
        BlockPos blockPos2 = findSpawnPositionNearFill(levelReader, blockPos, n);
        if (levelReader.getBlockState(new BlockPos(blockPos2.getX(), blockPos2.getY() - 1, blockPos2.getZ())).isAir()) {
            for(int i = 0; i < n * 4; ++i) {
                if (!levelReader.getBlockState(new BlockPos(blockPos2.getX(), blockPos2.getY() - i, blockPos2.getZ())).isAir()) {
                    return new BlockPos(blockPos2.getX(), blockPos2.getY() - i + 1, blockPos2.getZ());
                }
            }
        }

        return blockPos2;
    }
    public static BlockPos findSpawnPositionNearFill(LevelReader levelReader, BlockPos blockPos, int n) {
        if (levelReader instanceof ServerLevel serverLevel) {
            PoiManager poiManager = serverLevel.getPoiManager();
            Optional<BlockPos> optional = poiManager.find((holder) -> holder.is(PoiTypeIds.MEETING), (blockPos1) -> true, blockPos, n, PoiManager.Occupancy.ANY);
            BlockPos blockPos3 = (BlockPos)optional.orElse(blockPos);
            return findSpawnPositionNear(serverLevel, blockPos3, n);
        } else {
            return findSpawnPositionNear(levelReader, blockPos, n);
        }
    }
    public static BlockPos findSpawnPositionNear(LevelReader levelReader, BlockPos blockPos, int n) {
        BlockPos blockPos2 = blockPos.above();
        for(int i = 0; i < 128; ++i) {
            int n4 = blockPos.getX() + RandomSource.create().nextInt(n * 2) - n;
            BlockPos blockPos3 = (new BlockPos(n4, blockPos.getY() + RandomSource.create().nextInt(n), blockPos.getZ() + RandomSource.create().nextInt(n * 2) - n)).above().above().above();
            BlockState blockState = levelReader.getBlockState(blockPos3);
            if (blockState.isAir()) {
                blockPos2 = blockPos3;
                break;
            }
        }
        return blockPos2;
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
