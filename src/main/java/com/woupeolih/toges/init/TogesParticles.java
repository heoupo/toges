package com.woupeolih.toges.init;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.client.particle.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class TogesParticles {
	@SubscribeEvent
	public static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpecial(TogesParticleTypes.TOGE_SUMMON.get(), new TogeSummonParticle.Provider());
		event.registerSpecial(TogesParticleTypes.LIGHTNINGSTONE_SUMMON.get(), new LightningstoneSummonParticle.Provider());
		event.registerSpriteSet(TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE.get(), InShockwaveParticle.Provider::new);
		event.registerSpriteSet(TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE_OUT.get(), ReachAttackParticle::provider);
		event.registerSpriteSet(TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SOUND_SHOCKWAVE.get(), SoundShockwaveParticle.Provider::new);
	}
}