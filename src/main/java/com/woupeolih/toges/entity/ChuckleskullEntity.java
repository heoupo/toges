package com.woupeolih.toges.entity;

import com.woupeolih.toges.entity.toge.TogeBaseEntity;
import com.woupeolih.toges.entity.toge.TogeEntity;
import com.woupeolih.toges.goal.HelpAlliesGoal;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ChuckleskullEntity extends AbstractSkeleton {
	public AnimationState startAnimationState = new AnimationState();
	public AnimationState idleAnimationState = new AnimationState();
	public AnimationState attackAnimationState = new AnimationState();
	private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(ChuckleskullEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIM_TICK = SynchedEntityData.defineId(ChuckleskullEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> NORMAL = SynchedEntityData.defineId(ChuckleskullEntity.class, EntityDataSerializers.BOOLEAN);

	public ChuckleskullEntity(EntityType<? extends ChuckleskullEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
	}

	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(1, new HelpAlliesGoal(this, LivingEntity.class, false, false, livingEntity -> livingEntity instanceof LivingEntity));
	}
	public boolean isAlliedTo(Entity p_33314_) {
		if (super.isAlliedTo(p_33314_)) {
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
	public boolean isLeftHanded() {
		return false;
	}
	protected AbstractArrow getArrow(ItemStack p_33846_, float p_33847_) {
		AbstractArrow abstractarrow = super.getArrow(p_33846_, p_33847_);
		if (abstractarrow instanceof Arrow arrow) {
			arrow.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10));
		}
		return abstractarrow;
	}
	@Override
	protected void dropCustomDeathLoot(DamageSource damageSource, int n, boolean bl) {
		Creeper creeper;
		super.dropCustomDeathLoot(damageSource, n, bl);
		Entity entity = damageSource.getEntity();
		if (entity instanceof Creeper && (creeper = (Creeper)entity).canDropMobsSkull()) {
			creeper.increaseDroppedSkulls();
			this.spawnAtLocation(TogesItems.CHUCKLESKULL_SKULL.get());
		}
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
	public void addAdditionalSaveData(CompoundTag compoundTag) {
		super.addAdditionalSaveData(compoundTag);
		compoundTag.putInt("AnimTick", this.getAnimTick());
		compoundTag.putBoolean("Normal", this.isNormal());
	}
	@Override
	public void readAdditionalSaveData(CompoundTag compoundTag) {
		super.readAdditionalSaveData(compoundTag);
		this.setAnimTick(compoundTag.getInt("AnimTick"));
		this.setNormal(compoundTag.getBoolean("Normal"));
	}
	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.getEntityData().define(ANIM_STATE, 0);
		this.getEntityData().define(ANIM_TICK, 0);
		this.getEntityData().define(NORMAL, false);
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
		this.idleAnimationState.startIfStopped(this.tickCount);
	}

	@Nullable
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34297_, DifficultyInstance p_34298_, MobSpawnType p_34299_, @Nullable SpawnGroupData p_34300_, @Nullable CompoundTag p_34301_) {
		if (!this.level().isClientSide()) {
			this.setAnimTick(20);
			this.setAnimationState("start");
		}
		p_34300_ = super.finalizeSpawn(p_34297_, p_34298_, p_34299_, p_34300_, p_34301_);
		this.setCanPickUpLoot(true);
		return p_34300_;
	}
}
