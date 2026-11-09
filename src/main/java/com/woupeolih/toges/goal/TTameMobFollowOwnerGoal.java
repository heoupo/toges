//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import com.woupeolih.toges.entity.TameMobEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

import java.util.EnumSet;

public class TTameMobFollowOwnerGoal extends Goal {
    private final TameMobEntity tameMob;
    private LivingEntity owner;
    private final LevelReader level;
    private final double speedModifier;
    private final PathNavigation navigation;
    private int timeToRecalcPath;
    private final float stopDistance;
    private final float startDistance;
    private float oldWaterCost;
    private final boolean canFly;

    public TTameMobFollowOwnerGoal(TameMobEntity tameMob, double d, float f, float f2, boolean bl) {
        this.tameMob = tameMob;
        this.level = ((Mob)tameMob).level();
        this.speedModifier = d;
        this.navigation = ((Mob)tameMob).getNavigation();
        this.startDistance = f;
        this.stopDistance = f2;
        this.canFly = bl;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean canUse() {
        TameMobEntity var2 = this.tameMob;
        if (var2 instanceof Mob mob) {
            if (mob.getTarget() != null) {
                return false;
            }
        }

        LivingEntity livingEntity = ((OwnableEntity)this.tameMob).getOwner();
        if (livingEntity == null) {
            return false;
        } else if (livingEntity.isSpectator()) {
            return false;
        } else if (this.unableToMove()) {
            return false;
        } else if (((Mob)this.tameMob).distanceToSqr(livingEntity) < (double)(this.startDistance * this.startDistance)) {
            return false;
        } else {
            this.owner = livingEntity;
            return true;
        }
    }

    public boolean canContinueToUse() {
        TameMobEntity var2 = this.tameMob;
        if (var2 instanceof Mob mob) {
            if (mob.getTarget() != null) {
                return false;
            }
        }

        if (this.navigation.isDone()) {
            return false;
        } else if (this.unableToMove()) {
            return false;
        } else {
            return !(((Mob)this.tameMob).distanceToSqr(this.owner) <= (double)(this.stopDistance * this.stopDistance));
        }
    }

    private boolean unableToMove() {
        return this.tameMob.isOrderedToSit() || ((Mob)this.tameMob).isPassenger() || ((Mob)this.tameMob).isLeashed() || ((OwnableEntity)this.tameMob).getOwner() != null && ((Mob)this.tameMob).level() != ((OwnableEntity)this.tameMob).getOwner().level();
    }

    public void start() {
        this.timeToRecalcPath = 0;
        this.oldWaterCost = ((Mob)this.tameMob).getPathfindingMalus(BlockPathTypes.WATER);
        ((Mob)this.tameMob).setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
    }

    public void stop() {
        this.owner = null;
        this.navigation.stop();
        ((Mob)this.tameMob).setPathfindingMalus(BlockPathTypes.WATER, this.oldWaterCost);
    }

    public void tick() {
        ((Mob)this.tameMob).getLookControl().setLookAt(this.owner, 10.0F, (float)((Mob)this.tameMob).getMaxHeadXRot());
        if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = this.adjustedTickDelay(10);
            if (((Mob)this.tameMob).distanceToSqr(this.owner) >= (double)144.0F) {
                this.teleportToOwner();
            } else {
                this.navigation.moveTo(this.owner, this.speedModifier);
            }

        }
    }

    private void teleportToOwner() {
        BlockPos blockPos = this.owner.blockPosition();

        for(int i = 0; i < 10; ++i) {
            int n = this.randomIntInclusive(-3, 3);
            int n2 = this.randomIntInclusive(-1, 1);
            int n3 = this.randomIntInclusive(-3, 3);
            boolean bl = this.maybeTeleportTo(blockPos.getX() + n, blockPos.getY() + n2, blockPos.getZ() + n3);
            if (bl) {
                return;
            }
        }

    }

    private boolean maybeTeleportTo(int n, int n2, int n3) {
        if (Math.abs((double)n - this.owner.getX()) < (double)2.0F && Math.abs((double)n3 - this.owner.getZ()) < (double)2.0F) {
            return false;
        } else if (!this.canTeleportTo(new BlockPos(n, n2, n3))) {
            return false;
        } else {
            ((Mob)this.tameMob).moveTo((double)n + (double)0.5F, (double)n2, (double)n3 + (double)0.5F, ((Mob)this.tameMob).getYRot(), ((Mob)this.tameMob).getXRot());
            this.navigation.stop();
            return true;
        }
    }

    private boolean canTeleportTo(BlockPos blockPos) {
        BlockPathTypes pathType = WalkNodeEvaluator.getBlockPathTypeStatic(this.level, blockPos.mutable());
        if (pathType != BlockPathTypes.WALKABLE) {
            return false;
        } else {
            BlockState blockState = this.level.getBlockState(blockPos.below());
            if (!this.canFly && blockState.getBlock() instanceof LeavesBlock) {
                return false;
            } else {
                BlockPos blockPos2 = blockPos.subtract(((Mob)this.tameMob).blockPosition());
                return this.level.noCollision((Mob)this.tameMob, ((Mob)this.tameMob).getBoundingBox().move(blockPos2));
            }
        }
    }

    private int randomIntInclusive(int n, int n2) {
        return ((Mob)this.tameMob).getRandom().nextInt(n2 - n + 1) + n;
    }
}
