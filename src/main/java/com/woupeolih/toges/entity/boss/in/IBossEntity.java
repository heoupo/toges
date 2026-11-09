package com.woupeolih.toges.entity.boss.in;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public interface IBossEntity {
    //百分比
    default boolean ThasPercentageDamage() {
        if (!(this instanceof LivingEntity livingEntity)) {
            return false;
        }
        return true;
    }
    default float TPercentageDamage(DamageSource damageSource) {
        return 5;
    }
    //限伤
    default boolean ThasDamageCap() {
        if (!(this instanceof LivingEntity livingEntity)) {
            return false;
        }
        return true;
    }
    default float TDamageCap(DamageSource damageSource, Entity entity) {
        if (!(this instanceof LivingEntity self)) {
            return Float.MAX_VALUE;
        }
        return (float) 0.5 * self.getMaxHealth();
    }

    //boss音乐
    default SoundEvent getTBossMusic() {
        return null;
    }
}
