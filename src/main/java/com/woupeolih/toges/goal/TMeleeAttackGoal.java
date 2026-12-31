package com.woupeolih.toges.goal;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.item.component.SwingAnimation;

public class TMeleeAttackGoal extends MeleeAttackGoal {
    // 实际攻击距离格
    private final double attackReach;
    // 攻击间隔
    private final int attackIntervalTicks;
    // 攻击冷却
    private int AttackCooldown;

    public TMeleeAttackGoal(
            PathfinderMob mob,
            double speedModifier,
            boolean followingTargetEvenIfNotSeen,
            double attackReach,
            int attackIntervalTicks
    ) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
        this.attackReach = attackReach;
        this.attackIntervalTicks = Math.max(0, attackIntervalTicks);
    }

    @Override
    public void start() {
        super.start();
        this.AttackCooldown = 0;
    }

    @Override
    public void stop() {
        super.stop();
        this.AttackCooldown = 0;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        if (this.AttackCooldown > 0) {
            --this.AttackCooldown;
        }

        if (this.AttackCooldown <= 0
                && this.mob.getBoundingBox().inflate(this.attackReach).intersects(target.getBoundingBox())) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
            if (this.mob.level() instanceof ServerLevel serverLevel) {
                this.mob.doHurtTarget(serverLevel, target);
            }
        }
    }

    @Override
    protected void resetAttackCooldown() {
        this.AttackCooldown = this.adjustedTickDelay(this.attackIntervalTicks);
    }

    @Override
    protected boolean isTimeToAttack() {
        return this.AttackCooldown <= 0;
    }

    @Override
    protected int getTicksUntilNextAttack() {
        return this.AttackCooldown;
    }

    @Override
    protected int getAttackInterval() {
        return this.adjustedTickDelay(this.attackIntervalTicks);
    }
}
