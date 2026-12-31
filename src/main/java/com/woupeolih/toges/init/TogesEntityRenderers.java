package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.renderer.*;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

/**
 * 26.4.1 RenderPearl 管线移植：
 * {@code EntityRenderersEvent.RegisterRenderers} 已随旧版客户端注册表一起移除。26.4.1 的实体/方块实体渲染器
 * 注册进内置客户端注册表 {@code ClientRegistries.ENTITY_RENDERER} / {@code BLOCK_ENTITY_RENDERER}，
 * 键为对应 EntityType / BlockEntityType 的同名 Identifier。
 * 这里用 NeoForge 的 {@link DependentDeferredRegister}（普通 DeferredRegister 的客户端依赖版，
 * 自动按公共 registry 的 holder 解析名字并监听 RegisterEvent）。
 * <p>
 * 入口由 {@code TogesClient.register(IEventBus)} 调用（mod bus）。
 */
public final class TogesEntityRenderers {
    private static final DependentDeferredRegister.EntityRenderers RENDERERS =
            DependentDeferredRegister.createEntityRenderers(Toges.MODID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(Toges.MODID);

    private TogesEntityRenderers() {
    }

    public static void register(IEventBus modBus) {
        RENDERERS.register(modBus);
        BLOCK_ENTITY_RENDERERS.register(modBus);

        BLOCK_ENTITY_RENDERERS.registerRenderer(TogesBlockEntities.ABASE_SKULL_BLOCK, SkullBlockRenderer::new);

        RENDERERS.registerRenderer(TogesEntityType.TOGE, TogeRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.TOGE_NECROMANCER, TogeNecromancerRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.LIGHTNINGSTONE_EAST_BEAST, LightningstoneEastBeastRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.SIGMA_PIG, SigmaPigRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.ALPHA_COW, AlphaCowRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.CHAD_WOLF, ChadWolfRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.ROTSPITE, RotspiteRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.CHUCKLESKULL, ChuckleskullRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.ARMORED_SPITE, ArmoredSpiteRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.CHUCKLE_VANGUARD, ChuckleVanguardRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.TEMPERED_ROTSPITE, TemperedRotspiteRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.TEMPERED_CHUCKLESKULL, TemperedChuckleskullRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.TEMPERED_ARMORED_SPITE, TemperedArmoredSpiteRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.TEMPERED_CHUCKLE_VANGUARD, TemperedChuckleVanguardRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.MUSCLE_LIGHTNINGSTONE_CUBE_WING, MuscleLightningstoneCubeWingRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER, LightningstoneEastWestSouthNorthDispenserRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM, LightningstoneEastWestSouthNorthDispenserGolemRenderer::new);

        RENDERERS.registerRenderer(TogesEntityType.TOGE_NECROMANCER_BULLET, TogeNecromancerBulletRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.LIGHTNINGSTONE_ELECTRICITY_RING, LightningstoneElectricityRingRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.ROLLING_EAST_LIGHTNINGSTONE, RollingEastLightningstoneEntityRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.ROLLING_EAST_LIGHTNINGSTONE_MUD, RollingEastLightningstoneMudEntityRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.LIGHTNINGSTONE_BEAM, LightningstoneBeamRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.LIGHTNINGSTONE_THUNDER_BALL, LightningstoneThunderBallRenderer::new);
        RENDERERS.registerRenderer(TogesEntityType.LIGHTNINGSTONE_MINE, LightningstoneMineEntityRenderer::new);
    }
}
