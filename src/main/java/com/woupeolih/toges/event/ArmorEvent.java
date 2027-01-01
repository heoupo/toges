package com.woupeolih.toges.event;

import com.woupeolih.toges.compat.CuriosCompat;
import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.TogesItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;

import static com.woupeolih.toges.compat.CuriosCompat.hasCurio;

@EventBusSubscriber
public class ArmorEvent {

    @SubscribeEvent
    public static void TogeHurt(LivingDamageEvent.Pre event) {
        if (event != null && event.getEntity() != null) {
            LivingEntity livingEntity = event.getEntity();
            DamageSource damagesource = event.getSource();
            float amount = event.getNewDamage();
            if (damagesource == null || livingEntity == null)
                return;
            boolean helmet = livingEntity.getItemBySlot(EquipmentSlot.HEAD).getItem() == TogesItems.TOGE_HELMET.get() || CuriosCompat.hasCurio(livingEntity, TogesItems.TOGE_HELMET.get());
            if (!livingEntity.level().isClientSide()) {
                if (!damagesource.is(DamageTypes.GENERIC_KILL) && amount > (float) TogesConfig.TOGEHelmetDamageCap) {
                    if (helmet) {
                        event.setNewDamage((float) TogesConfig.TOGEHelmetDamageCap);
                    }
                }
            }
        }
    }
}
