package com.woupeolih.toges.entity;

import com.woupeolih.toges.entity.summoned.TemperedChuckleskullEntity;
import com.woupeolih.toges.goal.EXLeapAtTargetGoal;
import com.woupeolih.toges.init.TogesEntityType;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
		builder = builder.add(Attributes.TEMPT_RANGE, 10.0);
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
			@Override
			protected void checkAndPerformAttack(LivingEntity target) {
				if (this.mob.isWithinMeleeAttackRange(target) && this.isTimeToAttack()) {
					this.resetAttackCooldown();
					this.mob.swingForAttack(InteractionHand.MAIN_HAND);
					this.mob.doHurtTarget(getServerLevel(this.mob), target);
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
		// TODO 26.4: SoundEvents.WOLF_AMBIENT 已随狼音效变体移除；取原版 classic 狼的 ambient 事件以保持旧音效。
		return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().map(Holder::value).orElse(null);
	}

	protected float getSoundVolume() {
		return 1.0f;
	}
	@Nullable
	public Wolf getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
		return TogesEntityType.CHAD_WOLF.get().create(serverLevel, EntitySpawnReason.BREEDING);
	}

	@Override
	protected void applyTamingSideEffects() {
		if (this.isTame()) {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(120);
			this.setHealth(120);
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
	// TODO 26.4: LivingEntity#eat(Level, ItemStack, FoodProperties) 已移除（吃食改由 Consumable 数据驱动完成）。
	// 在 completeUsingItem 中保留原吃食回血/音效/事件，物品消耗仍交给 super.completeUsingItem()。
	@Override
	protected void completeUsingItem() {
		ItemStack useItem = this.getUseItem();
		FoodProperties foodProperties = useItem.get(DataComponents.FOOD);
		if (this.isUsingItem() && foodProperties != null) {
			this.heal(foodProperties.nutrition());
			this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_BURP, this.getSoundSource(), 0.5F, this.getRandom().nextFloat() * 0.1F + 0.9F);
			if (this.level() instanceof ServerLevel serverLevel) {
				serverLevel.broadcastEntityEvent(this, (byte)6);
			}
		}
		super.completeUsingItem();
	}
	//获得攻击力数值
	private float getAttackDamage() {
		return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}
	//给予手持物
	@Override
	public InteractionResult interact(Player player, InteractionHand interactionHand, Vec3 vec3) {
		ItemStack itemstack = player.getItemInHand(interactionHand);
		if (itemstack.is(Items.WOLF_ARMOR) && this.isTame() && this.isOwnedBy(player) && !this.isBaby()) {
			ItemStack oldArmor = this.getBodyArmorItem();
			// 已穿着同款且未损坏，无需更换
			if (!oldArmor.isEmpty() && !oldArmor.isDamaged()
					&& ItemStack.isSameItemSameComponents(oldArmor, itemstack)) {
				return InteractionResult.PASS;
			}

			ItemStack oldCopy = oldArmor.copy();
			this.setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, itemstack.copyWithCount(1));
			itemstack.consume(1, player);

			// 把换下来的旧狼铠交还玩家；背包满时丢到地上
			if (!oldCopy.isEmpty()) {
				if (!player.getInventory().add(oldCopy)) {
					player.drop(oldCopy, false, Prediction.SERVER_ONLY);
				}
			}
			return InteractionResult.SUCCESS;
		}
		boolean isRepairMaterial = itemstack.is(Items.ARMADILLO_SCUTE)
				|| (this.isWearingBodyArmor() && this.getBodyArmorItem().isValidRepairItem(itemstack));
		if(!isRepairMaterial && this.getOwner() == player && !player.isSpectator() && this.isTame() && !player.isShiftKeyDown() && (player.onGround() || player.isInWater())) {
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
		return super.interact(player, interactionHand, vec3);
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
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource damagesource, float amount) {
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
						|| attackBy.is(EntityTypeTags.SKELETONS))) {
            amount /= 5;
        }
        return super.hurtServer(level, damagesource, amount);
	}
	// TODO 26.4: LivingEntity#canDisableShield 已移除；旧覆写返回 true 使狼的攻击停用盾牌。
	// 26.4.1 由 getSecondsToDisableBlocking 驱动（参考 Warden 官方写法），5.0 秒 = 旧版 100 tick 冷却。
	@Override
	public float getSecondsToDisableBlocking() {
		return 5.0F;
	}
	@Override
	public boolean doHurtTarget(ServerLevel level, Entity entity) {
		float amount = this.getAttackDamage();
		if (entity instanceof AbstractPiglin piglin
				|| entity instanceof Pig pig
				|| entity instanceof HoglinBase hoglin
				|| entity instanceof ZombifiedPiglin zombifiedpiglin
				|| entity instanceof AbstractSkeleton skeleton
				|| entity instanceof SkeletonHorse skeletonHorse
				|| entity instanceof TemperedChuckleskullEntity chuckleskull
				|| entity instanceof WitherBoss wither
				|| entity.is(EntityTypeTags.SKELETONS)
		) {
			amount *= 5;
		}
		boolean bl = entity.hurtServer(level, this.damageSources().mobAttack(this), amount);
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
