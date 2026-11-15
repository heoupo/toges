package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.effect.LightningstoneEastChargeMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TogesMobEffects {
	public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Toges.MODID);
	public static final RegistryObject<MobEffect> LIGHTNINGSTONE_BEAST_CHARGE = REGISTRY.register("lightningstone_east_charge", () -> new LightningstoneEastChargeMobEffect()
			.addAttributeModifier(Attributes.ATTACK_DAMAGE, "F20F817D-EC68-4AD5-8FA8-81899BA29893", 3, AttributeModifier.Operation.ADDITION));
}