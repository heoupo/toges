package com.woupeolih.toges.entity.projectile;

import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RollingEastLightningstoneMudEntity extends ThrowableProjectile {
    public static final EntityDataAccessor<Byte> ID_LOYALTY = SynchedEntityData.defineId(RollingEastLightningstoneMudEntity.class, EntityDataSerializers.BYTE);
    public static final EntityDataAccessor<Boolean> ID_FOIL = SynchedEntityData.defineId(RollingEastLightningstoneMudEntity.class, EntityDataSerializers.BOOLEAN);
    public double spellDamage = 1;
    public int life = 0;

    public RollingEastLightningstoneMudEntity(EntityType<? extends RollingEastLightningstoneMudEntity> entityType, Level level) {
        super(entityType, level);
    }

    public RollingEastLightningstoneMudEntity(double spellDamage, Level level, LivingEntity livingEntity) {
        super(TogesEntityType.ROLLING_EAST_LIGHTNINGSTONE_MUD.get(), livingEntity.getX(), livingEntity.getEyeY() - 0.1F, livingEntity.getZ(), level);
        this.setOwner(livingEntity);
        this.spellDamage = spellDamage;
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
        if (entity instanceof LivingEntity livingEntity && entity != this.getOwner()) {
            DamageSource damageSource = AttackFind.findDamageType(this, DamageTypes.LIGHTNING_BOLT, this, this.getOwner());
            DamageSource exdamageSource = AttackFind.findDamageType(this, DamageTypes.MAGIC, this, this.getOwner());
            if(!livingEntity.hurtServer(serverLevel, damageSource, (float) this.spellDamage)){
                livingEntity.hurtServer(serverLevel, exdamageSource, (float) this.spellDamage/2);
            };
            SoundEvents.STONE.breakSound().ifPresent(sound -> this.playSound(sound, 1.0f, 1.0f));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.life >= this.getMaxLife()) {
            this.discard();
            return;
        }
        ++this.life;

        if (!this.level().isClientSide()) {
            this.applyRollingPhysics();
        }
    }

    private void applyRollingPhysics() {
        Vec3 motion = this.getDeltaMovement();
        AABB box = this.getBoundingBox();

        boolean onWall = false;
        Vec3 stickForce = Vec3.ZERO;

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            // 检测是否紧贴墙面
            AABB probe = box.move(dir.getUnitVec3().scale(0.05));
            if (!this.level().noCollision(this, probe)) {
                onWall = true;
                // 朝墙面方向施加微小吸附力
                stickForce = stickForce.add(dir.getUnitVec3().scale(0.02));
            }
        }

        if (onWall) {
            // 贴墙：吸附 + 沿墙滚动摩擦
            Vec3 newMotion = motion.add(stickForce).scale(0.9);
            this.setDeltaMovement(newMotion);
        } else if (this.onGround()) {
            // 地面滚动
            this.setDeltaMovement(motion.multiply(0.98, 1.0, 0.98));
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (this.level().isClientSide()) {
            return;
        }
        this.level().broadcastEntityEvent(this, (byte) 3);

        if (hitResult instanceof BlockHitResult blockHit) {
            Direction face = blockHit.getDirection();
            Vec3 motion = this.getDeltaMovement();
            Vec3 normal = face.getUnitVec3();
            double normalSpeed = motion.dot(normal);

            // normalSpeed < 0 表示速度方向与法线相反
            if (normalSpeed < 0) {
                Vec3 tangential = motion.subtract(normal.scale(normalSpeed));
                this.setDeltaMovement(tangential);
            }
        } else {
            // 实体碰撞时轻微衰减速度
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.8, 0.8, 0.8));
        }
    }

    public int getMaxLife() {
        return 240;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ID_LOYALTY, (byte) 0);
        builder.define(ID_FOIL, false);
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return this.isAlive();
    }

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return this.isAlive();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.03D;
    }
}
