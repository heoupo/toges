package com.woupeolih.toges.client;

import com.woupeolih.toges.Toges;
import com.google.common.reflect.TypeToken;
import com.woupeolih.toges.client.layer.GlowOtherBodyLayer;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.SigmaPigEntity;
import com.woupeolih.toges.entity.boss.in.IScreenShakeEntity;
import com.woupeolih.toges.entity.boss.toge.TogeBaseEntity;
import com.woupeolih.toges.entity.summoned.MuscleLightningstoneCubeWingEntity;
import com.woupeolih.toges.init.TogesEntityRenderers;
import com.woupeolih.toges.init.TogesRenderType;
import com.woupeolih.toges.util.TogeGlow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 客户端入口（由 {@code Toges} 构造器在客户端调用 {@link #register(IEventBus)}）。
 * <p>
 * 26.4.1 变化：
 * <ul>
 *   <li>自定义发光 RenderType 的自定义 RenderPipeline 通过 mod bus 的
 *       {@link net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent} 预编译
 *       （{@link TogesRenderType#registerRenderPipelines}）。</li>
 *   <li>{@code EntityRenderersEvent.RegisterRenderers} 已移除 → 交给
 *       {@link TogesEntityRenderers#register(IEventBus)}（DependentDeferredRegister 注册进客户端注册表）。</li>
 *   <li>维度天空注册表：向 {@code NeoForgeClientRegistries.CUSTOM_SKYBOX_RENDERER} 注册
 *       {@code toges:toges} → {@link TogesDimensionSpecialEffects}（旧 DimensionSpecialEffects 已删除）。</li>
 *   <li>旧 {@code RenderLevelStageEvent.Stage.AFTER_PARTICLES} 里调用
 *       {@code RenderSystem.defaultBlendFunc()} 的全局混合状态重置已删除：RenderPearl 的混合状态属于各自的
 *       RenderPipeline / RenderType，不再有可全局重置的 GL 混合状态，因此该监听器整体移除（震屏与 tick 逻辑不变）。</li>
 * </ul>
 */
public final class TogesClient {

    private static final Identifier TOGE_GLOW_LOCATION =
            Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge_necromancer_glow.png");
    private static final Map<UUID, Integer> LAST_SHAKE_TRIGGER = new HashMap<>();
    private static long localShakeUntilMs = 0L;
    private static float currentShakeIntensity = 0f;

    private TogesClient() {
    }

    public static void register(IEventBus modBus) {
        // 客户端事件（游戏总线）
        NeoForge.EVENT_BUS.addListener(TogesClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(TogesClient::onComputeCameraAngles);
        NeoForge.EVENT_BUS.addListener(TogesClient::onRenderNameTag);

        // mod 总线：自定义 RenderPipeline 预编译、客户端注册表条目、实体渲染器
        modBus.addListener(TogesRenderType::registerRenderPipelines);
        modBus.addListener(TogesClient::onRegister);
        modBus.addListener(TogesClient::onRegisterRenderStateModifiers);
        modBus.addListener(TogesClient::onAddLayers);
        TogesEntityRenderers.register(modBus);
    }

    // ------------------------------------------------------------------
    // Glow state / glow layer: official NeoForge events instead of Mixins.
    // ------------------------------------------------------------------

    /**
     * Runs after vanilla extraction for every LivingEntityRenderer subclass (including player and
     * all custom renderers). Stores the glow flag in the render state's context data; no Mixin
     * into EntityRenderState is required.
     */
    private static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(
                new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
                TogesClient::modifyRenderState);
    }

    private static void modifyRenderState(LivingEntity entity, LivingEntityRenderState state) {
        boolean glow = TogeGlow.isGlowing(entity);
        state.setRenderData(TogesRenderData.TOGE_GLOW, glow);
        if (state instanceof TogesHumanoidRenderState humanoid) {
            humanoid.togeGlow = glow;
            if (entity instanceof SigmaPigEntity) {
                humanoid.armorScaleKind = 1;
            } else if (entity instanceof MuscleLightningstoneCubeWingEntity) {
                humanoid.armorScaleKind = 2;
            }
        }
    }

    /**
     * Fired after all entity/player renderers are built. Adds the glow layer to every living
     * renderer (including players and vanilla mobs) using the public
     * {@link LivingEntityRenderer#addLayer} API - replacing LivingEntityRendererMixin.
     */
    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (var type : event.getEntityTypes()) {
            EntityRenderer<?, ?> renderer = event.getRenderer(type);
            if (renderer instanceof LivingEntityRenderer<?, ?, ?> living) {
                addGlowLayer(living);
            }
        }
        for (var skin : event.getSkins()) {
            var playerRenderer = event.getPlayerRenderer(skin);
            if (playerRenderer != null) {
                addGlowLayer(playerRenderer);
            }
            var mannequinRenderer = event.getMannequinRenderer(skin);
            if (mannequinRenderer != null) {
                addGlowLayer(mannequinRenderer);
            }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addGlowLayer(LivingEntityRenderer renderer) {
        renderer.addLayer(new GlowOtherBodyLayer(renderer, TOGE_GLOW_LOCATION));
    }

    /**
     * Generic mobs / players do not have a per-class getTypeName() hook; RenderNameTagEvent gives
     * us the same "无敌宇宙" prefix on their nameplates without a LivingEntity Mixin.
     * TogeBaseEntity/SigmaPigEntity already apply the prefix in their own getTypeName override.
     */
    private static void onRenderNameTag(RenderNameTagEvent.CanRender event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity living) || living.hasCustomName() || !TogeGlow.isGlowing(living)) {
            return;
        }
        if (living instanceof TogeBaseEntity || living instanceof SigmaPigEntity) {
            return;
        }
        Component original = event.getOriginalContent();
        if (original != null && !TogeGlow.hasPrefix(original)) {
            event.setContent(TogeGlow.withPrefix(original));
        }
    }

    /**
     * 26.4.1：实体/方块实体渲染器现在注册在客户端注册表里，通过 {@code RegisterEvent} 按 registry key 注册。
     * 这里注册自定义天空盒渲染器（{@code NeoForgeClientRegistries.Keys.CUSTOM_SKYBOX_RENDERER}）。
     */
    private static void onRegister(RegisterEvent event) {
        event.register(NeoForgeClientRegistries.Keys.CUSTOM_SKYBOX_RENDERER,
                Identifier.fromNamespaceAndPath(Toges.MODID, "toges"),
                TogesDimensionSpecialEffects::new);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            LAST_SHAKE_TRIGGER.clear();
            localShakeUntilMs = 0L;
            currentShakeIntensity = 0f;
            return;
        }

        // 26.4: sky texture upload must happen outside the active render pass.
        SkyRenderer.preloadTextures();

        Player player = mc.player;
        long now = System.currentTimeMillis();

        Map<UUID, Integer> current = new HashMap<>();

        for (Entity e : mc.level.getEntities(player, player.getBoundingBox().inflate(20))) {
            if (!(e instanceof IScreenShakeEntity shaker)) continue;

            UUID id = e.getUUID();
            int val = shaker.getShakeTrigger();
            Integer last = LAST_SHAKE_TRIGGER.get(id);

            if (last != null && val != last) {
                long until = now + shaker.getShakeDurationMs();
                if (until > localShakeUntilMs) {
                    localShakeUntilMs = until;
                    currentShakeIntensity = shaker.getShakeIntensity();
                }
            }
            current.put(id, val);
        }

        LAST_SHAKE_TRIGGER.clear();
        LAST_SHAKE_TRIGGER.putAll(current);
    }

    private static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        long now = System.currentTimeMillis();
        if (localShakeUntilMs > now && currentShakeIntensity > 0f) {
            float yawOffset   = (float)(Math.random() - 0.5) * 2.0f * currentShakeIntensity;
            float pitchOffset = (float)(Math.random() - 0.5) * 2.0f * currentShakeIntensity;
            event.setYaw(event.getYaw() + yawOffset);
            event.setPitch(event.getPitch() + pitchOffset);
        }
    }
}
