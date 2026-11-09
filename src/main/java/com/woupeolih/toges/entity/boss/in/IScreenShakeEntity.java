package com.woupeolih.toges.entity.boss.in;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;

public interface IScreenShakeEntity {

    float DEFAULT_SHAKE_INTENSITY = 0.35f;

    long DEFAULT_SHAKE_DURATION_MS = 500L;

    double DEFAULT_SHAKE_RANGE = 20.0D;

    EntityDataAccessor<Integer> getShakeTriggerData();

    default int getShakeTrigger() {
        return self().getEntityData().get(getShakeTriggerData());
    }

    default void requestShake() {
        SynchedEntityData data = self().getEntityData();
        EntityDataAccessor<Integer> accessor = getShakeTriggerData();
        data.set(accessor, data.get(accessor) + 1);
    }

    default float getShakeIntensity() {
        return DEFAULT_SHAKE_INTENSITY;
    }

    default long getShakeDurationMs() {
        return DEFAULT_SHAKE_DURATION_MS;
    }

    default double getShakeRange() {
        return DEFAULT_SHAKE_RANGE;
    }

    private Entity self() {
        return (Entity) this;
    }
}
