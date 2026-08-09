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
}
