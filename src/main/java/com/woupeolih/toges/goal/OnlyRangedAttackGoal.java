//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;

import javax.annotation.Nullable;

public class OnlyRangedAttackGoal extends Goal {
    private final Mob mob;
    private final RangedAttackMob rangedAttackMob;
    @Nullable
    private LivingEntity target;
    private int attackTime;
    private final int attackIntervalMin;
    private final int attackIntervalMax;
    private final float attackMaxRadius;
    private final float attackMaxRadiusSqr;
    private final float attackMinRadius;
    private final float attackMinRadiusSqr;

    public OnlyRangedAttackGoal(RangedAttackMob mob, int interval, float maxRadius, float minRadius) {
        this(mob, interval, interval, maxRadius,minRadius);
    }

    public OnlyRangedAttackGoal(RangedAttackMob mob, int intervalMin, int intervalMax, float maxRadius, float minRadius) {
        this.attackTime = -1;
        this.rangedAttackMob = mob;
        this.mob = (Mob)mob;
        this.attackIntervalMin = intervalMin;
        this.attackIntervalMax = intervalMax;
        this.attackMaxRadius = maxRadius;
        this.attackMaxRadiusSqr = maxRadius*maxRadius;
        this.attackMinRadius = minRadius;
        this.attackMinRadiusSqr = minRadius*minRadius;
    }

    public boolean canUse() {
        LivingEntity $$0 = this.mob.getTarget();
        if ($$0 != null && $$0.isAlive()) {
            this.target = $$0;
            return true;
        } else {
            return false;
        }
    }

    public boolean canContinueToUse() {
        return this.canUse() || this.target.isAlive() && !this.mob.getNavigation().isDone();
    }

    public void stop() {
        this.target = null;
        this.attackTime = -1;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        double $$0 = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
        boolean $$1 = this.mob.getSensing().hasLineOfSight(this.target);
        this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        if (--this.attackTime == 0&& $$0 < (double)this.attackMaxRadiusSqr&& $$0> (double)this.attackMinRadiusSqr) {
            if (!$$1) {
                return;
            }
            float $$2 = (float)Math.sqrt($$0) / this.attackMaxRadius;
            float $$3 = Math.clamp($$2, 0.1F, 1.0F);
            this.rangedAttackMob.performRangedAttack(this.target, $$3);
            this.attackTime = Mth.floor($$2 * (float)(this.attackIntervalMax - this.attackIntervalMin) + (float)this.attackIntervalMin);
        } else if (this.attackTime < 0) {
            this.attackTime = Mth.floor(Mth.lerp(Math.sqrt($$0) / (double)this.attackMaxRadius, (double)this.attackIntervalMin, (double)this.attackIntervalMax));
        }

    }
}
