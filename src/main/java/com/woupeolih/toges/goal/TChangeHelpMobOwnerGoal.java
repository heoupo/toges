//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import com.woupeolih.toges.entity.ChangePoseAbout;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;

public class TChangeHelpMobOwnerGoal extends THelpMobOwnerGoal {
    private final ChangePoseAbout tameMob;

    public TChangeHelpMobOwnerGoal(ChangePoseAbout tameMob) {
        super((Mob)tameMob, LivingEntity.class, false, false, (livingEntity) -> livingEntity instanceof LivingEntity);
        this.tameMob = tameMob;
    }

    public boolean canUse() {
        ChangePoseAbout var2 = this.tameMob;
        if (var2 instanceof OwnableEntity ownable) {
            if (ownable.getOwner() != null && this.tameMob.getChangeType() != 1) {
                return super.canUse();
            }
        }

        return false;
    }

    public boolean canContinueToUse() {
        ChangePoseAbout var2 = this.tameMob;
        if (var2 instanceof OwnableEntity ownable) {
            if (ownable.getOwner() != null && this.tameMob.getChangeType() != 1) {
                return super.canContinueToUse();
            }
        }

        return false;
    }
}
