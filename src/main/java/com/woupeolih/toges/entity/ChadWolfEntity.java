package com.woupeolih.toges.entity;

import com.woupeolih.toges.entity.summoned.TemperedChuckleskullEntity;
import com.woupeolih.toges.goal.EXLeapAtTargetGoal;
import com.woupeolih.toges.init.TogesEntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import javax.annotation.Nullable;
import java.util.List;

public class ChadWolfEntity extends Wolf {
	public ChadWolfEntity(EntityType<? extends ChadWolfEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
		this.setCanPickUpLoot(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MAX_HEALTH, 30);
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.35F);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 18F);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		return builder;
	}

	public float getTailAngle() {
		if (this.isAngry()) {
			return 1.5393804F;
		} else {
			return this.isTame() ? (0.55F - (this.getMaxHealth() - this.getHealth()) * 0.01F) * (float)Math.PI : ((float)Math.PI / 5F);
		}
	}

	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(4, new EXLeapAtTargetGoal(this, 0.4F,0.8F,0.4f));
		this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true) {
			protected void checkAndPerformAttack(LivingEntity p_25557_, double p_25558_) {
				if (this.mob.isWithinMeleeAttackRange(p_25557_) && this.isTimeToAttack()) {
					this.resetAttackCooldown();
					this.mob.swing(InteractionHand.MAIN_HAND);
					this.mob.doHurtTarget(p_25557_);
				}
			}
		});
		this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F));
		this.goalSelector.addGoal(7, new BreedGoal(this, 1.0D));
		this.goalSelector.addGoal(8, new EatGoal());
		this.goalSelector.addGoal(9, new WaterAvoidingRandomStrollGoal(this, 1.0D));
		this.goalSelector.addGoal(10, new BegGoal(this, 8.0F));
		this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
		this.targetSelector.addGoal(3, (new HurtByTargetGoal(this)).setAlertOthers());
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
		this.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(this, Animal.class, false, PREY_SELECTOR));
		this.targetSelector.addGoal(6, new NonTameRandomTargetGoal<>(this, Turtle.class, false, Turtle.BABY_ON_LAND_SELECTOR));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, AbstractSkeleton.class, false));
		this.targetSelector.addGoal(8, new ResetUniversalAngerTargetGoal<>(this, true));
	}
	class EatGoal extends Goal {
		private int cooldown;
		public boolean canUse() {
			if (this.cooldown > ChadWolfEntity.this.tickCount || ChadWolfEntity.this.isTame() || ChadWolfEntity.this.isUsingItem()) {
				return false;
			} else {
				List<ItemEntity> list = ChadWolfEntity.this.level().getEntitiesOfClass(ItemEntity.class, ChadWolfEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> ChadWolfEntity.this.canHoldItem(itemEntity.getItem()));
				return !list.isEmpty();
			}
		}
		public void start() {
			List<ItemEntity> list = ChadWolfEntity.this.level().getEntitiesOfClass(ItemEntity.class, ChadWolfEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> ChadWolfEntity.this.canHoldItem(itemEntity.getItem()));
			list.removeIf(itemEntity -> ChadWolfEntity.this.canHoldItem(list.get(0).getItem()));
			if (!list.isEmpty()) {
				ChadWolfEntity.this.getNavigation().moveTo(list.get(0), (double)1.2F);
			}
			this.cooldown = 0;
		}
		public void stop() {
			this.cooldown = ChadWolfEntity.this.tickCount + ChadWolfEntity.this.random.nextInt(100);
		}
		public void tick() {
			List<ItemEntity> list = ChadWolfEntity.this.level().getEntitiesOfClass(ItemEntity.class, ChadWolfEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> ChadWolfEntity.this.canHoldItem(itemEntity.getItem()));
			ItemStack itemstack = ChadWolfEntity.this.getItemBySlot(EquipmentSlot.MAINHAND);
			if (itemstack.isEmpty() && !list.isEmpty()) {
				ChadWolfEntity.this.getNavigation().moveTo(list.get(0), (double)1.2F);
			}
		}
	}

	@Override
	public boolean canHoldItem(ItemStack itemStack) {
		if (this.isTame())
			return false;
		return isFood(itemStack) && !this.isTame();
	}
	@Override
	public boolean isFood(ItemStack itemStack) {
		return itemStack.has(DataComponents.FOOD) && itemStack.is(ItemTags.MEAT);
	}

	protected SoundEvent getAmbientSound() {
		return SoundEvents.WOLF_AMBIENT;
	}

	protected float getSoundVolume() {
		return 1.0f;
	}
	@Nullable
	public Wolf getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
		return TogesEntityType.CHAD_WOLF.get().create(serverLevel);
	}

	@Override
	protected void applyTamingSideEffects() {
		if (this.isTame()) {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(50);
			this.setHealth(50);
			this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(24f);
		} else {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(30);
			this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(18f);
		}
	}
	@Override
	public void aiStep() {
		super.aiStep();
		if (this.getTarget() != null && this.distanceTo(this.getTarget()) < 8) {
			this.getLookControl().setLookAt(this.getTarget(), 360f, 360f);
			this.lookAt(this.getTarget(), 360f, 360f);
		}
		if (this.getMainHandItem().has(DataComponents.FOOD)) {
			this.startUsingItem(InteractionHand.MAIN_HAND);
		}
	}
	@Override
	public ItemStack eat(Level level, ItemStack itemStack, FoodProperties foodProperties) {
		this.heal(foodProperties != null ? foodProperties.nutrition() : 1f);
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_BURP, this.getSoundSource(), 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
		this.level().broadcastEntityEvent(this, (byte)6);
		return super.eat(level, itemStack, foodProperties);
	}
	//获得攻击力数值
	private float getAttackDamage() {
		return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}
	//给予手持物
	@Override
	public InteractionResult interactAt(Player player, Vec3 vec3, InteractionHand interactionHand) {
		ItemStack itemstack = player.getItemInHand(interactionHand);
		if(this.getOwner() == player && !player.isSpectator() && this.isTame() && !player.isShiftKeyDown() && (player.onGround() || player.isInWater())) {
			EquipmentSlot equipmentSlot = this.getEquipmentSlotForItem(itemstack);
			if (itemstack.isEmpty()) {
				EquipmentSlot equipmentSlot2;
				EquipmentSlot equipmentSlot3 = this.getClickedSlot(vec3);
				EquipmentSlot equipmentSlot4 = equipmentSlot2 = this.isDisabled(equipmentSlot3) ? equipmentSlot : equipmentSlot3;
				if (this.hasItemInSlot(equipmentSlot2) && this.swapItem(player, equipmentSlot2, itemstack, interactionHand)) {
					return InteractionResult.SUCCESS;
				}
			}
			else {
				if (this.swapItem(player, equipmentSlot, itemstack, interactionHand)) {
					return InteractionResult.SUCCESS;
				}
			}
		}
		return super.interactAt(player, vec3, interactionHand);
	}

	private boolean isDisabled(EquipmentSlot equipmentSlot) {
		return equipmentSlot.getType() != EquipmentSlot.Type.HAND;
	}

	private EquipmentSlot getClickedSlot(Vec3 vec3) {
		EquipmentSlot equipmentSlot = EquipmentSlot.MAINHAND;
		boolean bl = this.isBaby();
		double d = bl ? vec3.y * 2.0 : vec3.y;
		if (d >= 1.6 && this.hasItemInSlot(EquipmentSlot.HEAD)) {
			return EquipmentSlot.HEAD;
		}
		if (this.hasItemInSlot(EquipmentSlot.MAINHAND)) return equipmentSlot;
		if (!this.hasItemInSlot(EquipmentSlot.OFFHAND)) return equipmentSlot;
		return EquipmentSlot.OFFHAND;
	}

	private boolean swapItem(Player player, EquipmentSlot equipmentSlot, ItemStack itemStack, InteractionHand interactionHand) {
		equipmentSlot = EquipmentSlot.MAINHAND;
		//常规
		ItemStack itemStack2 = this.getItemBySlot(equipmentSlot);
		if (player.getAbilities().instabuild && itemStack2.isEmpty() && !itemStack.isEmpty()) {
			this.setItemSlot(equipmentSlot, itemStack.copyWithCount(1));
			return true;
		}
		if (!itemStack.isEmpty() && itemStack.getCount() > 1) {
			if (!itemStack2.isEmpty()) {
				return false;
			}
			this.setItemSlot(equipmentSlot, itemStack.split(1));
			return true;
		}
		this.setItemSlot(equipmentSlot, itemStack);
		player.setItemInHand(interactionHand, itemStack2);
		return true;
	}
	//猪与骷髅类免伤
	public boolean hurt(DamageSource damagesource, float amount) {
		Entity attackBy = damagesource.getEntity();
        if (attackBy != null &&
				(attackBy instanceof AbstractPiglin piglin
						|| attackBy instanceof Pig pig
						|| attackBy instanceof HoglinBase hoglin
						|| attackBy instanceof ZombifiedPiglin zombifiedpiglin
						|| attackBy instanceof AbstractSkeleton skeleton
						|| attackBy instanceof SkeletonHorse skeletonHorse
						|| attackBy instanceof WitherBoss wither
						|| attackBy instanceof TemperedChuckleskullEntity chuckleskull
						|| attackBy.getType().is(EntityTypeTags.SKELETONS))) {
            amount /= 5;
        }
        return super.hurt(damagesource, amount);
	}
	public boolean canDisableShield() {
		return true;
	}
	@Override
	public boolean doHurtTarget(Entity entity) {
		float amount = this.getAttackDamage();
		if (entity instanceof AbstractPiglin piglin
				|| entity instanceof Pig pig
				|| entity instanceof HoglinBase hoglin
				|| entity instanceof ZombifiedPiglin zombifiedpiglin
				|| entity instanceof AbstractSkeleton skeleton
				|| entity instanceof SkeletonHorse skeletonHorse
				|| entity instanceof TemperedChuckleskullEntity chuckleskull
				|| entity instanceof WitherBoss wither
				|| entity.getType().is(EntityTypeTags.SKELETONS)
		) {
			amount *= 5;
		}
		boolean bl = entity.hurt(this.damageSources().mobAttack(this), amount);
		float f1 = this.yBodyRot;
		float f2 = this.getXRot();
		float f3 = -Mth.sin(f1 * 0.017453292f) * Mth.cos(f2 * 0.017453292f);
		float f4 = -Mth.sin(f2 * 0.017453292f);
		float f5 = Mth.cos(f1 * 0.017453292f) * Mth.cos(f2 * 0.017453292f);
		float f6 = Mth.sqrt(f3 * f3 + f4 * f4 + f5 * f5);
		float f7 = 0.15f;

		this.setOnGround(false);
		this.setDeltaMovement(this.getDeltaMovement().add(f3 *= f7 / f6 * 2, 0.15, f5 *= f7 / f6 * 2));

		return bl;
	}
}
