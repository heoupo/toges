package com.woupeolih.toges.entity.summoned;

import com.woupeolih.toges.entity.ChuckleskullEntity;
import com.woupeolih.toges.goal.TMeleeAttackGoal;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class TemperedChuckleVanguardEntity extends TemperedChuckleskullEntity {
	private static final EntityDataAccessor<Boolean> SHIELD = SynchedEntityData.defineId(TemperedChuckleVanguardEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> ATTACK_TICK = SynchedEntityData.defineId(TemperedChuckleVanguardEntity.class, EntityDataSerializers.INT);
	public TemperedChuckleVanguardEntity(EntityType<? extends TemperedChuckleVanguardEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
	}



	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 30);
		builder = builder.add(Attributes.ARMOR, 15);
		builder = builder.add(Attributes.ATTACK_KNOCKBACK, 0.25);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 2.5);
		builder = builder.add(Attributes.FOLLOW_RANGE, 40);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.375);
		return builder;
	}

	@Override
	protected Goal createMeleeGoal() {
		return new TMeleeAttackGoal(this, 1.25, false, 1.25, 21);
	}
	@Override
	public boolean doHurtTarget(ServerLevel level, Entity entity) {
		if (this.getAttackTick() > 0) {
			return false;
		}
		if (!this.level().isClientSide()) {
				this.setAttackTick(20);
				this.setAnimTick(20);
				this.setAnimationState("attack");
		}
		return true;
	}
	@Override
	public void performRangedAttack(LivingEntity p_32141_, float p_32142_) {
		ItemStack weapon = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, (item) -> item instanceof BowItem));
		ItemStack itemstack = this.getProjectile(weapon);
		AbstractArrow abstractarrow = this.getArrow(itemstack, p_32142_, weapon);
		if (this.getMainHandItem().getItem() instanceof BowItem bowItem) {
			abstractarrow = bowItem.customArrow(abstractarrow, itemstack, weapon);
		}

		double d0 = p_32141_.getX() - this.getX();
		double d1 = p_32141_.getY(0.3333333333333333) - abstractarrow.getY();
		double d2 = p_32141_.getZ() - this.getZ();
		double d3 = Math.sqrt(d0 * d0 + d2 * d2);
		abstractarrow.shoot(d0, d1 + d3 * (double)0.2F, d2, 4.8F, (float)(14 - this.level().getDifficulty().getId() * 4));
		this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
		this.level().addFreshEntity(abstractarrow);
	}

	@Override
	protected boolean isSunBurnTick() {
		return false;
	}
	//实际的造成伤害类
	private boolean isInFrontArc(LivingEntity target, double totalAngleDeg) {
		if (this.getBoundingBox().inflate(0.8D).intersects(target.getBoundingBox())) {
			return true;
		}

		Vec3 look = this.calculateViewVector(0.0F, this.getYHeadRot());
		Vec3 lookFlat = new Vec3(look.x, 0.0D, look.z);

		Vec3 toTarget = target.getBoundingBox().getCenter().subtract(this.getBoundingBox().getCenter());
		Vec3 toTargetFlat = new Vec3(toTarget.x, 0.0D, toTarget.z);

		if (toTargetFlat.lengthSqr() < 1.0E-4D) {
			return true;
		}

		if (lookFlat.lengthSqr() < 1.0E-7D) {
			float yawRad = (float) Math.toRadians(this.getYHeadRot());
			lookFlat = new Vec3(-Math.sin(yawRad), 0.0D, Math.cos(yawRad));
		}

		double dot = lookFlat.normalize().dot(toTargetFlat.normalize());
		double halfAngleCos = Math.cos(Math.toRadians(totalAngleDeg * 0.5D));

		return dot >= halfAngleCos;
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
	public boolean trueHurt() {
		float damageMulti = 1.0f;
		float reach = 1.5f;
		float deg = 180.0f;
		if (!this.isSilent()) {
			this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 5.0f, 1.0f);
		}
		List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getAttackBoundingBox().inflate(reach));
		for (LivingEntity hurt : list) {
			if (hurt == null) continue;
			if ((this.distanceToSqr(hurt)) > Double.MAX_VALUE) continue;
			if (AttackFind.FindCanNotAttack(this, hurt)) continue;
			if (!this.isInFrontArc(hurt, deg)) continue;
			AttackFind.attackBegin(this, hurt);
			AttackFind.attackAfter(this, hurt, damageMulti, 1.0f, false, 0f);
		}
		return true;
	}
	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) {
			this.setAttackTick(Math.max(0, this.getAttackTick() - 1));
		}
		if (this.getAttackTick() == 11 && this.isAlive()) {
			this.trueHurt();
		}
	}
	public void setAttackTick(int n){
		this.getEntityData().set(ATTACK_TICK, n);
	}
	public int getAttackTick(){
		return this.getEntityData().get(ATTACK_TICK);
	}
	public void setShield(boolean n){
		this.getEntityData().set(SHIELD, n);
	}
	public boolean isShield(){
		return this.getEntityData().get(SHIELD);
	}
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("IsShield", this.isShield());
		output.putInt("AttackTick", this.getAttackTick());
	}
	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		if (input.keySet().contains("IsShield")) {
			this.setShield(input.getBooleanOr("IsShield", false));
		}
		this.setAttackTick(input.getIntOr("AttackTick", 0));
	}
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(SHIELD, true);
		builder.define(ATTACK_TICK, 0);
	}
	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverLevelAccessor, DifficultyInstance difficultyInstance, EntitySpawnReason mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
		SpawnGroupData spawnGroupData2 = super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
		RandomSource randomSource = serverLevelAccessor.getRandom();
		this.setCanPickUpLoot(false);
		if (mobSpawnType != EntitySpawnReason.CONVERSION) {
			this.populateDefaultEquipmentSlots(randomSource, difficultyInstance);
			float weaponRandom = this.random.nextFloat();
			this.setItemSlot(EquipmentSlot.MAINHAND, this.createSpawnWeapon(weaponRandom));
			this.populateDefaultEquipmentEnchantments(serverLevelAccessor, randomSource, difficultyInstance);
		}
		return spawnGroupData2;
	}
	public ItemStack createSpawnWeapon(float weaponRandom) {
		if (weaponRandom <= 0.99) {
			return new ItemStack(TogesItems.CHUCKLE_VANGUARD_GLAVIE.get());
		}
		return new ItemStack(Items.BOW);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource damagesource, float amount) {
		if (this.isInvulnerableTo(level, damagesource)) {
			return super.hurtServer(level, damagesource, amount);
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
		return super.hurtServer(level, damagesource, amount);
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
