package com.woupeolih.toges.entity.projectile;

import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TogeNecromancerBulletEntity extends AbstractHurtingProjectile {
	public double spellDamage = 1;
	public TogeNecromancerBulletEntity(EntityType<? extends TogeNecromancerBulletEntity> p_37598_, Level p_37599_) {
		super(p_37598_, p_37599_);
	}
	public TogeNecromancerBulletEntity(double spellDamage, Level level, LivingEntity livingEntity, double d, double d2, double d3) {
		super(TogesEntityType.TOGE_NECROMANCER_BULLET.get(), livingEntity, new Vec3(d, d2, d3), level);
		this.spellDamage = spellDamage;
	}

	protected float getInertia() {
		return 1.0F;
	}
	protected float getLiquidInertia() {
		return 1.0f;
	}
	public boolean isOnFire() {
		return false;
	}
	// 在 TogeNecromancerBulletEntity 中添加内部类或使用 Pair
	public static class TrailPoint {
		public final Vec3 position;
		public final int createdAt;  // 实体生命 tick

		public TrailPoint(Vec3 pos, int tick) {
			this.position = pos;
			this.createdAt = tick;
		}
	}

	private final List<TrailPoint> trailPoints = new ArrayList<>();
	private static final int TRAIL_MAX_AGE = 12;   // 每个点最多存活20 tick
	private static final int MAX_TRAIL_POINTS = 30; // 最大点数（防止无限）


	@Nullable
	private Entity target;
	@Nullable
	private EntityReference<Entity> targetReference;
	@Nullable
	public Entity getTarget() {
		if (this.target == null && this.targetReference != null) {
			this.target = EntityReference.getEntity(this.targetReference, this.level());
		}
		return this.target;
	}
	public void setTarget(@Nullable Entity entity) {
		this.target = entity;
		this.targetReference = EntityReference.of(entity);
	}
	public int life;
	@Override
	public void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		EntityReference.store(this.targetReference, output, "Target");
		output.putInt("life", this.life);
		output.putDouble("spellDamage", this.spellDamage);
	}
	@Override
	public void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.targetReference = EntityReference.read(input, "Target");
		this.target = null;
		this.life = input.getIntOr("life", 0);
		this.spellDamage = input.getDoubleOr("spellDamage", 0.0D);
	}
	@Override
	public void tick() {
		super.tick();
		life++;
		if (life > 120) {
			this.discard();
		}


		if (level().isClientSide()) {
			Vec3 offsetBack = this.getDeltaMovement().normalize().scale(-0.8);
			trailPoints.add(new TrailPoint(position().add(offsetBack).add(0,0.1875,0), life));
			// 移除超龄的点
			trailPoints.removeIf(p -> life - p.createdAt > TRAIL_MAX_AGE);
			while (trailPoints.size() > MAX_TRAIL_POINTS) {
				trailPoints.remove(0);
			}
		}
	}

	public void lookAt(Entity entity, float f, float f2) {
		double d0 = entity.getX() - this.getX();
		double d2 = entity.getZ() - this.getZ();
		double d1;
		if (entity instanceof LivingEntity livingentity) {
			d1 = livingentity.getEyeY() - this.getEyeY();
		} else {
			d1 = (entity.getBoundingBox().minY + entity.getBoundingBox().maxY) / 2.0D - this.getEyeY();
		}

		double d3 = Math.sqrt(d0 * d0 + d2 * d2);
		float f3 = (float)(Mth.atan2(d2, d0) * (double)(180F / (float)Math.PI)) - 90.0F;
		float f4 = (float)(-(Mth.atan2(d1, d3) * (double)(180F / (float)Math.PI)));
		this.setXRot(this.rotlerp(this.getXRot(), f4, f2));
		this.setYRot(this.rotlerp(this.getYRot(), f3, f));
	}
	private float rotlerp(float f, float f2, float f3) {
		float f4 = Mth.wrapDegrees(f2 - f);
		if (f4 > f3) {
			f4 = f3;
		}
		if (f4 < -f3) {
			f4 = -f3;
		}
		return f + f4;
	}

	// 提供 getter
	public List<TrailPoint> getTrailPoints() {
		return trailPoints;
	}


	protected void onHitEntity(EntityHitResult p_37626_) {
		super.onHitEntity(p_37626_);
		if (!this.level().isClientSide()) {
			ServerLevel serverLevel = (ServerLevel) this.level();
			Entity entity = p_37626_.getEntity();
			Entity entity1 = this.getOwner();
			boolean flag;
			if (entity1 instanceof LivingEntity livingentity) {
				entity.setInvulnerableTime(0);
				DamageSource damageSource = this.damageSources().indirectMagic(this, livingentity);
				flag = entity.hurtServer(serverLevel, damageSource, (float) spellDamage * (entity instanceof Player ? 0.5f : 1f) + (entity instanceof LivingEntity living && living.getMaxHealth() > 20 ? living.getMaxHealth()* (float)TogesConfig.TOGEStavesPercentageDamage/100 : 0));
				if (flag) {
					EnchantmentHelper.doPostAttackEffects(serverLevel, entity, damageSource);
				}
			} else {
                entity.hurtServer(serverLevel, this.damageSources().magic(), (float) spellDamage);
            }

		}
	}

	protected void onHit(HitResult p_37626_) {
		if (p_37626_ instanceof EntityHitResult entityHitResult && this.getOwner() != null && entityHitResult.getEntity().isAlliedTo(this.getOwner()) && !(this.getOwner() instanceof Mob mob && mob.getTarget() == entityHitResult.getEntity()) && !(entityHitResult.getEntity() instanceof Mob mob2 && mob2.getTarget() == this.getOwner())) {
			return;
		}
		if (p_37626_ instanceof EntityHitResult entityHitResult && this.getOwner() != null && entityHitResult.getEntity() == this.getOwner()) {
			return;
		}
		if (p_37626_ instanceof EntityHitResult entityHitResult && this.getTarget() != null && (entityHitResult.getEntity() != this.getTarget())) {
			return;
		}
		super.onHit(p_37626_);
		if (!this.level().isClientSide()) {
			ServerLevel serverLevel = (ServerLevel) this.level();
			this.level().broadcastEntityEvent(this, (byte)3);
			float distance = 2f;
			this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, this.getSoundSource(), 0.5f, 2.0F);
			for (int i = 0; i < 20; ++i) {
				RandomSource random = RandomSource.create();
				double d = random.nextGaussian() * 0.02;
				double d2 = random.nextGaussian() * 0.02;
				double d3 = random.nextGaussian() * 0.02;
				float x = (float) this.getX((2.0 * random.nextDouble() - 1.0) * ((distance/2 + random.nextDouble() * 2)));
				float y = (float) this.getY((2.0 * random.nextDouble() - 1.0) * ((distance/3 + random.nextDouble() * 2)));
				float z = (float) this.getZ((2.0 * random.nextDouble() - 1.0) * ((distance/2 + random.nextDouble() * 2)));
				serverLevel.sendParticles(ParticleTypes.WITCH, x, y, z, 0, d, d2, d3, 0);
			}
			List<LivingEntity> lists = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(distance, distance, distance));
			for (LivingEntity hurt : lists) {
				if (AttackFind.FindCanNotAttack((LivingEntity) this.getOwner(), hurt)) continue;
				if (!hasLineOfSightEntity(hurt, this)) continue;
				hurt.setInvulnerableTime(0);
				DamageSource damageSources = this.damageSources().indirectMagic(this, this.getOwner());
				hurt.hurtServer(serverLevel, damageSources,
						((float) spellDamage * (hurt instanceof Player ? 0.5f : 1f) / (Math.max(1, (this.distanceTo(hurt)))))
						+ (hurt.getMaxHealth() > 20 ? hurt.getMaxHealth() * (float)TogesConfig.TOGEStavesPercentageDamage/100 : 0  / (Math.max(1, (this.distanceTo(hurt)))))
				);
				double d = 0.0;
				if (hurt.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null) {
					d = Math.max(hurt.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 1.0);
				}
				double d2 = Math.max(0, 1 - d);
				hurt.push(-(this.getX() - hurt.getX()) * 0.1 * (d2 + 0.3), -(this.getY() - hurt.getY()) * 0.1 * (d2 + 0.35), -(this.getZ() - hurt.getZ()) * 0.1 * (d2 + 0.3));
			}
			this.discard();
		}
	}
	public static boolean hasLineOfSightEntity(Entity target, Entity self) {
		if (target.level() != self.level()) {
			return false;
		} else {
			Vec3 vec3 = new Vec3(self.getX(), self.getEyeY(), self.getZ());
			Vec3 vec32 = new Vec3(target.getX(), target.getEyeY(), target.getZ());
			if (vec32.distanceTo(vec3) > (double)128.0F) {
				return false;
			} else {
				return self.level().clip(new ClipContext(vec3, vec32, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self)).getType() == HitResult.Type.MISS;
			}
		}
	}
	protected boolean shouldBurn() {
		return false;
	}
	public boolean hurtServer(ServerLevel serverLevel, DamageSource p_36839_, float p_36840_) {
		if (p_36839_.getEntity() instanceof Player) {
			if (this.isInvulnerableToBase(p_36839_)) {
				return false;
			} else {
				this.markHurt();
				Entity entity = p_36839_.getEntity();
				if (entity != null) {
					Vec3 vec3 = entity.getLookAngle();
					this.setDeltaMovement(vec3);
					this.accelerationPower = 0.1D;
					this.setOwner(entity);

					return true;
				} else {
					return false;
				}
			}
		}
		return false;
	}
	protected ParticleOptions getTrailParticle() {
		return ParticleTypes.ASH;
	}
}
