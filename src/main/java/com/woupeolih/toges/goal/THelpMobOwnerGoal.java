//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;

public class THelpMobOwnerGoal extends NearestAttackableTargetGoal<LivingEntity> {
    @Nullable
    private LivingEntity attack;

    public THelpMobOwnerGoal(Mob mob, Class<LivingEntity> class_, boolean bl, @Nullable boolean bl2, Predicate<LivingEntity> predicate) {
        super(mob, class_, 10, bl, bl2, predicate);
    }

    public boolean canUse() {
        if (this.randomInterval > 0 && this.mob.getRandom().nextInt(this.randomInterval) != 0) {
            return false;
        } else if (this.mob.getTarget() != null) {
            return false;
        } else {
            LivingEntity target = this.mob.getTarget();
            if (target instanceof Player) {
                Player player = (Player)target;
                if (player.isCreative() || player.isSpectator()) {
                    return false;
                }
            }

            List<LivingEntity> list = this.mob.level().getEntitiesOfClass(LivingEntity.class, this.mob.getBoundingBox().inflate((double)64.0F, (double)64.0F, (double)64.0F));
            double d = Double.MAX_VALUE;

            for(LivingEntity owner : list) {
                if (owner != null && owner instanceof Mob) {
                    Mob mobOwner = (Mob)owner;
                    Mob var8 = this.mob;
                    if (var8 instanceof OwnableEntity) {
                        OwnableEntity ownable = (OwnableEntity)var8;
                        if (mobOwner.getUUID().equals(ownable.getOwnerUUID()) && !(this.mob.distanceToSqr(mobOwner) > d) && this.mob.getTarget() == null) {
                            if (mobOwner.getTarget() != null && this.mob.canAttack(mobOwner.getTarget()) && this.mob.canAttackType(mobOwner.getTarget().getType())) {
                                if (!mobOwner.getTarget().isAlliedTo(this.mob) && !mobOwner.getTarget().isAlliedTo(mobOwner)) {
                                    this.attack = mobOwner.getTarget();
                                    return true;
                                }
                            } else if (mobOwner.getLastHurtByMob() != null && this.mob.canAttack(mobOwner.getLastHurtByMob()) && this.mob.canAttackType(mobOwner.getLastHurtByMob().getType())) {
                                if (!mobOwner.getLastHurtByMob().isAlliedTo(this.mob) && !mobOwner.getLastHurtByMob().isAlliedTo(mobOwner)) {
                                    this.attack = mobOwner.getLastHurtByMob();
                                    return true;
                                }
                            } else if (mobOwner.getLastHurtByMob() != null && this.mob.canAttack(mobOwner.getLastHurtByMob()) && this.mob.canAttackType(mobOwner.getLastHurtByMob().getType()) && !mobOwner.getLastHurtByMob().isAlliedTo(this.mob) && !mobOwner.getLastHurtByMob().isAlliedTo(mobOwner)) {
                                this.attack = mobOwner.getLastHurtByMob();
                                return true;
                            }
                        }
                    }
                }
            }

            return false;
        }
    }

    public void start() {
        this.setTarget(this.attack);
        super.start();
    }
}
