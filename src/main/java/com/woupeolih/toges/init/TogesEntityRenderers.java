package com.woupeolih.toges.init;

import com.woupeolih.toges.client.renderer.*;
import com.woupeolih.toges.entity.summoned.TemperedRotspiteEntity;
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
        event.registerEntityRenderer(TogesEntityType.LIGHTNINGSTONE_EAST_BEAST.get(), LightningstoneEastBeastRenderer::new);
        event.registerEntityRenderer(TogesEntityType.SIGMA_PIG.get(), SigmaPigRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ALPHA_COW.get(), AlphaCowRenderer::new);
        event.registerEntityRenderer(TogesEntityType.CHAD_WOLF.get(), ChadWolfRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ROTSPITE.get(), RotspiteRenderer::new);
        event.registerEntityRenderer(TogesEntityType.CHUCKLESKULL.get(), ChuckleskullRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ARMORED_SPITE.get(), ArmoredSpiteRenderer::new);
        event.registerEntityRenderer(TogesEntityType.CHUCKLE_VANGUARD.get(), ChuckleVanguardRenderer::new);
        event.registerEntityRenderer(TogesEntityType.TEMPERED_ROTSPITE.get(), TemperedRotspiteRenderer::new);
        event.registerEntityRenderer(TogesEntityType.TEMPERED_CHUCKLESKULL.get(), TemperedChuckleskullRenderer::new);
        event.registerEntityRenderer(TogesEntityType.TEMPERED_ARMORED_SPITE.get(), TemperedArmoredSpiteRenderer::new);
        event.registerEntityRenderer(TogesEntityType.TEMPERED_CHUCKLE_VANGUARD.get(), TemperedChuckleVanguardRenderer::new);
        event.registerEntityRenderer(TogesEntityType.MUSCLE_LIGHTNINGSTONE_CUBE_WING.get(), MuscleLightningstoneCubeWingRenderer::new);
        event.registerEntityRenderer(TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER.get(), LightningstoneEastWestSouthNorthDispenserRenderer::new);
        event.registerEntityRenderer(TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM.get(), LightningstoneEastWestSouthNorthDispenserGolemRenderer::new);

        event.registerEntityRenderer(TogesEntityType.TOGE_NECROMANCER_BULLET.get(), TogeNecromancerBulletRenderer::new);
        event.registerEntityRenderer(TogesEntityType.LIGHTNINGSTONE_ELECTRICITY_RING.get(), LightningstoneElectricityRingRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ROLLING_EAST_LIGHTNINGSTONE.get(), RollingEastLightningstoneEntityRenderer::new);
        event.registerEntityRenderer(TogesEntityType.ROLLING_EAST_LIGHTNINGSTONE_MUD.get(), RollingEastLightningstoneMudEntityRenderer::new);
        event.registerEntityRenderer(TogesEntityType.LIGHTNINGSTONE_BEAM.get(), LightningstoneBeamRenderer::new);
        event.registerEntityRenderer(TogesEntityType.LIGHTNINGSTONE_THUNDER_BALL.get(), LightningstoneThunderBallRenderer::new);
        event.registerEntityRenderer(TogesEntityType.LIGHTNINGSTONE_MINE.get(), LightningstoneMineEntityRenderer::new);
    }
}
