package com.woupeolih.toges.event;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.entity.boss.in.IBossEntity;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Toges.MODID)
public class BossAboutEvent {
	@SubscribeEvent
	public static void BossHurt(LivingHurtEvent event) {
		Entity entity = event.getSource().getEntity();
		float damage = event.getAmount();
		if (entity instanceof LivingEntity bossAttacker) {
			//百分比伤害
			//系列
			if (bossAttacker instanceof IBossEntity tBoss) {
				if (tBoss.ThasPercentageDamage() && damage > 0) {
					float damageAdd = tBoss.TPercentageDamage(event.getSource());
					if (bossAttacker.getAttribute(Attributes.ATTACK_DAMAGE) != null &&
							event.getAmount() < bossAttacker.getAttributeValue(Attributes.ATTACK_DAMAGE) / 0.75f) {
						damageAdd = (float) Math.max(damageAdd / 5, damageAdd * event.getAmount() / bossAttacker.getAttributeValue(Attributes.ATTACK_DAMAGE));
					}
					damage = damage + (damageAdd / 100 * event.getEntity().getMaxHealth());
				}
			}
		}

		LivingEntity boss = event.getEntity();
		if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !boss.isInvulnerableTo(event.getSource())) {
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
		event.setAmount(damage);
	}
	@SubscribeEvent
	public static void BossDamage(LivingDamageEvent event) {
		Entity entity = event.getSource().getEntity();
		float damage = event.getAmount();
		LivingEntity boss = event.getEntity();
		if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !boss.isInvulnerableTo(event.getSource())) {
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
		event.setAmount(damage);
	}
}
