package com.woupeolih.toges.init;

import com.mojang.serialization.Codec;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.world.biome.TogesBiomeSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class TogesBiomeSources {
	public static final DeferredRegister<Codec<? extends BiomeSource>> BIOME_SOURCES =
			DeferredRegister.create(Registries.BIOME_SOURCE, Toges.MODID);

	public static final RegistryObject<Codec<TogesBiomeSource>> TOGES =
			BIOME_SOURCES.register("toges", () -> TogesBiomeSource.CODEC);

	public static void register(IEventBus bus) {
		BIOME_SOURCES.register(bus);
	}
}