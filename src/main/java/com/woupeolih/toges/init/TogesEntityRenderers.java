package com.woupeolih.toges.init;

import com.woupeolih.toges.client.renderer.*;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TogesEntityRenderers {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TogesBlockEntities.ABASE_SKULL_BLOCK.get(), SkullBlockRenderer::new);

        event.registerEntityRenderer(TogesEntityType.TOGE.get(), TogeRenderer::new);
        event.registerEntityRenderer(TogesEntityType.TOGE_NECROMANCER.get(), TogeNecromancerRenderer::new);
        event.registerEntityRenderer(TogesEntityType.LIGHTINGSTONE_EAST_BEAST.get(), LightingstoneEastBeastRenderer::new);
        event.registerEntityRenderer(TogesEntityType.SIGMA_PIG.get(), SigmaPigRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ALPHA_COW.get(), AlphaCowRenderer::new);
        event.registerEntityRenderer(TogesEntityType.CHAD_WOLF.get(), ChadWolfRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ROTSPITE.get(), RotspiteRenderer::new);
        event.registerEntityRenderer(TogesEntityType.CHUCKLESKULL.get(), ChuckleskullRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ARMORED_SPITE.get(), ArmoredSpiteRenderer::new);
        event.registerEntityRenderer(TogesEntityType.CHUCKLE_VANGUARD.get(), ChuckleVanguardRenderer::new);
        event.registerEntityRenderer(TogesEntityType.MUSCLE_LIGHTINGSTONE_CUBE_WING.get(), MuscleLightingstoneCubeWingRenderer::new);

        event.registerEntityRenderer(TogesEntityType.TOGE_NECROMANCER_BULLET.get(), TogeNecromancerBulletRenderer::new);
        event.registerEntityRenderer(TogesEntityType.LIGHTINGSTONE_ELECTRICITY_RING.get(), LightingstoneElectricityRingRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ROLLING_EAST_LIGHTINGSTONE.get(), RollingEastLightingstoneEntityRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ROLLING_EAST_LIGHTINGSTONE_MUD.get(), RollingEastLightingstoneMudEntityRenderer::new);
    }
}
