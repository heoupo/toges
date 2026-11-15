package com.woupeolih.toges;

import com.woupeolih.toges.client.TogesClient;
import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.*;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(Toges.MODID)
public class Toges
{
    public static final String MODID = "toges";
    private static final Logger LOGGER = LogUtils.getLogger();
    public Toges() {
        final IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        TogesBlocks.REGISTRY.register(modEventBus);
        TogesBlockEntities.REGISTRY.register(modEventBus);
        TogesItems.REGISTRY.register(modEventBus);
        TogesTabs.REGISTRY.register(modEventBus);
        TogesEntityType.REGISTRY.register(modEventBus);
        TogesParticleTypes.REGISTRY.register(modEventBus);
        TogesMobEffects.REGISTRY.register(modEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TogesClient.register(modEventBus);
        }
        TogesBiomeSources.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TogesConfig.COMMON_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, TogesConfig.CLIENT_SPEC);
        MinecraftForge.EVENT_BUS.register(this);
    }
}
