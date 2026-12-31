package com.woupeolih.toges.init;

import java.util.List;
import java.util.Optional;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public class TogesFoods {
    public static final FoodProperties TOGE_COLLOID = new FoodProperties.Builder()
            .nutrition(8)
            .saturationModifier(1.2f)
            .alwaysEdible()
            .build();

    // 26.3+: food status effects are no longer in FoodProperties; they live on the Consumable component.
    public static final Consumable TOGE_COLLOID_CONSUMABLE = new Consumable(
            1.6f,
            ItemUseAnimation.EAT,
            Optional.of(SoundEvents.GENERIC_EAT),
            true,
            List.of(
                    new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HASTE, 3600, 2), 1.0f),
                    new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SATURATION, 10, 0), 1.0f)
            ));
}
