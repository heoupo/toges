package com.woupeolih.toges.effect;

import net.minecraft.world.effect.MobEffectCategory;

public class LightningstoneEastChargeMobEffect extends BaseMobEffect {
	public LightningstoneEastChargeMobEffect() {
		super(MobEffectCategory.BENEFICIAL, -6538239);
	}

	@Override
	public String getDescriptionId() {
		return "effect.toges.lightningstone_east_charge";
	}
}
