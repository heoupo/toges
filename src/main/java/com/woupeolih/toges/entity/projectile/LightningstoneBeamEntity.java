package com.woupeolih.toges.entity.projectile;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.*;
import net.minecraft.world.scores.PlayerTeam;

import javax.annotation.Nullable;
import java.util.*;

public class LightningstoneBeamEntity extends Entity implements OwnableEntity {
	private static final EntityDataAccessor<Float> LIGHT_LOCK_X = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> LIGHT_LOCK_Y = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> LIGHT_LOCK_Z = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> SELF_X = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> SELF_Y = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> SELF_Z = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);

	// 新增：光束目标点
	private static final EntityDataAccessor<Float> TARGET_X = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> TARGET_Y = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> TARGET_Z = SynchedEntityData.defineId(LightningstoneBeamEntity.class, EntityDataSerializers.FLOAT);

	private static final double MAX_DISTANCE = 64.0;
	public double spellDamage = 1;
	// TODO 26.4: Entity#noCulling 字段已移除；保留同名兼容字段供客户端旧剔除逻辑读取（默认 true，即始终渲染）。
	public boolean noCulling = true;

	public LightningstoneBeamEntity(EntityType<? extends LightningstoneBeamEntity> entityType, Level level) {
		super(entityType, level);

	}
	public LightningstoneBeamEntity(double spellDamage, Level level) {
		super(TogesEntityType.LIGHTNINGSTONE_BEAM.get(), level);
		// TODO 26.4: Entity#noCulling 已移除，光束的剔除范围改由客户端渲染状态控制（见 LightningstoneBeamRenderer）。
		this.spellDamage = spellDamage;
	}

	@Override
	public void setDeltaMovement(double x, double y, double z) {}

	public boolean displayFireAnimation() {
		return false;
	}

	public boolean isInWall() {
		return false;
	}

	// TODO 26.4: Entity#getBoundingBoxForCulling 已移除（改由 EntityRenderer 负责）；保留兼容方法给旧渲染器。
	public AABB getBoundingBoxForCulling() {
		return this.getBoundingBox();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		// 1.21.1 中光束未覆写 hurt（默认不可被伤害），这里保持不可被伤害。
		return false;
	}

	public double getMaxDistance() {
		return MAX_DISTANCE;
	}

	// ---------- LightLock ----------
	public void setLightLockX(float f) {
		this.getEntityData().set(LIGHT_LOCK_X, f);
	}
	public float getLightLockX() { return this.getEntityData().get(LIGHT_LOCK_X); }

	public void setLightLockY(float f) {
		this.getEntityData().set(LIGHT_LOCK_Y, f);
	}
	public float getLightLockY() { return this.getEntityData().get(LIGHT_LOCK_Y); }

	public void setLightLockZ(float f) {
		this.getEntityData().set(LIGHT_LOCK_Z, f);
	}
	public float getLightLockZ() { return this.getEntityData().get(LIGHT_LOCK_Z); }

	// ---------- Self ----------
	public void setSelfX(float f) {
		this.getEntityData().set(SELF_X, f);
	}
	public float getSelfX() { return this.getEntityData().get(SELF_X); }

	public void setSelfY(float f) {
		this.getEntityData().set(SELF_Y, f);
	}
	public float getSelfY() { return this.getEntityData().get(SELF_Y); }

	public void setSelfZ(float f) {
		this.getEntityData().set(SELF_Z, f);
	}
	public float getSelfZ() { return this.getEntityData().get(SELF_Z); }

	// ---------- Target ----------
	public void setTargetX(float f) {
		this.getEntityData().set(TARGET_X, f);
	}
	public float getTargetX() { return this.getEntityData().get(TARGET_X); }

	public void setTargetY(float f) {
		this.getEntityData().set(TARGET_Y, f);
	}
	public float getTargetY() { return this.getEntityData().get(TARGET_Y); }

	public void setTargetZ(float f) {
		this.getEntityData().set(TARGET_Z, f);
	}
	public float getTargetZ() { return this.getEntityData().get(TARGET_Z); }

	// ---------- Owner ----------
	@Nullable
	private EntityReference<LivingEntity> ownerReference;

	@Override
	public @Nullable EntityReference<LivingEntity> getOwnerReference() {
		return ownerReference;
	}

	// TODO 26.4: OwnableEntity 改为 EntityReference 驱动，getOwnerUUID 已不是接口方法；保留给旧调用方。
	@Nullable
	public UUID getOwnerUUID() {
		return this.ownerReference == null ? null : this.ownerReference.getUUID();
	}

	public void setOwner(@Nullable LivingEntity livingEntity) {
		this.ownerReference = EntityReference.of(livingEntity);
	}

	@Override
	protected boolean considersEntityAsAlly(Entity entity) {
		LivingEntity livingEntity = this.getOwner();
		if (livingEntity != null) {
			if (entity == livingEntity) return true;
			if (livingEntity.isAlliedTo(entity)) return true;
		}
		return super.considersEntityAsAlly(entity);
	}

	@Override
	public PlayerTeam getTeam() {
		LivingEntity livingEntity;
		if (this.getOwner() != null && (livingEntity = this.getOwner()) != null) {
			return livingEntity.getTeam();
		}
		return super.getTeam();
	}

	public int life = 0;
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		EntityReference.store(this.ownerReference, output, "Owner");
		output.putInt("Life", life);
		output.putFloat("LightLockX", this.getLightLockX());
		output.putFloat("LightLockY", this.getLightLockY());
		output.putFloat("LightLockZ", this.getLightLockZ());
		output.putFloat("SelfX", this.getSelfX());
		output.putFloat("SelfY", this.getSelfY());
		output.putFloat("SelfZ", this.getSelfZ());
		output.putFloat("TargetX", this.getTargetX());
		output.putFloat("TargetY", this.getTargetY());
		output.putFloat("TargetZ", this.getTargetZ());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		this.ownerReference = EntityReference.read(input, "Owner");
		this.life = input.getIntOr("Life", 0);
		this.setLightLockX(input.getFloatOr("LightLockX", 0.0F));
		this.setLightLockY(input.getFloatOr("LightLockY", 0.0F));
		this.setLightLockZ(input.getFloatOr("LightLockZ", 0.0F));
		this.setSelfX(input.getFloatOr("SelfX", 0.0F));
		this.setSelfY(input.getFloatOr("SelfY", 0.0F));
		this.setSelfZ(input.getFloatOr("SelfZ", 0.0F));
		this.setTargetX(input.getFloatOr("TargetX", 0.0F));
		this.setTargetY(input.getFloatOr("TargetY", 0.0F));
		this.setTargetZ(input.getFloatOr("TargetZ", 0.0F));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(LIGHT_LOCK_X, 0f);
		builder.define(LIGHT_LOCK_Y, 0f);
		builder.define(LIGHT_LOCK_Z, 0f);
		builder.define(SELF_X, 0f);
		builder.define(SELF_Y, 0f);
		builder.define(SELF_Z, 0f);
		builder.define(TARGET_X, 0f);
		builder.define(TARGET_Y, 0f);
		builder.define(TARGET_Z, 0f);
	}

	public int getMaxTick() {
		return 101;
	}

	public float thisTickRenderTime = 0;
	public float lastTickRenderTime = 6;
	public float selfXProgress = 0.0f;
	public float selfYProgress = 0.0f;
	public float selfZProgress = 0.0f;
	public float ownerXProgress = 0.0f;
	public float ownerYProgress = 0.0f;
	public float ownerZProgress = 0.0f;
	public float targetXProgress = 0.0f;
	public float targetYProgress = 0.0f;
	public float targetZProgress = 0.0f;
	public boolean renderInitialized = false;

	@Override
	public void tick() {
		super.tick();

		if (level().isClientSide()) {
			lastTickRenderTime = thisTickRenderTime;
			thisTickRenderTime = 0;
		}


		if (this.life <= 1) {
			if (this.getOwner() != null) {
				LivingEntity caster = this.getOwner();
				this.setLightLockX((float) caster.getX());
				this.setLightLockY((float) caster.getEyeY());
				this.setLightLockZ((float) caster.getZ());

				Vec3 targetPos = calculateTargetPosition(caster);
				this.setTargetX((float) targetPos.x);
				this.setTargetY((float) targetPos.y);
				this.setTargetZ((float) targetPos.z);

				this.setSelfX((float) this.getX());
				this.setSelfY((float) this.getY());
				this.setSelfZ((float) this.getZ());
			}
		}
		this.life ++;

		if (this.life >= getMaxTick()) {
			this.discard();
			return;
		}

		if (this.getOwner() != null) {
			LivingEntity caster = this.getOwner();

			if (!this.level().isClientSide()) {
				this.setLightLockX((float) caster.getX());
				this.setLightLockY((float) caster.getEyeY());
				this.setLightLockZ((float) caster.getZ());

				Vec3 targetPos = calculateTargetPosition(caster);
				targetPosAbout();

				int n = 0;
				if (attackCooldown() > 5) n = 5;
				if (attackCooldown() > 10) n = 10;
				boolean attacking = this.life % attackCooldown() == n;

				Entity piercingTarget = null;
				if (this.isPiercing()) {
					piercingTarget = findFirstEntityOnRay(caster, caster.getEyePosition(), targetPos);
					if (piercingTarget != null) {
						targetPos = piercingTarget.getBoundingBox().inflate(0.75f).clip(caster.getEyePosition(), targetPos)
								.orElse(piercingTarget.position());
					}
				}

				this.setTargetX((float) targetPos.x);
				this.setTargetY((float) targetPos.y);
				this.setTargetZ((float) targetPos.z);

				this.setSelfX((float) this.getX());
				this.setSelfY((float) this.getY());
				this.setSelfZ((float) this.getZ());

				if (attacking) {
					if (this.isPiercing()) {
						if (piercingTarget != null) {
							this.customHurt(piercingTarget);
						}
					} else {
						List<Entity> hitEntities = findEntitiesOnRay(caster.getEyePosition(), targetPos, caster);
						if (!hitEntities.isEmpty()) {
							for (Entity entity : hitEntities) {
								if (entity == this) continue;
								if (entity == this.getOwner()) continue;
								if (!this.getOwner().hasLineOfSight(entity)) continue;
								this.customHurt(entity);
							}
						}
					}
				}
			}

			this.setPos(caster.getX(), caster.getEyeY() - this.getBbHeight() / 2, caster.getZ());

			this.setYRot(caster.getYHeadRot());
			this.setXRot(caster.getXRot());
		} else {
			if (!this.level().isClientSide()) {
				this.setLightLockX((float) this.getX());
				this.setLightLockY((float) this.getEyeY());
				this.setLightLockZ((float) this.getZ());
				this.setTargetX((float) this.getX());
				this.setTargetY((float) this.getEyeY());
				this.setTargetZ((float) this.getZ());
				this.setSelfX((float) this.getX());
				this.setSelfY((float) this.getY());
				this.setSelfZ((float) this.getZ());
			}
		}
	}

	public int attackCooldown() {
		return 1;
	}

	public boolean isPiercing() {
		return false;
	}

	public void customHurt(Entity entity) {
		if (entity instanceof LivingEntity livingEntity
				&& entity != this.getOwner()
				&& AttackFind.FindCanNotAttack(this.getOwner(), livingEntity)) {
			return;
		}
		entity.setInvulnerableTime(0);
		if (entity.level() instanceof ServerLevel serverLevel) {
			if(!entity.hurtServer(serverLevel, AttackFind.findDamageType(this, DamageTypes.LIGHTNING_BOLT, this, this.getOwner()), (float) spellDamage)){
				entity.hurtServer(serverLevel, AttackFind.findDamageType(this, DamageTypes.MAGIC, this, this.getOwner()), (float) spellDamage/2);
			}
		};
	}
	public void targetPosAbout() {
	}

	private Vec3 calculateTargetPosition(LivingEntity caster) {
		Vec3 eyePos = caster.getEyePosition();
		float yaw = caster.getYHeadRot() * ((float) Math.PI / 180F);
		float pitch = caster.getXRot() * ((float) Math.PI / 180F);
		Vec3 lookAngle = new Vec3(
				-Math.sin(yaw) * Math.cos(pitch),
				-Math.sin(pitch),
				Math.cos(yaw) * Math.cos(pitch)
		);
		for (int i = 0; i < getMaxDistance(); i++) {
			Vec3 checkPos = eyePos.add(lookAngle.scale(i));
			ClipContext clipContext = new ClipContext(
					eyePos,
					eyePos.add(lookAngle.scale(i + 1)),
					ClipContext.Block.OUTLINE,
					ClipContext.Fluid.NONE,
					this
			);
			BlockHitResult hitResult = this.level().clip(clipContext);
			if (hitResult.getType() == HitResult.Type.BLOCK) {
				return hitResult.getLocation();
			}
		}
		return eyePos.add(lookAngle.scale(getMaxDistance()));
	}

	public void lookAt(Entity target, float maxYawChange, float maxPitchChange) {
		if (target == null) return;

		double d0 = target.getX() - this.getX();
		double d1 = target.getY() - this.getEyeY();
		double d2 = target.getZ() - this.getZ();
		double d3 = Math.sqrt(d0 * d0 + d2 * d2);

		float f = (float) (Mth.atan2(d2, d0) * (180F / Math.PI)) - 90.0F;
		float f1 = (float) (-(Mth.atan2(d1, d3) * (180F / Math.PI)));

		this.setYRot(this.rotlerp(this.getYRot(), f, maxYawChange));
		this.setXRot(this.rotlerp(this.getXRot(), f1, maxPitchChange));
	}

	private float rotlerp(float current, float target, float maxChange) {
		float f = Mth.wrapDegrees(target - current);

		if (f > maxChange) f = maxChange;
		if (f < -maxChange) f = -maxChange;

		return current + f;
	}

	private List<Entity> findEntitiesOnRay(Vec3 start, Vec3 end, LivingEntity caster) {
		List<RayHit> hits = new ArrayList<>();
		List<Entity> allEntities = this.level().getEntities(
				caster,
				new AABB(start, end).inflate(2.5),
				entity -> entity != caster && entity instanceof LivingEntity
		);
		for (Entity entity : allEntities) {
			AABB entityBox = entity.getBoundingBox().inflate(2.5f);
			Optional<Vec3> hitPoint = entityBox.clip(start, end);
			if (hitPoint.isPresent()) {
				hits.add(new RayHit(entity, start.distanceToSqr(hitPoint.get())));
			}
		}
		hits.sort(Comparator.comparingDouble(RayHit::distanceSqr));
		List<Entity> sorted = new ArrayList<>(hits.size());
		for (RayHit hit : hits) {
			sorted.add(hit.entity());
		}
		return sorted;
	}

	@Nullable
	private Entity findFirstEntityOnRay(LivingEntity caster, Vec3 start, Vec3 end) {
		for (Entity entity : findEntitiesOnRay(start, end, caster)) {
			if (entity == this) continue;
			if (entity == this.getOwner()) continue;
			if (!caster.hasLineOfSight(entity)) continue;
			return entity;
		}
		return null;
	}

	public float getBeamScaleAdd() {
		int maxTick = getMaxTick();
		int current = this.life;
		float fadeIn = Math.clamp((float) current / 10.0f, 0.0f, 1.0f);
		float fadeOut = Math.clamp((float) (maxTick - current) / 20.0f, 0.0f, 1.0f);
		return Math.min(fadeIn, fadeOut);
	}

	public float getBeamScale() {
		return 7.5F * getBeamScaleAdd();
	}

	private record RayHit(Entity entity, double distanceSqr) {
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < 4096.0;
	}

	public Identifier getBeamLocation() {
		return Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/lightningstone_beam.png");
	}
}
