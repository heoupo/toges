package com.woupeolih.toges.goal;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class OnlyMeleeAttackGoal extends Goal {
    private final Mob mob;

    public OnlyMeleeAttackGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.noneOf(Flag.class));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        return this.mob.isWithinMeleeAttackRange(target)
                && this.mob.getSensing().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }

        return this.mob.isWithinMeleeAttackRange(target)
                && this.mob.getSensing().hasLineOfSight(target);
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        if (!this.mob.isWithinMeleeAttackRange(target)) {
            return;
        }
        if (!this.mob.getSensing().hasLineOfSight(target)) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            this.mob.doHurtTarget(serverLevel, target);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
