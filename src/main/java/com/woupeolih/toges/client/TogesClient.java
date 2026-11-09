package com.woupeolih.toges.client;

import com.woupeolih.toges.entity.boss.in.IScreenShakeEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TogesClient {

    private static final Map<UUID, Integer> LAST_SHAKE_TRIGGER = new HashMap<>();
    private static long localShakeUntilMs = 0L;
    private static float currentShakeIntensity = 0f;

    public static void register(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.addListener(TogesClient::onComputeCameraAngles);
    }



    private static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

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

        if (localShakeUntilMs > now && currentShakeIntensity > 0f) {
            float yawOffset   = (float)(Math.random() - 0.5) * 2.0f * currentShakeIntensity;
            float pitchOffset = (float)(Math.random() - 0.5) * 2.0f * currentShakeIntensity;
            event.setYaw(event.getYaw() + yawOffset);
            event.setPitch(event.getPitch() + pitchOffset);
        }
    }
}
