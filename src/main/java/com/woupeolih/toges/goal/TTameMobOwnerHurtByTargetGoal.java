//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import com.woupeolih.toges.entity.ChangePoseAbout;
import com.woupeolih.toges.entity.summoned.MagicSummonedEntity;
import com.woupeolih.toges.entity.TameMobEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import java.util.EnumSet;

public class TTameMobOwnerHurtByTargetGoal extends TargetGoal {
    private final TameMobEntity tameMob;
    private LivingEntity ownerLastHurtBy;
    private int timestamp;

    public TTameMobOwnerHurtByTargetGoal(TameMobEntity tameMob) {
        super((Mob)tameMob, false);
        this.tameMob = tameMob;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }

    public boolean canUse() {
        if (this.tameMob.isTame()) {
            if (this.tameMob.isOrderedToSit()) {
                TameMobEntity n = this.tameMob;
                if (!(n instanceof ChangePoseAbout)) {
                    return false;
                }

                ChangePoseAbout changePoseAbout = (ChangePoseAbout)n;
                if (!changePoseAbout.isWander()) {
                    return false;
                }
            }

            TameMobEntity var5 = this.tameMob;
            if (var5 instanceof MagicSummonedEntity) {
                MagicSummonedEntity magicSummonedEntity = (MagicSummonedEntity)var5;
                if (!magicSummonedEntity.OwnerCanOrderAttack()) {
                    return false;
                }
            }

            LivingEntity livingEntity = ((OwnableEntity)this.tameMob).getOwner();
            if (livingEntity == null) {
                return false;
            } else {
                this.ownerLastHurtBy = livingEntity.getLastHurtByMob();
                int n = livingEntity.getLastHurtByMobTimestamp();
                return n != this.timestamp && this.canAttack(this.ownerLastHurtBy, TargetingConditions.DEFAULT) && this.tameMob.wantsToAttack(this.ownerLastHurtBy, livingEntity);
            }
        } else {
            return false;
        }
    }

    public void start() {
        this.mob.setTarget(this.ownerLastHurtBy);
        LivingEntity livingEntity = ((OwnableEntity)this.tameMob).getOwner();
        if (livingEntity != null) {
            this.timestamp = livingEntity.getLastHurtByMobTimestamp();
        }

        super.start();
    }
}
