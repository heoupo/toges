package com.woupeolih.toges.goal;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public class HelpAlliesGoal extends NearestAttackableTargetGoal<LivingEntity> {
    @Nullable
    private LivingEntity attack;
    private double nearestDistance;

    public HelpAlliesGoal(Mob mob, Class<LivingEntity> targetClass, boolean checkSight, boolean onlyTargetIfCanSee, Predicate<LivingEntity> targetPredicate) {
        super(mob, targetClass, 10, checkSight, onlyTargetIfCanSee,
                (TargetingConditions.Selector) (target, level) -> targetPredicate.test(target));
    }

    @Override
    public boolean canUse() {
        if (this.randomInterval > 0 && this.mob.getRandom().nextInt(this.randomInterval) != 0) {
            return false;
        }
        if (this.mob.getTarget() != null) {
            return false;
        }

        this.attack = null;
        this.nearestDistance = Double.MAX_VALUE;

        List<Mob> allies = this.mob.level().getEntitiesOfClass(Mob.class, this.mob.getBoundingBox().inflate(32, 32, 32));
        for (Mob ally : allies) {
            if (ally == null) continue;
            if (!ally.isAlliedTo(this.mob)) continue;
            if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(ally)) continue;

            LivingEntity attacker = ally.getTarget();
            if (attacker == null) {
                attacker = ally.getLastHurtByMob();
            }
            if (attacker == null) continue;

            if (attacker == this.mob) continue;
            if (attacker.isAlliedTo(this.mob)) continue;
            if (!this.mob.canAttack(attacker)) continue;

            if (this.mob instanceof OwnableEntity ownable) {
                var owner = ownable.getOwner();
                if (owner != null) {
                    if (attacker == owner) continue;
                    if (attacker instanceof OwnableEntity hurtOwnable && hurtOwnable.getOwner() == owner) continue;
                    if (attacker.isAlliedTo(owner)) continue;
                }
            }
            if (attacker instanceof OwnableEntity attackerOwned && attackerOwned.getOwner() != null) {
                if (this.mob.isAlliedTo(attackerOwned.getOwner())) continue;
            }

            double dist = this.mob.distanceToSqr(ally);
            if (dist < this.nearestDistance) {
                this.nearestDistance = dist;
                this.attack = attacker;
            }
        }

        return this.attack != null;
    }

    @Override
    public void start() {
        this.mob.setTarget(this.attack);
        super.start();
    }
}
