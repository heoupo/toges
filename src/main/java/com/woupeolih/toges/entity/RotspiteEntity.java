package com.woupeolih.toges.entity;

import com.woupeolih.toges.entity.boss.toge.TogeBaseEntity;
import com.woupeolih.toges.goal.HelpAlliesGoal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RotspiteEntity extends Zombie {
	public AnimationState startAnimationState = new AnimationState();
	public AnimationState idleAnimationState = new AnimationState();
	public AnimationState attackAnimationState = new AnimationState();
	private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(RotspiteEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIM_TICK = SynchedEntityData.defineId(RotspiteEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> NORMAL = SynchedEntityData.defineId(RotspiteEntity.class, EntityDataSerializers.BOOLEAN);

	public RotspiteEntity(EntityType<? extends RotspiteEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
		this.setCanPickUpLoot(true);
		this.refreshDimensions();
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

	protected void registerGoals() {
		this.addBehaviourGoals();
	}

	protected void addBehaviourGoals() {
		this.goalSelector.addGoal(0, new EatGoal());
		this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0D, false));
		this.goalSelector.addGoal(6, new MoveThroughVillageGoal(this, 1.0D, true, 4, this::canBreakDoors));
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

	class EatGoal extends Goal {
		private int cooldown;
		public boolean canUse() {
			if (this.cooldown > RotspiteEntity.this.tickCount || RotspiteEntity.this.isUsingItem()) {
				return false;
			} else {
				List<ItemEntity> list = RotspiteEntity.this.level().getEntitiesOfClass(ItemEntity.class, RotspiteEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> RotspiteEntity.this.canHoldItem(itemEntity.getItem()));
				return !list.isEmpty();
			}
		}
		public void start() {
			List<ItemEntity> list = RotspiteEntity.this.level().getEntitiesOfClass(ItemEntity.class, RotspiteEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> RotspiteEntity.this.canHoldItem(itemEntity.getItem()));
			list.removeIf(itemEntity -> RotspiteEntity.this.canHoldItem(list.get(0).getItem()));
			if (!list.isEmpty()) {
				RotspiteEntity.this.getNavigation().moveTo(list.get(0), (double)1.2F);
			}
			this.cooldown = 0;
		}
		public void stop() {
			this.cooldown = RotspiteEntity.this.tickCount + RotspiteEntity.this.random.nextInt(100);
		}
		public void tick() {
			List<ItemEntity> list = RotspiteEntity.this.level().getEntitiesOfClass(ItemEntity.class, RotspiteEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> RotspiteEntity.this.canHoldItem(itemEntity.getItem()));
			ItemStack itemstack = RotspiteEntity.this.getItemBySlot(EquipmentSlot.MAINHAND);
			if (itemstack.isEmpty() && !list.isEmpty()) {
				RotspiteEntity.this.getNavigation().moveTo(list.get(0), (double)1.2F);
			}
		}
	}

	public ItemStack equipItemIfPossible(ServerLevel level, ItemStack p_255842_) {
		EquipmentSlot equipmentslot = this.getEquipmentSlotForItem(p_255842_);
		if (!this.isEquippableInSlot(p_255842_, equipmentslot)) {
			return ItemStack.EMPTY;
		}
		ItemStack itemstack = this.getItemBySlot(equipmentslot);
		boolean flag = this.canReplaceCurrentItem(p_255842_, itemstack, equipmentslot);
		if (equipmentslot.isArmor() && !flag) {
			equipmentslot = EquipmentSlot.MAINHAND;
			itemstack = this.getItemBySlot(equipmentslot);
			flag = itemstack.isEmpty();
		}
		if (isFood(p_255842_) && !flag) {
			equipmentslot = EquipmentSlot.OFFHAND;
			itemstack = this.getItemBySlot(equipmentslot);
			flag = itemstack.isEmpty();
		}
		else if (flag && this.canHoldItem(p_255842_)) {
			double d0 = (double)this.getDropChances().byEquipment(equipmentslot);
			if (!itemstack.isEmpty() && (double)Math.max(this.random.nextFloat() - 0.1F, 0.0F) < d0) {
				this.spawnAtLocation(level, itemstack);
			}

			if (equipmentslot.isArmor() && p_255842_.getCount() > 1) {
				ItemStack itemstack1 = p_255842_.copyWithCount(1);
				this.setItemSlotAndDropWhenKilled(equipmentslot, itemstack1);
				this.setPersistenceRequired();
				return itemstack1;
			} else {
				this.setItemSlotAndDropWhenKilled(equipmentslot, p_255842_);
				this.setPersistenceRequired();
				return p_255842_;
			}
		}
		return ItemStack.EMPTY;
	}
	public boolean isFood(ItemStack itemStack) {
		return itemStack.has(DataComponents.FOOD);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.getMainHandItem().has(DataComponents.FOOD)) {
			this.startUsingItem(InteractionHand.MAIN_HAND);
		}
		if (this.getMainHandItem().has(DataComponents.FOOD)) {
			this.startUsingItem(InteractionHand.OFF_HAND);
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
		this.idleAnimationState.startIfStopped(this.tickCount);
	}

	@Override
	protected void completeUsingItem() {
		// TODO 26.4: LivingEntity#eat(Level, ItemStack, FoodProperties) was removed; food consumption now goes through
		// Consumable#onConsume. Preserve this mob's extra heal/burp/entity-event when a food item finishes being used.
		InteractionHand hand = this.getUsedItemHand();
		ItemStack useItem = this.getUseItem();
		FoodProperties foodProperties = useItem.get(DataComponents.FOOD);
		boolean willConsume = this.isUsingItem() && !useItem.isEmpty() && useItem.equals(this.getItemInHand(hand));
		if (willConsume && foodProperties != null) {
			this.heal(foodProperties.nutrition());
			this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_BURP, this.getSoundSource(), 0.5F, this.level().getRandom().nextFloat() * 0.1F + 0.9F);
			this.level().broadcastEntityEvent(this, (byte)6);
		}
		super.completeUsingItem();
	}
	protected boolean convertsInWater() {
		return false;
	}


	@Override
	public EntityDimensions getDefaultDimensions(Pose pose) {
		EntityDimensions dimensions = super.getDefaultDimensions(pose).scale(1f, this.isNormal() ? 1.3f : 1f);
		float eyeHeight = this.isNormal()
				? (this.isBaby() ? 0.93F : 1.74F)
				: (this.isBaby() ? 0.2f : 0.24f);
		return dimensions.withEyeHeight(eyeHeight);
	}
	@Override
	public void refreshDimensions() {
		double d = this.getX();
		double d2 = this.getY();
		double d3 = this.getZ();
		super.refreshDimensions();
		this.setPos(d, d2, d3);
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
		else if (Objects.equals(animation, "dead")){
			return 3;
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
		if (NORMAL.equals(entityDataAccessor)) {
			this.refreshDimensions();
		}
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
	public boolean doHurtTarget(ServerLevel serverLevel, Entity p_32892_) {
		if (!this.level().isClientSide()) {
			this.setAnimTick(10);
			this.setAnimationState("attack");
		}
		boolean flag = super.doHurtTarget(serverLevel, p_32892_);
		if (flag && this.getMainHandItem().isEmpty() && p_32892_ instanceof LivingEntity) {
			float f = serverLevel.getCurrentDifficultyAt(this.blockPosition()).getEffectiveDifficulty();
			((LivingEntity)p_32892_).addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20 * (int)f), this);
		}
		return flag;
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
