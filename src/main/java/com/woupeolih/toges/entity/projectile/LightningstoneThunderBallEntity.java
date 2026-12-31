package com.woupeolih.toges.entity.projectile;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class LightningstoneThunderBallEntity extends AbstractHurtingProjectile {
    public LightningstoneThunderBallEntity(EntityType<? extends LightningstoneThunderBallEntity> entityType, Level level) {
        super(entityType, level);
    }
    private final List<TrailPoint> trailPoints = new ArrayList();
    public double spellDamage = 1;
    public int life = 0;

    public LightningstoneThunderBallEntity(double spellDamage, Level level, LivingEntity livingEntity, double d, double d2, double d3) {
        super(TogesEntityType.LIGHTNINGSTONE_THUNDER_BALL.get(), livingEntity, new Vec3(d, d2, d3), level);
        this.spellDamage = spellDamage;
    }
    @Override
    public void tick() {
        this.noPhysics = true;
        Vec3 prev = this.position();          // tick 开始的位置
        super.tick();                          // 实体移动
        Vec3 now = this.position();            // tick 结束的位置

        this.trailPoints.add(new TrailPoint(prev, now, this.life));

        int maxPoints = 40;
        while (this.trailPoints.size() > maxPoints) {
            this.trailPoints.remove(0);
        }
        //时间一到就玩消失
        if (this.life >= this.getMaxLife()) {
            this.discard();
        } else {
            ++this.life;
        }
    }
    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        if (this.level().isClientSide()) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) this.level();
        Entity entity = entityHitResult.getEntity();
        if (entity instanceof LivingEntity livingEntity
                && entity != this.getOwner()
                && this.getOwner() instanceof LivingEntity owner
                && AttackFind.FindCanNotAttack(owner, livingEntity)) {
            return;
        }
        if (entity instanceof LivingEntity livingEntity) {
            DamageSource damageSource = AttackFind.findDamageType(this, DamageTypes.LIGHTNING_BOLT, this, this.getOwner());
            DamageSource exdamageSource = AttackFind.findDamageType(this, DamageTypes.MAGIC, this, this.getOwner());
            if(!livingEntity.hurtServer(serverLevel, damageSource, (float) this.spellDamage)){
                livingEntity.hurtServer(serverLevel, exdamageSource, (float) this.spellDamage/2);
            };
            this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 3.0F, 1.0F);
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }

    protected boolean shouldBurn() {
        return false;
    }
    public int getMaxLife() {
        return 120;
    }
    @Override
    protected float getInertia() {
        return 1.0f;
    }

    public int beamLightI() {
        return 0x99f8ff;
    }
    public int beamLightII() {
        return 0xd6ffff;
    }
    public int beamLightIII() {
        return 0x63c3ff;
    }
    public Identifier TextureLocation() {
        return Identifier.fromNamespaceAndPath(Toges.MODID,
                "textures/entity/projectiles/lightningstone_thunder_ball.png");
    }
    public List<TrailPoint> getTrailPoints() {
        return this.trailPoints;
    }
    public static class TrailPoint {
        public final Vec3 prevPosition;
        public final Vec3 position;
        public final int createdAt;

        public TrailPoint(Vec3 prevPosition, Vec3 position, int tick) {
            this.prevPosition = prevPosition;
            this.position = position;
            this.createdAt = tick;
        }

        public Vec3 getPosition(float partialTick) {
            return this.prevPosition.lerp(this.position, (double)partialTick);
        }
    }
}
