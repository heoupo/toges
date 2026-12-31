package com.woupeolih.toges.entity;

import com.woupeolih.toges.entity.boss.toge.TogeBaseEntity;
import com.woupeolih.toges.entity.summoned.TemperedChuckleskullEntity;
import com.woupeolih.toges.goal.HelpAlliesGoal;
import com.woupeolih.toges.goal.TMeleeAttackGoal;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class ChuckleskullEntity extends AbstractSkeleton {
	public AnimationState startAnimationState = new AnimationState();
	public AnimationState idleAnimationState = new AnimationState();
	public AnimationState attackAnimationState = new AnimationState();
	public AnimationState idleBowRightAnimationState = new AnimationState();
	public AnimationState idleBowLeftAnimationState = new AnimationState();
	private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(ChuckleskullEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIM_TICK = SynchedEntityData.defineId(ChuckleskullEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> NORMAL = SynchedEntityData.defineId(ChuckleskullEntity.class, EntityDataSerializers.BOOLEAN);

	public ChuckleskullEntity(EntityType<? extends ChuckleskullEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
	}
	protected Goal meleeGoal;
	protected Goal bowGoal;
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(1, new HelpAlliesGoal(this, LivingEntity.class, false, false, livingEntity -> livingEntity instanceof LivingEntity));
	}
	@Override
	protected boolean considersEntityAsAlly(Entity p_33314_) {
		if (super.considersEntityAsAlly(p_33314_)) {
			return true;
		} else if (p_33314_ instanceof LivingEntity living&& (living instanceof ChuckleskullEntity || living instanceof RotspiteEntity || living instanceof TogeBaseEntity)) {
			return this.getTeam() == null && p_33314_.getTeam() == null;
		} else {
			return false;
		}
	}

	protected SoundEvent getAmbientSound() {
		return TogesSoundEvents.CHUCKLESKULL_AMBIENT;
	}

	protected SoundEvent getHurtSound(DamageSource p_33579_) {
		return SoundEvents.SKELETON_HURT;
	}

	protected SoundEvent getDeathSound() {
		return SoundEvents.SKELETON_DEATH;
	}
	@Override
	protected SoundEvent getStepSound() {
		return SoundEvents.SKELETON_STEP;
	}

	protected AbstractArrow getArrow(ItemStack p_33846_, float p_33847_, @Nullable ItemStack weapon) {
		AbstractArrow abstractarrow = super.getArrow(p_33846_, p_33847_, weapon);
		if (abstractarrow instanceof Arrow arrow) {
			arrow.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10));
		}
		return abstractarrow;
	}
	@Override
	public void dropFromLootTable(ServerLevel serverLevel, DamageSource damageSource, boolean playerKilled, ResourceKey<LootTable> lootTable, Consumer<ItemStack> itemStackConsumer) {
		// TODO 26.4: Creeper#canDropMobsSkull/increaseDroppedSkulls were removed; vanilla 26.4.1 now drops charged-creeper
		// heads in Creeper#killedEntity via BuiltInLootTables.CHARGED_CREEPER. Feed the mod's custom skull into that
		// consumer so the creeper's single-head quota (its private droppedSkulls counter) is still respected.
		if (BuiltInLootTables.CHARGED_CREEPER.equals(lootTable) && damageSource.getEntity() instanceof Creeper creeper && creeper.isPowered()) {
			itemStackConsumer.accept(new ItemStack(TogesItems.CHUCKLESKULL_SKULL.get()));
			return;
		}
		super.dropFromLootTable(serverLevel, damageSource, playerKilled, lootTable, itemStackConsumer);
	}


	public void setNormal(boolean n){
		this.getEntityData().set(NORMAL, n);
	}
	public boolean isNormal(){
		return this.getEntityData().get(NORMAL);
	}
	public void setCustomName(@Nullable Component component) {
		super.setCustomName(component);
		this.setNormal(component != null && component.getString().equals("Normal"));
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
		else if (Objects.equals(animation, "attack")){
			return 2;
		}
		else {
			return 0;
		}
	}
	public List<AnimationState> getAllAnimations(){
		List<AnimationState> list = new ArrayList<>();
		list.add(this.startAnimationState);
		list.add(this.attackAnimationState);
		list.add(this.idleBowRightAnimationState);
		list.add(this.idleBowLeftAnimationState);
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
	@Override
	public void addAdditionalSaveData(ValueOutput valueOutput) {
		super.addAdditionalSaveData(valueOutput);
		valueOutput.putInt("AnimTick", this.getAnimTick());
		valueOutput.putBoolean("Normal", this.isNormal());
	}
	@Override
	public void readAdditionalSaveData(ValueInput valueInput) {
		super.readAdditionalSaveData(valueInput);
		this.setAnimTick(valueInput.getIntOr("AnimTick", 0));
		this.setNormal(valueInput.getBooleanOr("Normal", false));
	}
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ANIM_STATE, 0);
		builder.define(ANIM_TICK, 0);
		builder.define(NORMAL, false);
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
						this.attackAnimationState.startIfStopped(this.tickCount);
						this.stopMostAnimation(this.attackAnimationState);
						break;
				}
			}
		}
		super.onSyncedDataUpdated(entityDataAccessor);
	}
	@Override
	public void reassessWeaponGoal() {
		if (this.level() == null || this.level().isClientSide()) {
			return;
		}
		if (this.meleeGoal == null) {
			this.meleeGoal = this.createMeleeGoal();
		}
		if (this.bowGoal == null) {
			this.bowGoal = this.createBowGoal();
		}
		this.goalSelector.removeGoal(this.meleeGoal);
		this.goalSelector.removeGoal(this.bowGoal);

		ItemStack stack = this.getItemInHand(
				ProjectileUtil.getWeaponHoldingHand(this, item -> item instanceof BowItem));

		if (stack.getItem() instanceof BowItem) {
			this.tuneBowGoal(this.bowGoal);
			this.goalSelector.addGoal(4, this.bowGoal);
		} else {
			this.goalSelector.addGoal(4, this.meleeGoal);
		}
	}


	protected Goal createMeleeGoal() {
		return new TMeleeAttackGoal(this, 1.2, false, 1.0, 20);
	}


	protected Goal createBowGoal() {
		return new RangedBowAttackGoal<>(this, 1.0F, this.getBowAttackInterval(), 15.0F);
	}


	protected int getBowAttackInterval() {
        this.level();
        return this.level().getDifficulty() != Difficulty.HARD ? 40 : 20;
	}


	protected void tuneBowGoal(Goal goal) {
		if (goal instanceof RangedBowAttackGoal<?> rangedBow) {
			rangedBow.setMinAttackInterval(this.getBowAttackInterval());
		}
	}
	@Override
	public void aiStep() {
		super.aiStep();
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
		if (this.isAggressive()) {
			InteractionHand hand = ProjectileUtil.getWeaponHoldingHand(
					this, item -> item instanceof BowItem);
			ItemStack itemstack = this.getItemInHand(hand);

			if (itemstack.getItem() instanceof BowItem) {
				this.idleAnimationState.stop();

				if (hand == InteractionHand.MAIN_HAND && !this.isLeftHanded()
						|| hand == InteractionHand.OFF_HAND && this.isLeftHanded()) {
					this.idleBowLeftAnimationState.stop();
					this.idleBowRightAnimationState.startIfStopped(this.tickCount);
				} else {
					this.idleBowRightAnimationState.stop();
					this.idleBowLeftAnimationState.startIfStopped(this.tickCount);
				}
			}
		} else {
			this.idleBowRightAnimationState.stop();
			this.idleBowLeftAnimationState.stop();
			this.idleAnimationState.startIfStopped(this.tickCount);
		}
	}

	@Nullable
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34297_, DifficultyInstance p_34298_, EntitySpawnReason p_34299_, @Nullable SpawnGroupData p_34300_) {
		if (!this.level().isClientSide()) {
			this.setAnimTick(20);
			this.setAnimationState("start");
		}
		p_34300_ = super.finalizeSpawn(p_34297_, p_34298_, p_34299_, p_34300_);
		this.setCanPickUpLoot(true);
		return p_34300_;
	}
}
