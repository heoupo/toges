package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TogesParticleTypes {
	public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Toges.MODID);
	public static final RegistryObject<SimpleParticleType> TOGE_SUMMON = REGISTRY.register("toge_summon", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> LIGHTNINGSTONE_SUMMON = REGISTRY.register("lightningstone_summon", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE = REGISTRY.register("lightningstone_east_beast_shockwave", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> LIGHTNINGSTONE_EAST_BEAST_SHOCKWAVE_OUT = REGISTRY.register("lightningstone_east_beast_shockwave_out", () -> new SimpleParticleType(true));
	public static final RegistryObject<SimpleParticleType> LIGHTNINGSTONE_EAST_BEAST_SOUND_SHOCKWAVE = REGISTRY.register("lightningstone_east_beast_sound_shockwave", () -> new SimpleParticleType(true));
}
