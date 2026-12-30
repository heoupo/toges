//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import com.woupeolih.toges.entity.TameMobEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class TTameMobFollowMobOwnerGoal extends Goal {
    private final TameMobEntity tameMob;
    @Nullable
    private Mob owner;
    private final double speedModifier;
    private int timeToRecalcPath;

    public TTameMobFollowMobOwnerGoal(TameMobEntity tameMob, double d) {
        this.tameMob = tameMob;
        this.speedModifier = d;
    }

    public boolean canUse() {
        TameMobEntity tameMobEntity = this.tameMob;
        if (tameMobEntity instanceof Mob mob) {
            if (mob.getTarget() != null) {
                return false;
            }
        }

        List<Mob> list = ((Mob)this.tameMob).level().getEntitiesOfClass(Mob.class, ((Mob)this.tameMob).getBoundingBox().inflate((double)64.0F, (double)64.0F, (double)64.0F));
        Mob owners = null;
        double d = Double.MAX_VALUE;

        for(Mob owner : list) {
            double d2;
            if (!((d2 = ((Mob)this.tameMob).distanceToSqr(owner)) > d) && Objects.equals(((OwnableEntity)this.tameMob).getOwnerUUID(), owner.getUUID())) {
                d = d2;
                owners = owner;
            }
        }

        if (owners == null) {
            return false;
        } else if (d < (double)64.0F) {
            return false;
        } else {
            this.owner = owners;
            return true;
        }
    }

    public boolean canContinueToUse() {
        TameMobEntity var2 = this.tameMob;
        if (var2 instanceof Mob mob) {
            if (mob.getTarget() != null) {
                return false;
            }
        }

        if (!this.owner.isAlive()) {
            return false;
        } else if (this.tameMob.isTame()) {
            return false;
        } else if (!Objects.equals(((OwnableEntity)this.tameMob).getOwnerUUID(), this.owner.getUUID())) {
            return false;
        } else if (!(this.owner instanceof Mob)) {
            return false;
        } else if (((Mob)this.tameMob).getTarget() != null) {
            return false;
        } else {
            double d = ((Mob)this.tameMob).distanceToSqr(this.owner);
            return !(d < (double)18.0F) && !(d > (double)1024.0F);
        }
    }

    public void start() {
        this.timeToRecalcPath = 0;
    }

    public void stop() {
        this.owner = null;
    }

    public void tick() {
        if (this.owner != null) {
            if (--this.timeToRecalcPath > 0) {
                return;
            }

            this.timeToRecalcPath = this.adjustedTickDelay(10);
            ((Mob)this.tameMob).getNavigation().moveTo(this.owner, this.speedModifier);
        }

    }
}
