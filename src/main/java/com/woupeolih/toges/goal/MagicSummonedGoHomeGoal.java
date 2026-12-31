package com.woupeolih.toges.goal;


import com.woupeolih.toges.entity.summoned.MagicSummonedEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

public class MagicSummonedGoHomeGoal extends Goal {
    private final MagicSummonedEntity magicSummoned;
    private final double speedModifier;

    public MagicSummonedGoHomeGoal(MagicSummonedEntity magicSummoned, double d) {
        this.magicSummoned = magicSummoned;
        this.speedModifier = d;
    }

    @Override
    public boolean canUse() {
        if (this.magicSummoned.isAggressive()) {
            return false;
        }
        if (this.magicSummoned.getChangeType() != 3) {
            return false;
        }
        return !this.magicSummoned.getHomePos().closerToCenterThan(this.magicSummoned.position(), 0);
    }

    @Override
    public void start() {
        this.magicSummoned.setGoingHome(true);
    }

    @Override
    public void stop() {
        this.magicSummoned.setGoingHome(false);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.magicSummoned.isAggressive()) {
            return false;
        }
        if (this.unableToMove()) {
            return false;
        }
        if (this.magicSummoned.getChangeType() != 3) {
            return false;
        }
        return !this.magicSummoned.getHomePos().closerToCenterThan(this.magicSummoned.position(), 0);
    }

    private boolean unableToMove() {
        return this.magicSummoned.getChangeType() != 3 || this.magicSummoned.isPassenger() || this.magicSummoned.isLeashed();
    }


    private void teleportTo() {
        BlockPos blockPos = this.magicSummoned.getHomePos();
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
    private int randomIntInclusive(int n, int n2) {
        return ((Mob)this.magicSummoned).getRandom().nextInt(n2 - n + 1) + n;
    }
    private boolean maybeTeleportTo(int n, int n2, int n3) {
        if (Math.abs((double)n - this.magicSummoned.getHomePos().getX()) < 2.0 && Math.abs((double)n3 - this.magicSummoned.getHomePos().getZ()) < 2.0) {
            return false;
        } else if (!this.canTeleportTo(new BlockPos(n, n2, n3))) {
            return false;
        } else {
            ((Mob)this.magicSummoned).snapTo((double)n + 0.5, (double)n2, (double)n3 + 0.5, ((Mob)this.magicSummoned).getYRot(), ((Mob)this.magicSummoned).getXRot());
            return true;
        }
    }
    private boolean canTeleportTo(BlockPos blockPos) {
        PathType pathType = WalkNodeEvaluator.getPathTypeStatic(this.magicSummoned, blockPos);
        if (pathType != PathType.WALKABLE) {
            return false;
        } else {
            BlockState blockState = this.magicSummoned.level().getBlockState(blockPos.below());
            BlockPos blockPos2 = blockPos.subtract(((Mob)this.magicSummoned).blockPosition());
            return this.magicSummoned.level().noCollision((Mob)this.magicSummoned, ((Mob)this.magicSummoned).getBoundingBox().move(blockPos2));
        }
    }

    @Override
    public void tick() {
        BlockPos blockPos = this.magicSummoned.getHomePos();
        if (blockPos.distToCenterSqr(Vec3.atCenterOf(this.magicSummoned.getOnPos())) <= 1024) {
            if (this.magicSummoned.distanceToSqr(Vec3.atCenterOf(blockPos)) >= 144.0) {
                this.teleportTo();
            } else {
                this.magicSummoned.getNavigation().moveTo(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, this.speedModifier);
            }
        }
    }
}
