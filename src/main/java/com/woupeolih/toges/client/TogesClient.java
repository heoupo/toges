package com.woupeolih.toges.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.woupeolih.toges.entity.boss.in.IScreenShakeEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TogesClient {

    private static final Map<UUID, Integer> LAST_SHAKE_TRIGGER = new HashMap<>();
    private static long localShakeUntilMs = 0L;
    private static float currentShakeIntensity = 0f;

    public static void register(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(TogesClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(TogesClient::onComputeCameraAngles);
        NeoForge.EVENT_BUS.addListener(TogesClient::onRenderLevelStage);
    }

    /**
     * The shockwave particle render type sets additive blending in begin(), and 1.21.1's
     * ParticleRenderType has no end() callback. Restore vanilla's blend function right after
     * particles are drawn so other world-rendering stages do not inherit additive blending.
     */
    private static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            RenderSystem.defaultBlendFunc();
        }
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            LAST_SHAKE_TRIGGER.clear();
            localShakeUntilMs = 0L;
            currentShakeIntensity = 0f;
            return;
        }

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
