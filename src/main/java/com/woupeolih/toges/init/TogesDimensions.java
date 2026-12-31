package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public class TogesDimensions {
    public static final ResourceKey<Level> TOGES = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(Toges.MODID, "toges"));
}
