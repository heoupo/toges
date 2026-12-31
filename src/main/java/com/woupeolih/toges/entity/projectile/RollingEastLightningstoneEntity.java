package com.woupeolih.toges.entity.projectile;

import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RollingEastLightningstoneEntity extends ThrowableProjectile {
    public static final EntityDataAccessor<Byte> ID_LOYALTY = SynchedEntityData.defineId(RollingEastLightningstoneEntity.class, EntityDataSerializers.BYTE);
    public static final EntityDataAccessor<Boolean> ID_FOIL = SynchedEntityData.defineId(RollingEastLightningstoneEntity.class, EntityDataSerializers.BOOLEAN);
    public double spellDamage = 1;
    public int life = 0;
    public RollingEastLightningstoneEntity(EntityType<? extends RollingEastLightningstoneEntity> entityType, Level level) {
        super(entityType, level);
    }

    public RollingEastLightningstoneEntity(double spellDamage, Level level, LivingEntity livingEntity) {
        super(TogesEntityType.ROLLING_EAST_LIGHTNINGSTONE.get(), livingEntity.getX(), livingEntity.getEyeY() - 0.1F, livingEntity.getZ(), level);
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
        if (entity instanceof LivingEntity livingEntity&&entity!=this.getOwner()) {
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
        } else {
            ++this.life;
        }
    }
    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte)3);
            BlockPos blockPos = this.getOnPos();
            if (hitResult instanceof BlockHitResult blockHit) {
                Direction face = blockHit.getDirection();
                Vec3 motion = this.getDeltaMovement();
                double damping = 0.85;
                double yDamping = 0.75;

                switch (face) {
                    case UP, DOWN:
                        this.setDeltaMovement(motion.x, -motion.y * yDamping, motion.z);
                        break;
                    case EAST, WEST:
                        this.setDeltaMovement(-motion.x * damping, motion.y, motion.z);
                        break;
                    case NORTH, SOUTH:
                        this.setDeltaMovement(motion.x, motion.y, -motion.z * damping);
                        break;
                    default:
                        this.setDeltaMovement(motion.multiply(0.85, -0.75, 0.85));
                }
            } else {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.85, -0.75, 0.85));
            }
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
