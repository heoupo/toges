package com.woupeolih.toges.init;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

public class TogesFoods {
    public static final FoodProperties TOGE_COLLOID = new FoodProperties.Builder().nutrition(8).saturationModifier(1.2f).alwaysEdible().effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 3600, 2), 1.0f).effect(() -> new MobEffectInstance(MobEffects.SATURATION, 10, 0), 1.0f).build();
}
