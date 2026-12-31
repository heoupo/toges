package com.woupeolih.toges;

import com.woupeolih.toges.client.TogesClient;
import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.*;
import com.woupeolih.toges.util.TogeGlow;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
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
        TogesAttachments.REGISTRY.register(modEventBus);
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            TogesClient.register(modEventBus);
        }
        // Non-Mixin player name prefix (old LivingEntityMixin#getTypeName also prefixed players).
        NeoForge.EVENT_BUS.addListener(Toges::onPlayerNameFormat);
        NeoForge.EVENT_BUS.addListener(Toges::onPlayerTabListNameFormat);
        TogesBiomeSources.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.LOCAL, TogesConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, TogesConfig.CLIENT_SPEC);
    }

    private static void onPlayerNameFormat(PlayerEvent.NameFormat event) {
        Player player = event.getEntity();
        if (TogeGlow.isGlowing(player) && !TogeGlow.hasPrefix(event.getDisplayname())) {
            event.setDisplayname(TogeGlow.withPrefix(event.getDisplayname()));
        }
    }

    private static void onPlayerTabListNameFormat(PlayerEvent.TabListNameFormat event) {
        ServerPlayer player = event.getEntity();
        if (!TogeGlow.isGlowing(player)) {
            return;
        }
        Component current = event.getDisplayName();
        if (current == null) {
            current = Component.literal(player.getName().getString());
        }
        if (!TogeGlow.hasPrefix(current)) {
            event.setDisplayName(TogeGlow.withPrefix(current));
        }
    }
}
