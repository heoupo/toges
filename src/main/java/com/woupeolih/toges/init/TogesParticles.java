package com.woupeolih.toges.init;

import com.woupeolih.toges.client.particle.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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