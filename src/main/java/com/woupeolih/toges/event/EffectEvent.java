package com.woupeolih.toges.event;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.init.TogesMobEffects;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.core.Holder;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = Toges.MODID)
public class EffectEvent {
    private static final Set<UUID> PENDING_LIGHTNINGSTONE_CHARGE_DOWNGRADE = new HashSet<>();

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        PENDING_LIGHTNINGSTONE_CHARGE_DOWNGRADE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void LightningstoneEastChargeVictimHurtEvent(LivingDamageEvent.Pre event) {
        DamageSource src = event.getSource();
        Entity victim   = event.getEntity();
        Entity attacker = src.getEntity();
        Entity direct   = src.getDirectEntity();
        float amount    = event.getNewDamage();

        if (victim.level().isClientSide()) return;

        if (!(attacker instanceof LivingEntity livingAttacker)) return;
        if (livingAttacker != direct) return;
        if (AttackFind.FindCanNotAttack(livingAttacker, victim)) return;

        Holder<MobEffect> effectType = TogesMobEffects.LIGHTNINGSTONE_BEAST_CHARGE;
        MobEffectInstance effect = livingAttacker.getEffect(effectType);
        if (effect == null) return;

        int amplifier = effect.getAmplifier();
        int effectLevel = amplifier + 1;
        
        event.setNewDamage((float) (amount * (1 + effectLevel * 3.3)));

        PENDING_LIGHTNINGSTONE_CHARGE_DOWNGRADE.add(livingAttacker.getUUID());
    }
    @SubscribeEvent
    public static void LightningstoneEastChargeDowngradeTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living)) return;
        if (living.level().isClientSide()) return;
        if (!PENDING_LIGHTNINGSTONE_CHARGE_DOWNGRADE.remove(living.getUUID())) return;

        Holder<MobEffect> effectType = TogesMobEffects.LIGHTNINGSTONE_BEAST_CHARGE;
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
    public static void LightningstoneEastChargeHurtEvent(LivingDamageEvent.Pre event) {
        DamageSource src = event.getSource();
        Entity victim   = event.getEntity();
        float amount    = event.getNewDamage();
        Holder<MobEffect> effectType = TogesMobEffects.LIGHTNINGSTONE_BEAST_CHARGE;
        if (!(victim instanceof LivingEntity livingVictim)) return;
        MobEffectInstance effect = livingVictim.getEffect(effectType);
        if (effect != null && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setNewDamage(amount * 0.5f);
        }
    }
}
