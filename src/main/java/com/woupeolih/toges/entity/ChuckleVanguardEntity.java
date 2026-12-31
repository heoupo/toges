package com.woupeolih.toges.entity;

import com.woupeolih.toges.entity.boss.toge.TogeEntity;
import com.woupeolih.toges.goal.HelpAlliesGoal;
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
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class ChuckleVanguardEntity extends ChuckleskullEntity {
	private static final EntityDataAccessor<Boolean> SHIELD = SynchedEntityData.defineId(ChuckleVanguardEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> ATTACK_TICK = SynchedEntityData.defineId(ChuckleVanguardEntity.class, EntityDataSerializers.INT);
	public ChuckleVanguardEntity(EntityType<? extends ChuckleVanguardEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
	}



	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 24);
		builder = builder.add(Attributes.ARMOR, 12);
		builder = builder.add(Attributes.ATTACK_KNOCKBACK, 0.2);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 2);
		builder = builder.add(Attributes.FOLLOW_RANGE, 32);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
		return builder;
	}

	@Override
	protected Goal createMeleeGoal() {
		return new TMeleeAttackGoal(this, 1.25, false, 1.25, 21);
	}
	@Override
	public boolean doHurtTarget(ServerLevel serverLevel, Entity entity) {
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
		// 26.4: an empty pickup stack is rejected when Arrow NBT is encoded; use a normal arrow item.
		if (itemstack.isEmpty()) {
			itemstack = new ItemStack(net.minecraft.world.item.Items.ARROW);
		}
		AbstractArrow abstractarrow = this.getArrow(itemstack, p_32142_, weapon);
		if (weapon.getItem() instanceof ProjectileWeaponItem projectileWeaponItem) {
			abstractarrow = projectileWeaponItem.customArrow(abstractarrow, itemstack, weapon);
		}

		double d0 = p_32141_.getX() - this.getX();
		double d1 = p_32141_.getY(0.3333333333333333) - abstractarrow.getY();
		double d2 = p_32141_.getZ() - this.getZ();
		double d3 = Math.sqrt(d0 * d0 + d2 * d2);
		if (this.level() instanceof ServerLevel serverLevel) {
			Projectile.spawnProjectileUsingShoot(abstractarrow, serverLevel, itemstack, d0, d1 + d3 * abstractarrow.getTrajectoryCorrectionFactor(), d2, 4.8F, this.rangedAttackUncertainty(serverLevel));
		}
		this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
	}

	@Override
	public boolean is(TagKey<EntityType<?>> tag) {
		// TODO 26.4: Mob#isSunBurnTick() is private now and sunlight burning is driven by EntityTypeTags.BURN_IN_DAYLIGHT.
		// Keep this mob immune to sunlight, like the old isSunBurnTick() override that returned false.
		return tag != EntityTypeTags.BURN_IN_DAYLIGHT && super.is(tag);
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
	public void addAdditionalSaveData(ValueOutput valueOutput) {
		super.addAdditionalSaveData(valueOutput);
		valueOutput.putBoolean("IsShield", this.isShield());
		valueOutput.putInt("AttackTick", this.getAttackTick());
	}
	@Override
	public void readAdditionalSaveData(ValueInput valueInput) {
		super.readAdditionalSaveData(valueInput);
		this.setShield(valueInput.getBooleanOr("IsShield", this.isShield()));
		this.setAttackTick(valueInput.getIntOr("AttackTick", 0));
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
	public boolean hurtServer(ServerLevel serverLevel, DamageSource damagesource, float amount) {
		if (this.isInvulnerableTo(serverLevel, damagesource)) {
			return super.hurtServer(serverLevel, damagesource, amount);
		}
		if (amount > 0 && !damagesource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.isShield() && this.isDamageSourceBlockedShield(damagesource)) {
			this.setShield(false);
			this.playSound(SoundEvents.SHIELD_BREAK);
			for (int i = 0; i < 20; ++i) {
				serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_LOG.defaultBlockState()), this.getRandomX(1.0), this.getRandomY(), this.getRandomZ(1.0), 1, 0, -0.25, 0, 0.125);
			}
			return false;
		}
		return super.hurtServer(serverLevel, damagesource, amount);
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
