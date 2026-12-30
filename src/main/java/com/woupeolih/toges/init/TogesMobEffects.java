package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.effect.LightningstoneEastChargeMobEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TogesMobEffects {
	public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, Toges.MODID);
	public static final DeferredHolder<MobEffect, MobEffect> LIGHTNINGSTONE_BEAST_CHARGE = REGISTRY.register("lightningstone_east_charge", () -> new LightningstoneEastChargeMobEffect()
			.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath(Toges.MODID, "lightningstone_east_charge_attack_damage"), 3.0D, AttributeModifier.Operation.ADD_VALUE));
}
