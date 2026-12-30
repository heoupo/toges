package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class TogesDimensions {
    public static final ResourceKey<Level> TOGES = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(Toges.MODID, "toges"));
}
