//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.goal;

import com.woupeolih.toges.entity.ChangePoseAbout;
import com.woupeolih.toges.entity.TameMobEntity;

public class TChangeSitWhenOrderedToGoal extends TTameMobSitWhenOrderedToGoal {
    private final ChangePoseAbout tameMob;

    public TChangeSitWhenOrderedToGoal(ChangePoseAbout tameMob) {
        super((TameMobEntity)tameMob);
        this.tameMob = tameMob;
    }

    public boolean canUse() {
        return this.tameMob.isWander() ? false : super.canUse();
    }

    public boolean canContinueToUse() {
        return this.tameMob.isWander() ? false : super.canContinueToUse();
    }
}
