//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.entity;

import net.minecraft.world.entity.LivingEntity;

public interface TameMobEntity {
    boolean isOrderedToSit();

    boolean isInSittingPose();

    boolean isTame();

    void setInSittingPose(boolean var1);

    void setOrderedToSit(boolean var1);

    boolean wantsToAttack(LivingEntity var1, LivingEntity var2);

}
