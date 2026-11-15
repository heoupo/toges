package com.woupeolih.toges.goal;

import com.woupeolih.toges.entity.boss.LightningstoneEastBeastEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class LightningstoneEastSleepLockGoal extends Goal {

    private final LightningstoneEastBeastEntity beast;

    public LightningstoneEastSleepLockGoal(LightningstoneEastBeastEntity beast) {
        this.beast = beast;
        this.setFlags(EnumSet.allOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        return this.beast.IsSleeping() || this.beast.getWakeTick() > 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.beast.getNavigation().stop();
        this.beast.setDeltaMovement(0, this.beast.getDeltaMovement().y, 0);
    }

    @Override
    public void tick() {
    }
}
