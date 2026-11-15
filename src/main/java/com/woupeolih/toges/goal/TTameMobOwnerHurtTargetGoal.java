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

public class TTameMobOwnerHurtTargetGoal extends TargetGoal {
    private final TameMobEntity tameMob;
    private LivingEntity ownerLastHurt;
    private int timestamp;

    public TTameMobOwnerHurtTargetGoal(TameMobEntity tameMob) {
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
                MagicSummonedEntity magicsummon = (MagicSummonedEntity)var5;
                if (!magicsummon.OwnerCanOrderAttack()) {
                    return false;
                }
            }

            LivingEntity livingEntity = ((OwnableEntity)this.tameMob).getOwner();
            if (livingEntity == null) {
                return false;
            } else {
                this.ownerLastHurt = livingEntity.getLastHurtMob();
                int n = livingEntity.getLastHurtMobTimestamp();
                return n != this.timestamp && this.canAttack(this.ownerLastHurt, TargetingConditions.DEFAULT) && this.tameMob.wantsToAttack(this.ownerLastHurt, livingEntity);
            }
        } else {
            return false;
        }
    }

    public void start() {
        this.mob.setTarget(this.ownerLastHurt);
        LivingEntity livingEntity = ((OwnableEntity)this.tameMob).getOwner();
        if (livingEntity != null) {
            this.timestamp = livingEntity.getLastHurtMobTimestamp();
        }

        super.start();
    }
}
