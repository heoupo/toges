package com.woupeolih.toges.event;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.init.TogesMobEffects;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Toges.MODID)
public class EffectEvent {
    private static final Set<UUID> PENDING_LIGHTNINGSTONE_CHARGE_DOWNGRADE = new HashSet<>();
    @SubscribeEvent
    public static void LightningstoneEastChargeVictimHurtEvent(LivingHurtEvent event) {
        DamageSource src = event.getSource();
        Entity victim   = event.getEntity();
        Entity attacker = src.getEntity();
        Entity direct   = src.getDirectEntity();
        float amount    = event.getAmount();

        if (victim.level().isClientSide) return;
        if (event.isCanceled()) return;

        if (!(attacker instanceof LivingEntity livingAttacker)) return;
        if (livingAttacker != direct) return;
        if (AttackFind.FindCanNotAttack(livingAttacker, victim)) return;

        MobEffect effectType = TogesMobEffects.LIGHTNINGSTONE_BEAST_CHARGE.get();
        MobEffectInstance effect = livingAttacker.getEffect(effectType);
        if (effect == null) return;

        int amplifier = effect.getAmplifier();
        int effectLevel = amplifier + 1;
        
        event.setAmount((float) (amount * (1 + effectLevel * 3.3)));

        PENDING_LIGHTNINGSTONE_CHARGE_DOWNGRADE.add(livingAttacker.getUUID());
    }
    @SubscribeEvent
    public static void LightningstoneEastChargeDowngradeTick(LivingEvent.LivingTickEvent event) {
        LivingEntity living = event.getEntity();
        if (living.level().isClientSide) return;
        if (!PENDING_LIGHTNINGSTONE_CHARGE_DOWNGRADE.remove(living.getUUID())) return;

        MobEffect effectType = TogesMobEffects.LIGHTNINGSTONE_BEAST_CHARGE.get();
        MobEffectInstance effect = living.getEffect(effectType);
        if (effect == null) return;

        int amplifier = effect.getAmplifier();
        int newAmplifier = amplifier - 1;
        if (newAmplifier < 0) {
            living.removeEffect(effectType);
        } else {
            int duration    = effect.getDuration();
            boolean ambient = effect.isAmbient();
            boolean visible = effect.isVisible();
            boolean showIcon = effect.showIcon();

            living.removeEffect(effectType);
            living.addEffect(new MobEffectInstance(
                    effectType, duration, newAmplifier, ambient, visible, showIcon));
        }
    }
    @SubscribeEvent
    public static void LightningstoneEastChargeHurtEvent(LivingHurtEvent event) {
        DamageSource src = event.getSource();
        Entity victim   = event.getEntity();
        float amount    = event.getAmount();
        MobEffect effectType = TogesMobEffects.LIGHTNINGSTONE_BEAST_CHARGE.get();
        if (!(victim instanceof LivingEntity livingVictim)) return;
        MobEffectInstance effect = livingVictim.getEffect(effectType);
        if (effect != null&&!src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setAmount(amount*0.5f);
        }
    }
}
