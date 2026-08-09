package com.woupeolih.toges.entity.toge;

import com.woupeolih.toges.client.sound.BossMusicPlayer;
import com.woupeolih.toges.config.OtherMainConfig;
import com.woupeolih.toges.entity.*;
import com.woupeolih.toges.event.BossBarEvent;
import com.woupeolih.toges.event.TogesBossEvent;
import com.woupeolih.toges.goal.HelpAlliesGoal;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

public class TogeEntity extends TogeBaseEntity implements NeutralMob {
	public AnimationState startAnimationState = new AnimationState();
	public AnimationState idleAnimationState = new AnimationState();
	public AnimationState attack1AnimationState = new AnimationState();
	public AnimationState attack2AnimationState = new AnimationState();
	public AnimationState deadAnimationState = new AnimationState();
	private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(TogeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIM_TICK = SynchedEntityData.defineId(TogeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ATTACK_WALK_ANIM = SynchedEntityData.defineId(TogeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ATTACK_TICK = SynchedEntityData.defineId(TogeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SPECIAL_ATTACK_COOLDOWN = SynchedEntityData.defineId(TogeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SPECIAL_ATTACK_TICK = SynchedEntityData.defineId(TogeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SPECIAL_ATTACK_USE = SynchedEntityData.defineId(TogeEntity.class, EntityDataSerializers.INT);
	public static final Predicate<LivingEntity> PREY_SELECTOR = (p_289448_) -> {
		EntityType<?> entitytype = p_289448_.getType();
		return !(p_289448_ instanceof ChuckleskullEntity || p_289448_ instanceof RotspiteEntity);
	};

	public boolean isAlliedTo(Entity p_33314_) {
		if (super.isAlliedTo(p_33314_)) {
			return true;
		} else if (p_33314_ instanceof LivingEntity living&& (living instanceof ChuckleskullEntity || living instanceof RotspiteEntity)) {
			return this.getTeam() == null && p_33314_.getTeam() == null;
		} else {
			return false;
		}
	}

	public TogeEntity(EntityType<? extends TogeEntity> entityType, Level level) {
		super(entityType, level);
		setMaxUpStep(1.1f);
		xpReward = 300;
		this.armorDropChances[EquipmentSlot.HEAD.getIndex()] = 0.25f;
		this.setCanPickUpLoot(true);
		if (OtherMainConfig.BossBaseAttributeCanUseConfig) {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(OtherMainConfig.TOGEMaxHealth);
			this.setHealth(this.getMaxHealth());
			this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(OtherMainConfig.TOGEMeleeDamage);
			this.getAttribute(Attributes.ARMOR).setBaseValue(OtherMainConfig.TOGEArmor);
			this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(OtherMainConfig.TOGEMovementSpeed);
			this.getAttribute(Attributes.ATTACK_KNOCKBACK).setBaseValue(OtherMainConfig.TOGEAttackKnockback);
			this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(OtherMainConfig.TOGEKnockbackResistance);
		}
		if (level.isClientSide) {
			BossBarEvent.BOSSES.add(this);
		}
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MAX_HEALTH, 1024.5);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 15.9);
		builder = builder.add(Attributes.ARMOR, 20.5);
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.25);
		builder = builder.add(Attributes.ATTACK_KNOCKBACK, 0.6);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1f);
		builder = builder.add(Attributes.FOLLOW_RANGE, 64);
		return builder;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new BreedGoal(this, 1.0D));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2f, true) {
			protected void checkAndPerformAttack(LivingEntity p_25557_, double p_25558_) {
				if (this.mob.isWithinMeleeAttackRange(p_25557_) && TogeEntity.this.getAttackTick() <= 0) {
					this.resetAttackCooldown();
					this.mob.swing(InteractionHand.MAIN_HAND);
					this.mob.doHurtTarget(p_25557_);
				}
			}
		});
		this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, TogeEntity.class, 8.0F));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, LivingEntity.class, 8.0F));
		this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.2f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, PathfinderMob.class, false, PREY_SELECTOR));
		this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<TogeEntity>(this, false));
		this.targetSelector.addGoal(1, new HelpAlliesGoal(this, LivingEntity.class, false, false, livingEntity -> livingEntity instanceof LivingEntity));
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

	public void setAttackTick(int n){
		this.getEntityData().set(ATTACK_TICK, n);
	}
	public int getAttackTick(){
		return this.getEntityData().get(ATTACK_TICK);
	}
	public void setSpecialAttackCooldown(int n){
		this.getEntityData().set(SPECIAL_ATTACK_COOLDOWN, n);
	}
	public int getSpecialAttackCooldown(){
		return this.getEntityData().get(SPECIAL_ATTACK_COOLDOWN);
	}
	public void setSpecialAttackTick(int n){
		this.getEntityData().set(SPECIAL_ATTACK_TICK, n);
	}
	public int getSpecialAttackTick(){
		return this.getEntityData().get(SPECIAL_ATTACK_TICK);
	}
	public void setSpecialAttackUse(int n){
		this.getEntityData().set(SPECIAL_ATTACK_USE, n);
	}
	public int getSpecialAttackUse(){
		return this.getEntityData().get(SPECIAL_ATTACK_USE);
	}
	public boolean specialAction() {
		return this.getSpecialAttackTick() > 0 ||
				this.startTick > 0;
	}
	public void setAttackWalkAnim(int n){
		this.getEntityData().set(ATTACK_WALK_ANIM, n);
	}
	public int getAttackWalkAnim(){
		return this.getEntityData().get(ATTACK_WALK_ANIM);
	}
	//动画
	public void setAnimTick(int n){
		this.getEntityData().set(ANIM_TICK, n);
	}
	public int getAnimTick(){
		return this.getEntityData().get(ANIM_TICK);
	}
	public void setAnimationState(String input) {
		this.setAnimationState(this.getAnimationState(input));
	}
	public void setAnimationState(int id) {
		this.entityData.set(ANIM_STATE, id);
	}
	public int getAnimationState(String animation) {
		if (Objects.equals(animation, "start")){
			return 1;
		}
		else if (Objects.equals(animation, "attack1")){
			return 2;
		}
		else if (Objects.equals(animation, "attack2")){
			return 3;
		}
		else if (Objects.equals(animation, "dead")){
			return 4;
		}
		else {
			return 0;
		}
	}
	public List<AnimationState> getAllAnimations(){
		List<AnimationState> list = new ArrayList<>();
		list.add(this.startAnimationState);
		list.add(this.attack1AnimationState);
		list.add(this.attack2AnimationState);
		list.add(this.deadAnimationState);
		return list;
	}
	public void stopMostAnimation(AnimationState exception){
		for (AnimationState state : this.getAllAnimations()){
			if (state != exception) {
				state.stop();
			}
		}
	}
	public void stopAllAnimation(){
		for (AnimationState state : this.getAllAnimations()){
			state.stop();
		}
	}

	//无敌宇宙发光
	public boolean isTogeGlow() {
		return this.getEntityData().get(IS_TOGE_GLOW);
	}
	public void setTogeGlow(boolean bl) {
        super.setTogeGlow(bl);
    }

	@Override
	public void addAdditionalSaveData(CompoundTag compoundTag) {
		super.addAdditionalSaveData(compoundTag);
		compoundTag.putInt("AnimTick", this.getAnimTick());
		compoundTag.putInt("AttackWalkAnim", this.getAttackWalkAnim());
		compoundTag.putInt("AttackTick", this.getAttackTick());
		compoundTag.putInt("SpecialAttackCooldown", this.getSpecialAttackCooldown());
		compoundTag.putInt("SpecialAttackTick", this.getSpecialAttackTick());
		compoundTag.putInt("SpecialAttackUse", this.getSpecialAttackUse());
		this.addPersistentAngerSaveData(compoundTag);
	}
	@Override
	public void readAdditionalSaveData(CompoundTag compoundTag) {
		super.readAdditionalSaveData(compoundTag);
		this.setAnimTick(compoundTag.getInt("AnimTick"));
		this.setAttackTick(compoundTag.getInt("AttackTick"));
		this.setAttackWalkAnim(compoundTag.getInt("AttackWalkAnim"));
		this.setSpecialAttackCooldown(compoundTag.getInt("SpecialAttackCooldown"));
		this.setSpecialAttackTick(compoundTag.getInt("SpecialAttackTick"));
		this.setSpecialAttackUse(compoundTag.getInt("SpecialAttackUse"));
		this.setHealthTrue(compoundTag.getFloat("Health"));
		this.readPersistentAngerSaveData(this.level(), compoundTag);
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
		this.level().explode(this, this.getX(), this.getY(), this.getZ(), (float) 4, Level.ExplosionInteraction.NONE);
		this.level().explode(ageableMob, ageableMob.getX(), ageableMob.getY(), ageableMob.getZ(), (float) 4, Level.ExplosionInteraction.NONE);
		return null;
	}
	@Override
	public boolean isBaby() {
		return false;
	}
	@Override
	public boolean isFood(ItemStack itemStack) {
		return itemStack.is(Items.DIAMOND) && !(this.getTarget() instanceof Player);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.getEntityData().define(ANIM_STATE, 0);
		this.getEntityData().define(ANIM_TICK, 0);
		this.getEntityData().define(ATTACK_WALK_ANIM, 0);
		this.getEntityData().define(ATTACK_TICK, 0);
		this.getEntityData().define(SPECIAL_ATTACK_COOLDOWN, 0);
		this.getEntityData().define(SPECIAL_ATTACK_TICK, 0);
		this.getEntityData().define(SPECIAL_ATTACK_USE, 0);
		this.getEntityData().define(IS_TOGE_GLOW, true);
	}
	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
		if (ANIM_STATE.equals(entityDataAccessor)) {
			if (this.level().isClientSide()) {
				switch (this.entityData.get(ANIM_STATE)){
					case 0:
						this.stopAllAnimation();
						break;
					case 1:
						this.startAnimationState.startIfStopped(this.tickCount);
						this.stopMostAnimation(this.startAnimationState);
						break;
					case 2:
						this.attack1AnimationState.startIfStopped(this.tickCount);
						this.stopMostAnimation(this.attack1AnimationState);
						break;
					case 3:
						this.attack2AnimationState.startIfStopped(this.tickCount);
						this.stopMostAnimation(this.attack2AnimationState);
						break;
					case 4:
						this.deadAnimationState.startIfStopped(this.tickCount);
						this.stopMostAnimation(this.deadAnimationState);
						break;
				}
			}
		}
		super.onSyncedDataUpdated(entityDataAccessor);
	}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide() && getBossMusic() != null) {
			if (!isSilent() && this.isAlive()) {
				this.level().broadcastEntityEvent(this, (byte)67);
			}
			else {
				this.level().broadcastEntityEvent(this, (byte)68);
			}
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide) {
			this.updatePersistentAnger((ServerLevel) this.level(), true);
		}
		//
		if (!this.level().isClientSide()) {
			this.setAttackTick(Math.max(0, this.getAttackTick() - 1));
		}
		if (this.getAttackTick() == 10 && this.isAlive() && this.getSpecialAttackTick() <= 0) {
			this.trueHurt();
		}
		if (this.getAttackTick() > 18 || this.getSpecialAttackTick() > 15) {
			if (this.getTarget() != null) {
				this.getLookControl().setLookAt(this.getTarget(), 360f, 360f);
				this.lookAt(this.getTarget(), 360f, 360f);
			}
		}
		//
		if (!this.level().isClientSide()) {
			this.setAnimTick(Math.max(-1, this.getAnimTick() - 1));
		}
		if (this.getAnimTick() == 0) {
			if (!this.level().isClientSide()) {
				this.setAnimationState(0);
			}
		}
		//
		if (this.level() instanceof ServerLevel _level) {
			if (this.getRandom().nextInt(1, 20) < 10) {
				_level.sendParticles(ParticleTypes.PORTAL, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 3, 0, 0, 0, 0);
			}
		}
		//
		if (this.isAggressive() && !this.getMainHandItem().isEmpty() && !this.specialAction() && this.getAttackTick() <= 0 && this.getSpecialAttackTick() <= 0) {
			if (!this.level().isClientSide()) {
				this.setAttackWalkAnim(Math.min(this.getAttackWalkAnim() + 1, 10));
			}
		}
		else {
			if (!this.level().isClientSide()) {
				this.setAttackWalkAnim(Math.max(this.getAttackWalkAnim() - 1, 0));
			}
		}
		//
		this.idleAnimationState.startIfStopped(this.tickCount);
		//
		if (this.isAlive() && this.isAggressive() && talk < 14) {
			if (this.talkTick > 0)
				this.talkTick --;
			else {
				if (!this.level().isClientSide() && this.level() instanceof ServerLevel) {
					double x = this.getX();
					double y = this.getY();
					double z = this.getZ();
					AABB area = new AABB(x - 64, y - 64, z - 64, x + 64, y + 64, z + 64);
					List<ServerPlayer> nearbyPlayers = level().getEntitiesOfClass(ServerPlayer.class, area);
					for (Player player : nearbyPlayers) {
						player.sendSystemMessage(Component.translatable("talk.toges.toge_" + (talk + 1), this.getName()).withStyle(ChatFormatting.DARK_PURPLE));
						player.displayClientMessage(Component.translatable("talk.toges.toge_" + (talk + 1), this.getName()).withStyle(ChatFormatting.DARK_PURPLE), true);
					}
					this.talkTick = 120;
					this.talk ++;
				}
			}
		}
	}

	@Override
	public boolean doHurtTarget(Entity entity) {
		if (this.startTick > 0) {
			return false;
		}
		if (this.specialAction() || this.getAttackTick() > 0) {
			return false;
		}
		if (!this.level().isClientSide()) {
			if (this.level().getRandom().nextFloat() > 0.5f) {
				this.setAttackTick(20);
				this.setAnimTick(20);
				this.setAnimationState("attack1");
			}
			else {
				this.setAttackTick(20);
				this.setAnimTick(20);
				this.setAnimationState("attack2");
			}
		}
		return true;
	}
	//限伤机制×玩家增伤机制
	@Override
	public boolean hurt(DamageSource damagesource, float amount) {
		Entity attackBy = damagesource.getEntity();
		if (isInvulnerableTo(damagesource)) {
			return super.hurt(damagesource, amount);
		}
		if (this.hurtAboutTick > 0 && !(attackBy instanceof Player)) {
			return false;
		}
		if (attackBy instanceof Player){
			amount *= (float)OtherMainConfig.TOGEAttackByPlayerMultiplier;
			amount = Math.max((float)OtherMainConfig.TOGEAttackByPlayerMinDamage, amount);
			this.invulnerableTime = 0;
		}
		if (amount > (float)OtherMainConfig.TOGEDamageCap) {
			amount = (float)OtherMainConfig.TOGEDamageCap;
		}
		this.hurtAboutTick = 10;
		return togeHurt(damagesource, amount);
	}

	public boolean trueHurt() {
		if (!this.isSilent()) {
			this.playSound(TogesSoundEvents.TOGE_ATTACK, 5.0f, 0.75f + this.getRandom().nextFloat());
		}
		List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getAttackBoundingBox().inflate(0.5));
		for (LivingEntity hurt : list) {
			if (hurt == null) continue;
			if ((this.distanceToSqr(hurt)) > 64) continue;
			if (hurt instanceof TogeEntity togeEntity && togeEntity.getTarget() != this && this.getTarget() != togeEntity) continue;
			if (hurt.isAlliedTo(this) && !(hurt instanceof Mob mob && mob.getTarget() == this) && this.getTarget() != hurt) continue;
			if (!this.hasLineOfSight(hurt)) continue;
			if (!canSee(hurt, this)) continue;
			attackBegin(this, hurt);
			attackAfter(this, hurt, 1.0f, 1.0f, true,
					(float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE)
					* (hurt instanceof Player ? 1.0f : 2.0f)
					+ (hurt.getMaxHealth() > 20 ? hurt.getMaxHealth() * (float)OtherMainConfig.TOGEAttackPercentage/100  : 0)));
			double d = -Mth.sin(this.getYRot() * 0.017453292f);
			double d2 = Mth.cos(this.getYRot() * 0.017453292f);
			if (this.level() instanceof ServerLevel serverLevel) {
				for (int i = 0; i < 15; ++i) {
					double xs = this.getX() + d + (this.getRandom().nextFloat() - 0.5f) * 2 - (this.getX() - hurt.getX())/2;
					double ys = this.getY(0.5) + this.getRandom().nextFloat() - 0.5f - (this.getY() - hurt.getY())/2;
					double zs = this.getZ() + d2 + (this.getRandom().nextFloat() - 0.5f) * 2 - (this.getZ() - hurt.getZ())/2;
					serverLevel.sendParticles(ParticleTypes.PORTAL, xs, ys, zs, 0, d, 0.0, d2, 0.0);
					serverLevel.sendParticles(ParticleTypes.POOF, xs, ys, zs, 0, d, 0.0, d2, 0.0);
				}
			}
		}
		{
			float f1 = this.yBodyRot;
			float f2 = this.getXRot();
			float f3 = -Mth.sin(f1 * 0.017453292f) * Mth.cos(f2 * 0.017453292f);
			float f4 = -Mth.sin(f2 * 0.017453292f);
			float f5 = Mth.cos(f1 * 0.017453292f) * Mth.cos(f2 * 0.017453292f);
			float f6 = Mth.sqrt(f3 * f3 + f4 * f4 + f5 * f5);
			float f7 = 0.15f;
			this.setOnGround(false);
			this.setDeltaMovement(this.getDeltaMovement().add(f3 *= f7 / f6 * 2, 0.15, f5 *= f7 / f6 * 2));
		}
		return true;
	}
	public static void attackBegin(LivingEntity attacker, Entity hurt) {
		int i = EnchantmentHelper.getFireAspect(attacker);
		if (i > 0) {
			hurt.setSecondsOnFire(i * 4);
		}
	}
	public static boolean attackAfter(LivingEntity attacker, Entity hurt, float damageBase, float knockbackBase, boolean useCustomNumber, float customNumber) {
		if (!hurt.isAlive()) {
			return false;
		}
		float f = 0;
		float f1 = 0;
		if (attacker.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
			f = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
		};
		if (attacker.getAttribute(Attributes.ATTACK_KNOCKBACK) != null) {
			f1 = (float)attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
		}
		if (hurt instanceof LivingEntity livingEntity) {
			f += EnchantmentHelper.getDamageBonus(attacker.getMainHandItem(),livingEntity.getMobType());
			f1 += (float)EnchantmentHelper.getKnockbackBonus(attacker);
		}
		if (useCustomNumber) {
			f = customNumber;
		}
		if (f <= 0) {
			return false;
		}
		boolean bl;
		if (useCustomNumber) {
			bl = hurt.hurt(attacker.damageSources().mobAttack(attacker), f);
		}
		else {
			bl = hurt.hurt(attacker.damageSources().mobAttack(attacker), f * damageBase);
		}
		if (bl) {
			if (f1 > 0.0F && hurt instanceof LivingEntity livingEntity) {
				livingEntity.knockback((f1 * knockbackBase), Mth.sin(attacker.getYRot() * ((float)Math.PI / 180F)), (-Mth.cos(attacker.getYRot() * ((float)Math.PI / 180F))));
				attacker.setDeltaMovement(attacker.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
			}
			if (hurt instanceof Player player) {
				maybeDisableShield(player, attacker.getMainHandItem(), player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY, attacker);
			}
			attacker.doEnchantDamageEffects(attacker, hurt);
			attacker.setLastHurtMob(hurt);
		}
		return bl;
	}


	@Override
	public void tickDeath() {
		if(deathTime <= 0) {
			if (!this.level().isClientSide()) {
				this.setAnimTick(40);
				this.setAnimationState("dead");
			}
		}
		++this.deathTime;
		if (this.deathTime >= 40 && !this.level().isClientSide() && !this.isRemoved()) {
			if (this.isFight) {
				PlayerTeam teams = (PlayerTeam) this.getTeam();
				TogeNecromancerEntity togeEntity = this.convertTo(TogesEntityType.TOGE_NECROMANCER.get(), true);
				net.minecraftforge.event.ForgeEventFactory.onLivingConvert(this, togeEntity);
				if (this.level() instanceof ServerLevel serverLevel) {
					if (togeEntity != null) {
						togeEntity.setHealthTrue(togeEntity.getMaxHealth());
						togeEntity.isFight = true;
						if (teams != null) {
							serverLevel.getScoreboard().addPlayerToTeam(togeEntity.getStringUUID(), teams);
						}
					}
				}
			}
			else {
				SigmaPigEntity togeEntity = this.convertTo(TogesEntityType.SIGMA_PIG.get(), true);
				net.minecraftforge.event.ForgeEventFactory.onLivingConvert(this, togeEntity);
                if (togeEntity != null) {
                    togeEntity.setTogeGlow(true);
                }
            }
		}
	}

	@Nullable
	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverLevelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag compoundTag) {
		RandomSource randomSource = serverLevelAccessor.getRandom();
		if (!this.level().isClientSide()) {
			this.setAnimTick(40);
			this.setAnimationState("start");
		}
		if (!this.isSilent()) {
			this.playSound(TogesSoundEvents.TOGE_START, 5.0f, 1.0F);
		}
		super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData, compoundTag);
		if (mobSpawnType != MobSpawnType.CONVERSION) {
			if (newSpawn == 0) {
				this.populateDefaultEquipmentSlots(randomSource, difficultyInstance);
				this.populateDefaultEquipmentEnchantments(randomSource, difficultyInstance);
				this.setItemSlot(EquipmentSlot.MAINHAND, Items.STONE_SWORD.getDefaultInstance());
				newSpawn = 1;
			}
		}
		return spawnGroupData;
	}


	private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
	private int remainingPersistentAngerTime;
	private UUID persistentAngerTarget;

	@Override
	public void startPersistentAngerTimer() {
		this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
	}

	@Override
	public void setRemainingPersistentAngerTime(int n) {
		this.remainingPersistentAngerTime = n;
	}

	@Override
	public int getRemainingPersistentAngerTime() {
		return this.remainingPersistentAngerTime;
	}

	@Override
	public void setPersistentAngerTarget(UUID uUID) {
		this.persistentAngerTarget = uUID;
	}

	@Override
	public UUID getPersistentAngerTarget() {
		return this.persistentAngerTarget;
	}
}
