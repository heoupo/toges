package com.woupeolih.toges.init;

import com.mojang.serialization.MapCodec;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.world.biome.TogesBiomeSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TogesBiomeSources {
	public static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
			DeferredRegister.create(Registries.BIOME_SOURCE, Toges.MODID);

	public static final DeferredHolder<MapCodec<? extends BiomeSource>, MapCodec<TogesBiomeSource>> TOGES =
			BIOME_SOURCES.register("toges", () -> TogesBiomeSource.CODEC);

	public static void register(IEventBus bus) {
		BIOME_SOURCES.register(bus);
	}
}
