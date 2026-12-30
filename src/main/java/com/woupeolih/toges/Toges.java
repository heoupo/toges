package com.woupeolih.toges;

import com.woupeolih.toges.client.TogesClient;
import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.*;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(Toges.MODID)
public class Toges
{
    public static final String MODID = "toges";
    private static final Logger LOGGER = LogUtils.getLogger();
    public Toges(IEventBus modEventBus, ModContainer modContainer) {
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
        TogesBiomeSources.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, TogesConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, TogesConfig.CLIENT_SPEC);
    }
}
