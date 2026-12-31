package com.woupeolih.toges.event;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.entity.boss.in.IBossEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = Toges.MODID)
public class BossAboutEvent {
	@SubscribeEvent
	public static void BossHurt(LivingDamageEvent.Pre event) {
		Entity entity = event.getSource().getEntity();
		float damage = event.getNewDamage();
		if (entity instanceof LivingEntity bossAttacker) {
			//百分比伤害
			//系列
			if (bossAttacker instanceof IBossEntity tBoss) {
				if (tBoss.ThasPercentageDamage() && damage > 0) {
					float damageAdd = tBoss.TPercentageDamage(event.getSource());
					if (bossAttacker.getAttribute(Attributes.ATTACK_DAMAGE) != null &&
							event.getNewDamage() < bossAttacker.getAttributeValue(Attributes.ATTACK_DAMAGE) / 0.75f) {
						damageAdd = (float) Math.max(damageAdd / 5, damageAdd * event.getNewDamage() / bossAttacker.getAttributeValue(Attributes.ATTACK_DAMAGE));
					}
					damage = damage + (damageAdd / 100 * event.getEntity().getMaxHealth());
				}
			}
		}

		LivingEntity boss = event.getEntity();
		if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !isInvulnerableTo(boss, event.getSource())) {
			//限伤
			//系列
			if (boss instanceof IBossEntity tBoss) {
				if (tBoss.ThasDamageCap()) {
					if (damage > tBoss.TDamageCap(event.getSource(), entity)) {
						damage = tBoss.TDamageCap(event.getSource(), entity);
					}
				}
			}
		}
		event.setNewDamage(damage);
	}
	@SubscribeEvent
	public static void BossDamage(LivingDamageEvent.Pre event) {
		Entity entity = event.getSource().getEntity();
		float damage = event.getNewDamage();
		LivingEntity boss = event.getEntity();
		if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !isInvulnerableTo(boss, event.getSource())) {
			//限伤
			//系列
			if (boss instanceof IBossEntity tBoss) {
				if (tBoss.ThasDamageCap()) {
					if (damage > tBoss.TDamageCap(event.getSource(), entity)) {
						damage = tBoss.TDamageCap(event.getSource(), entity);
					}
				}
			}
		}
		event.setNewDamage(damage);
	}

	private static boolean isInvulnerableTo(LivingEntity boss, net.minecraft.world.damagesource.DamageSource source) {
		return boss.level() instanceof ServerLevel serverLevel && boss.isInvulnerableTo(serverLevel, source);
	}
}
