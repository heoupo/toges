//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class BaseMobEffect extends MobEffect {
    public BaseMobEffect(MobEffectCategory mobEffectCategory, int n) {
        super(mobEffectCategory, n);
    }

    public String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }

    public boolean applyEffectTick(LivingEntity livingEntity, int n) {
        return super.applyEffectTick(livingEntity, n);
    }
}
