package com.woupeolih.toges.goal;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;

import java.util.EnumSet;

public class GiantBeastMeleeAttackGoal extends Goal {
    protected final PathfinderMob mob;
    //基础移速倍率
    private final double speedModifier;
    //是否在看不见目标时追踪
    private final boolean followingTargetEvenIfNotSeen;
    //攻击距离格子
    private final double attackReach;
    //攻击间隔
    private final int attackIntervalTicks;

    //攻击冷却
    private int attackCooldown;
    //触发加速距离
    private final double farDistance;
    //触发降速距离
    private final double nearDistance;
    //加速倍率
    private final double farSpeedMultiplier;
    //降速倍率
    private final double nearSpeedMultiplier;

    // ---- 寻路相关 ----
    private Path path;
    private double pathedTargetX;
    private double pathedTargetY;
    private double pathedTargetZ;
    private int ticksUntilNextPathRecalculation;
    private long lastCanUseCheck;

    private static final long COOLDOWN_BETWEEN_CAN_USE_CHECKS = 10L;
    public GiantBeastMeleeAttackGoal(
            PathfinderMob mob,
            double speedModifier,
            boolean followingTargetEvenIfNotSeen,
            double attackReach,
            int attackIntervalTicks
    ) {
        this(mob, speedModifier, followingTargetEvenIfNotSeen, attackReach, attackIntervalTicks,
                32.0D, 12.0D, 1.025D, 1.0D);
    }
    public GiantBeastMeleeAttackGoal(
            PathfinderMob mob,
            double speedModifier,
            boolean followingTargetEvenIfNotSeen,
            double attackReach,
            int attackIntervalTicks,
            double farDistance,
            double nearDistance,
            double farSpeedMultiplier,
            double nearSpeedMultiplier
    ) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.followingTargetEvenIfNotSeen = followingTargetEvenIfNotSeen;
        this.attackReach = Math.max(0.0D, attackReach);
        this.attackIntervalTicks = Math.max(0, attackIntervalTicks);
        this.farDistance = farDistance;
        this.nearDistance = nearDistance;
        this.farSpeedMultiplier = farSpeedMultiplier;
        this.nearSpeedMultiplier = nearSpeedMultiplier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        long time = this.mob.level().getGameTime();
        if (time - this.lastCanUseCheck < COOLDOWN_BETWEEN_CAN_USE_CHECKS) {
            return false;
        }
        this.lastCanUseCheck = time;

        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        this.path = this.mob.getNavigation().createPath(target, 0);
        if (this.path != null) {
            return true;
        }
        return this.isWithinAttackReach(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (!this.followingTargetEvenIfNotSeen) {
            return !this.mob.getNavigation().isDone();
        }
        if (!this.mob.isWithinHome(target.blockPosition())) {
            return false;
        }
        return !(target instanceof Player)
                || (!target.isSpectator() && !((Player) target).isCreative());
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(this.path, this.speedModifier);
        this.mob.setAggressive(true);
        this.ticksUntilNextPathRecalculation = 0;
        this.attackCooldown = 0;
    }

    @Override
    public void stop() {
        LivingEntity target = this.mob.getTarget();
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target)) {
            this.mob.setTarget(null);
        }
        this.mob.setAggressive(false);
        this.mob.getNavigation().stop();
        this.attackCooldown = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        double distance = this.mob.distanceTo(target);
        double speed;
        if (distance > this.farDistance) {
            speed = this.farSpeedMultiplier * this.speedModifier;
        } else if (distance <= this.nearDistance) {
            speed = this.nearSpeedMultiplier * this.speedModifier;
        } else {
            double range = Math.max(1.0E-6D, this.farDistance - this.nearDistance);
            // 0 表示位于 farDistance 处（快），1 表示位于 nearDistance 处（慢）
            double t = (this.farDistance - distance) / range;
            t = Math.max(0.0D, Math.min(1.0D, t));
            double multiplier = this.farSpeedMultiplier
                    + t * (this.nearSpeedMultiplier - this.farSpeedMultiplier);
            speed = multiplier * this.speedModifier;
        }
        this.mob.getNavigation().setSpeedModifier(speed);

        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        // === 路径重算 ===
        this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);

        if ((this.followingTargetEvenIfNotSeen || this.mob.getSensing().hasLineOfSight(target))
                && this.ticksUntilNextPathRecalculation <= 0
                && (this.pathedTargetX == 0.0D && this.pathedTargetY == 0.0D && this.pathedTargetZ == 0.0D
                || target.distanceToSqr(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= 1.0D
                || this.mob.getRandom().nextFloat() < 0.05F)) {

            this.pathedTargetX = target.getX();
            this.pathedTargetY = target.getY();
            this.pathedTargetZ = target.getZ();
            this.ticksUntilNextPathRecalculation = 4 + this.mob.getRandom().nextInt(7);

            double distanceSqr = this.mob.distanceToSqr(target);
            if (distanceSqr > 1024.0D) {
                this.ticksUntilNextPathRecalculation += 10;
            } else if (distanceSqr > 256.0D) {
                this.ticksUntilNextPathRecalculation += 5;
            }

            if (!this.mob.getNavigation().moveTo(target, this.speedModifier)) {
                this.ticksUntilNextPathRecalculation += 15;
            }
            this.ticksUntilNextPathRecalculation = this.adjustedTickDelay(this.ticksUntilNextPathRecalculation);
        }

        this.attackCooldown = Math.max(this.attackCooldown - 1, 0);
        this.checkAndPerformAttack(target);
    }

    protected void checkAndPerformAttack(LivingEntity target) {
        if (this.canPerformAttack(target)) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
            if (this.mob.level() instanceof ServerLevel serverLevel) {
                this.mob.doHurtTarget(serverLevel, target);
            }
        }
    }
    protected boolean canPerformAttack(LivingEntity target) {
        return this.isTimeToAttack()
                && this.isWithinAttackReach(target)
                && this.mob.getSensing().hasLineOfSight(target);
    }
    protected boolean isWithinAttackReach(LivingEntity target) {
        return this.mob.getBoundingBox().inflate(this.attackReach).intersects(target.getBoundingBox());
    }

    protected void resetAttackCooldown() {
        this.attackCooldown = this.adjustedTickDelay(this.attackIntervalTicks);
    }

    protected boolean isTimeToAttack() {
        return this.attackCooldown <= 0;
    }
}
