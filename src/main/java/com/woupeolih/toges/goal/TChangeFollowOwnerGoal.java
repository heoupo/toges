//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import com.woupeolih.toges.entity.ChangePoseAbout;
import com.woupeolih.toges.entity.TameMobEntity;

public class TChangeFollowOwnerGoal extends TTameMobFollowOwnerGoal {
    private final ChangePoseAbout tameMob;

    public TChangeFollowOwnerGoal(ChangePoseAbout tameMob, double d, float f, float f2, boolean bl) {
        super((TameMobEntity)tameMob, d, f, f2, bl);
        this.tameMob = tameMob;
    }

    public boolean canUse() {
        return !this.tameMob.isWander() && super.canUse();
    }

    public boolean canContinueToUse() {
        return !this.tameMob.isWander() && super.canContinueToUse();
    }
}
