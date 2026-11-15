//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import com.woupeolih.toges.entity.summoned.MagicSummonedEntity;
import com.woupeolih.toges.entity.TameMobEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

public class TTameMobSitWhenOrderedToGoal extends Goal {
    private final TameMobEntity mob;

    public TTameMobSitWhenOrderedToGoal(TameMobEntity tameMob) {
        this.mob = tameMob;
        this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
    }

    public boolean canContinueToUse() {
        return this.mob.isOrderedToSit();
    }

    public boolean canUse() {
        if (!this.mob.isTame()) {
            return false;
        } else if (!(((OwnableEntity)this.mob).getOwner() instanceof Player)) {
            return false;
        } else if (((Mob)this.mob).isInWaterOrBubble()) {
            return false;
        } else {
            if (!((Mob)this.mob).onGround()) {
                TameMobEntity var2 = this.mob;
                if (!(var2 instanceof MagicSummonedEntity)) {
                    return false;
                }

                MagicSummonedEntity magicSummoned = (MagicSummonedEntity)var2;
                if (!magicSummoned.isFlyingMob()) {
                    return false;
                }
            }

            LivingEntity livingEntity = ((OwnableEntity)this.mob).getOwner();
            if (livingEntity == null) {
                return true;
            } else if (((Mob)this.mob).distanceToSqr(livingEntity) < (double)144.0F && livingEntity.getLastHurtByMob() != null) {
                return false;
            } else {
                return this.mob.isOrderedToSit();
            }
        }
    }

    public void start() {
        ((Mob)this.mob).getNavigation().stop();
        this.mob.setInSittingPose(true);
    }

    public void stop() {
        this.mob.setInSittingPose(false);
    }
}
