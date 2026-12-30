package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TogesParticleTypes {
	public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, Toges.MODID);
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> TOGE_SUMMON = REGISTRY.register("toge_summon", () -> new SimpleParticleType(true));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LIGHTNINGSTONE_SUMMON = REGISTRY.register("lightningstone_summon", () -> new SimpleParticleType(true));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE = REGISTRY.register("lightningstone_east_beast_shockwave", () -> new SimpleParticleType(true));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE_OUT = REGISTRY.register("lightningstone_east_beast_shockwave_out", () -> new SimpleParticleType(true));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LIGHTNINGSTONE_EAST_BEAST_SOUND_SHOCKWAVE = REGISTRY.register("lightningstone_east_beast_sound_shockwave", () -> new SimpleParticleType(true));
}
