package com.woupeolih.toges.entity;

import com.woupeolih.toges.entity.toge.TogeEntity;
import com.woupeolih.toges.goal.HelpAlliesGoal;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class ChuckleVanguardEntity extends ChuckleskullEntity {
	private static final EntityDataAccessor<Boolean> SHIELD = SynchedEntityData.defineId(ChuckleVanguardEntity.class, EntityDataSerializers.BOOLEAN);
	public ChuckleVanguardEntity(EntityType<? extends ChuckleVanguardEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
	}

	protected void populateDefaultEquipmentSlots(RandomSource p_218949_, DifficultyInstance p_218950_) {
		this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 24);
		builder = builder.add(Attributes.ARMOR, 12);
		builder = builder.add(Attributes.ATTACK_KNOCKBACK, 0.2);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 7);
		builder = builder.add(Attributes.FOLLOW_RANGE, 32);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
		return builder;
	}

	protected void registerGoals() {
		this.goalSelector.addGoal(2, new VanguardMeleeAttackGoal());
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, (new HurtByTargetGoal(this)).setAlertOthers(ZombifiedPiglin.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
		this.targetSelector.addGoal(1, new HelpAlliesGoal(this, LivingEntity.class, false, false, livingEntity -> livingEntity instanceof LivingEntity));
	}
	class VanguardMeleeAttackGoal extends MeleeAttackGoal {
		public VanguardMeleeAttackGoal() {
			super(ChuckleVanguardEntity.this, 1.25D, true);
		}

		protected void checkAndPerformAttack(LivingEntity p_29589_, double p_29590_) {
			if (ChuckleVanguardEntity.this.isWithinMeleeAttackRange(p_29589_) && this.isTimeToAttack()) {
				this.resetAttackCooldown();
				this.mob.doHurtTarget(p_29589_);
				this.mob.playSound(SoundEvents.TRIDENT_HIT);
			} else if (ChuckleVanguardEntity.this.isWithinMeleeAttackRange(p_29589_)) {
				if (this.isTimeToAttack()) {
					this.resetAttackCooldown();
				}
				if (this.getTicksUntilNextAttack() == 10 && ChuckleVanguardEntity.this.getAnimTick() <= 0) {
					if (!this.mob.level().isClientSide()) {
						ChuckleVanguardEntity.this.setAnimTick(20);
						ChuckleVanguardEntity.this.setAnimationState("attack");
					}
				}
			} else {
				this.resetAttackCooldown();
			}
		}

		public void stop() {
			super.stop();
		}
	}

	@Override
	protected boolean isSunBurnTick() {
		return false;
	}

	public AABB getAttackBoundingBox() {
		Entity entity = this.getVehicle();
		AABB aabb;
		if (entity != null) {
			AABB aabb1 = entity.getBoundingBox();
			AABB aabb2 = this.getBoundingBox();
			aabb = new AABB(Math.min(aabb2.minX, aabb1.minX), aabb2.minY, Math.min(aabb2.minZ, aabb1.minZ), Math.max(aabb2.maxX, aabb1.maxX), aabb2.maxY, Math.max(aabb2.maxZ, aabb1.maxZ));
		} else {
			aabb = this.getBoundingBox();
		}
		AABB aabb1 = aabb.inflate(Math.sqrt((double)2.04F) - (double)0.6F, 0.0D, Math.sqrt((double)2.04F) - (double)0.6F);
		if (!this.getMainHandItem().isEmpty())
			return aabb1.inflate(0.75d, 0.75d, 0.75d);
		return aabb1.inflate(0.5d, 0.5d, 0.5d);
	}
	@Override
	public boolean isWithinMeleeAttackRange(LivingEntity livingEntity) {
		if (livingEntity instanceof Player player)
			return this.getAttackBoundingBox().intersects(livingEntity.getBoundingBox());
		return this.getAttackBoundingBox().inflate(2).intersects(livingEntity.getBoundingBox());
	}

	public void setShield(boolean n){
		this.getEntityData().set(SHIELD, n);
	}
	public boolean isShield(){
		return this.getEntityData().get(SHIELD);
	}
	@Override
	public void addAdditionalSaveData(CompoundTag compoundTag) {
		super.addAdditionalSaveData(compoundTag);
		compoundTag.putBoolean("IsShield", this.isShield());
	}
	@Override
	public void readAdditionalSaveData(CompoundTag compoundTag) {
		super.readAdditionalSaveData(compoundTag);
		this.setShield(compoundTag.getBoolean("IsShield"));
	}
	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.getEntityData().define(SHIELD, true);
	}

	@Nullable
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34297_, DifficultyInstance p_34298_, MobSpawnType p_34299_, @Nullable SpawnGroupData p_34300_, @Nullable CompoundTag p_34301_) {
		p_34300_ = super.finalizeSpawn(p_34297_, p_34298_, p_34299_, p_34300_, p_34301_);
		this.setCanPickUpLoot(false);
		return p_34300_;
	}

	@Override
	public boolean hurt(DamageSource damagesource, float amount) {
		if (isInvulnerableTo(damagesource)) {
			return super.hurt(damagesource, amount);
		}
		if (amount > 0 && !damagesource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.isShield() && isDamageSourceBlockedShield(damagesource)) {
			if (!this.level().isClientSide()) {
				this.setShield(false);
			}
			this.playSound(SoundEvents.SHIELD_BREAK);
			if (this.level() instanceof ServerLevel serverLevel) {
				for (int i = 0; i < 20; ++i) {
					serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_LOG.defaultBlockState()), this.getRandomX(1.0), this.getRandomY(), this.getRandomZ(1.0), 1, 0, -0.25, 0, 0.125);
				}
			}
			return false;
		}
		return super.hurt(damagesource, amount);
	}
	public boolean isDamageSourceBlockedShield(DamageSource p_21276_) {
		Entity entity = p_21276_.getDirectEntity();
		boolean flag = false;
		if (entity instanceof AbstractArrow abstractarrow) {
			if (abstractarrow.getPierceLevel() > 0) {
				flag = true;
			}
		}

		if (!p_21276_.is(DamageTypeTags.BYPASSES_SHIELD) && !flag) {
			Vec3 vec32 = p_21276_.getSourcePosition();
			if (vec32 != null) {
				Vec3 vec3 = this.getViewVector(1.0F);
				Vec3 vec31 = vec32.vectorTo(this.position()).normalize();
				vec31 = new Vec3(vec31.x, 0.0D, vec31.z);
				if (vec31.dot(vec3) < 0.0D) {
					return true;
				}
			}
		}

		return false;
	}

}
