package com.woupeolih.toges.entity.boss.in;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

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

    //是否正在与玩家战斗（有仇恨）
    default boolean TIsInCombat() {
        if (this instanceof Mob mob) {
            LivingEntity target = mob.getTarget();
            return target instanceof Player player && player.isAlive();
        }
        return false;
    }

    //boss音乐
    default SoundEvent getTBossMusic() {
        return null;
    }
}
