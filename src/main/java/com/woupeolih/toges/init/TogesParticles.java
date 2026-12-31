package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.particle.InShockwaveParticle;
import com.woupeolih.toges.client.particle.LightningstoneSummonParticle;
import com.woupeolih.toges.client.particle.ReachAttackParticle;
import com.woupeolih.toges.client.particle.SoundShockwaveParticle;
import com.woupeolih.toges.client.particle.TogeSummonParticle;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * 26.4.1 registration.
 *
 * <p>{@code RegisterParticleProvidersEvent} was removed in 26.4.1: particle providers are now
 * entries in the client registry {@link ClientRegistries#PARTICLE_PROVIDER}, keyed by the particle
 * type id (same pattern as entity / block-entity renderers). They are registered from a
 * {@link RegisterEvent} listener; sprite-set providers still go through
 * {@link ParticleResources#instantiateSpriteParticleRegistration} so the particle JSON sprite
 * lists are wired to the {@code SpriteSet}.</p>
 *
 * <p>Custom geometry particles ({@code TogeSummonParticle}/{@code LightningstoneSummonParticle})
 * only get a group key from {@code getGroup()}; their {@code ParticleGroup} is provided by
 * {@link TogeParticleRenderTypes.GeometryGroup} and registered through
 * {@link RegisterParticleGroupsEvent}.</p>
 */
@EventBusSubscriber(modid = Toges.MODID, value = Dist.CLIENT)
public class TogesParticles {
	@SubscribeEvent
	public static void registerParticleGroups(RegisterParticleGroupsEvent event) {
		event.register(TogeParticleRenderTypes.CUSTOM_GEOMETRY, TogeParticleRenderTypes.GeometryGroup::new);
	}

	@SubscribeEvent
	public static void registerParticles(RegisterEvent event) {
		event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
			helper.register(id("toge_summon"), new TogeSummonParticle.Provider());
			helper.register(id("lightningstone_summon"), new LightningstoneSummonParticle.Provider());
			helper.register(
					id("lightningstone_east_beast_shockwave"),
					ParticleResources.instantiateSpriteParticleRegistration(
							TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE.get(),
							InShockwaveParticle.Provider::new
					)
			);
			helper.register(
					id("lightningstone_east_beast_shockwave_out"),
					ParticleResources.instantiateSpriteParticleRegistration(
							TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE_OUT.get(),
							ReachAttackParticle::provider
					)
			);
			helper.register(
					id("lightningstone_east_beast_sound_shockwave"),
					ParticleResources.instantiateSpriteParticleRegistration(
							TogesParticleTypes.LIGHTNINGSTONE_EAST_BEAST_SOUND_SHOCKWAVE.get(),
							SoundShockwaveParticle.Provider::new
					)
			);
		});
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(Toges.MODID, path);
	}
}
