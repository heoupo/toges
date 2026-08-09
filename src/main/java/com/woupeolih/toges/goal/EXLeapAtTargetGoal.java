package com.woupeolih.toges.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.phys.Vec3;

public class EXLeapAtTargetGoal extends LeapAtTargetGoal {
    private final float horizontalSpeed;
    private final float inertiaScale;
    private final Mob mob;
    private LivingEntity target;
    private final float yd;

    public EXLeapAtTargetGoal(Mob mob, float yd, float horizontalSpeed, float inertiaScale) {
        super(mob, yd);
        this.mob = mob;                     // 手动赋值
        this.target = null;
        this.horizontalSpeed = horizontalSpeed;
        this.inertiaScale = inertiaScale;
        this.yd = yd;
    }
    @Override
    public void start() {
        Vec3 $$0 = this.mob.getDeltaMovement();
        this.target = this.mob.getTarget();
        Vec3 $$1 = new Vec3(this.target.getX() - this.mob.getX(), (double)0.0F, this.target.getZ() - this.mob.getZ());
        if ($$1.lengthSqr() > 1.0E-7) {
            $$1 = $$1.normalize().scale(this.horizontalSpeed).add($$0.scale(this.inertiaScale));
        }

        this.mob.setDeltaMovement($$1.x, (double)this.yd, $$1.z);
    }
}
