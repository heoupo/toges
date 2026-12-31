//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.woupeolih.toges.entity.summoned;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;

import com.woupeolih.toges.entity.ChuckleskullEntity;
import com.woupeolih.toges.goal.HelpAlliesGoal;
import com.woupeolih.toges.goal.TMeleeAttackGoal;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class TemperedChuckleskullEntity extends MagicSummonedEntity implements RangedAttackMob {
    public AnimationState startAnimationState = new AnimationState();
    public AnimationState idleAnimationState = new AnimationState();
    public AnimationState attackAnimationState = new AnimationState();
    public AnimationState idleBowRightAnimationState = new AnimationState();
    public AnimationState idleBowLeftAnimationState = new AnimationState();
    private static final EntityDataAccessor<Boolean> NORMAL = SynchedEntityData.defineId(TemperedChuckleskullEntity.class, EntityDataSerializers.BOOLEAN);
    private Goal bowGoal;
    private Goal meleeGoal;

    public TemperedChuckleskullEntity(EntityType<? extends TemperedChuckleskullEntity> p_32133_, Level p_32134_) {
        super(p_32133_, p_32134_);
        this.reassessWeaponGoal();
        // Apply the eye height from getDefaultDimensions immediately; Entity caches eyeHeight in its constructor.
        this.refreshDimensions();
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new RestrictSunGoal(this));
        this.goalSelector.addGoal(3, new FleeSunGoal(this, (double)1.0F));
        this.goalSelector.addGoal(3, new AvoidEntityGoal(this, Wolf.class, 6.0F, (double)1.0F, 1.2));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, (double)1.0F));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(1, new HelpAlliesGoal(this, LivingEntity.class, false, false, livingEntity -> livingEntity instanceof LivingEntity));
    }

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();
        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
        builder = builder.add(Attributes.MAX_HEALTH, 25);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 2.5);
        builder = builder.add(Attributes.FOLLOW_RANGE, 20);
        return builder;
    }

    protected void playStepSound(BlockPos p_32159_, BlockState p_32160_) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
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
    protected SoundEvent getStepSound() {
        return SoundEvents.SKELETON_STEP;
    }

    public void aiStep() {
        boolean flag = this.isSunBurnTick();
        if (flag) {
            ItemStack itemstack = this.getItemBySlot(EquipmentSlot.HEAD);
            if (!itemstack.isEmpty()) {
                if (itemstack.isDamageableItem()) {
                    itemstack.setDamageValue(itemstack.getDamageValue() + this.random.nextInt(2));
                    if (itemstack.getDamageValue() >= itemstack.getMaxDamage()) {
                        this.onEquippedItemBroken(itemstack, EquipmentSlot.HEAD);
                        this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                    }
                }

                flag = false;
            }

            if (flag) {
                this.igniteForSeconds(8.0F);
            }
        }

        super.aiStep();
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

    public void rideTick() {
        super.rideTick();
        Entity entity = this.getControlledVehicle();
        if (entity instanceof PathfinderMob pathfindermob) {
            this.yBodyRot = pathfindermob.yBodyRot;
        }

    }

    protected void populateDefaultEquipmentSlots(RandomSource p_218949_, DifficultyInstance p_218950_) {
        super.populateDefaultEquipmentSlots(p_218949_, p_218950_);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_32146_, DifficultyInstance p_32147_, EntitySpawnReason p_32148_, @Nullable SpawnGroupData p_32149_) {
        p_32149_ = super.finalizeSpawn(p_32146_, p_32147_, p_32148_, p_32149_);
        RandomSource randomsource = p_32146_.getRandom();
        if (!this.level().isClientSide()) {
            this.setAnimTick(20);
            this.setAnimationState("start");
        }
        this.populateDefaultEquipmentSlots(randomsource, p_32147_);
        this.populateDefaultEquipmentEnchantments(p_32146_, randomsource, p_32147_);
        this.reassessWeaponGoal();
        this.setCanPickUpLoot(true);
        if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            LocalDate localdate = LocalDate.now();
            int i = localdate.get(ChronoField.DAY_OF_MONTH);
            int j = localdate.get(ChronoField.MONTH_OF_YEAR);
            if (j == 10 && i == 31 && randomsource.nextFloat() < 0.25F) {
                this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(randomsource.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
                this.setDropChance(EquipmentSlot.HEAD, 0.0F);
            }
        }

        return p_32149_;
    }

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
        abstractarrow.shoot(d0, d1 + d3 * (double)0.2F, d2, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(abstractarrow);
    }

    protected AbstractArrow getArrow(ItemStack p_32156_, float p_32157_, ItemStack weapon) {
        AbstractArrow abstractarrow = ProjectileUtil.getMobArrow(this, p_32156_, p_32157_, weapon);
        if (abstractarrow instanceof Arrow arrow) {
            arrow.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 12));
        }
        return abstractarrow;
    }
    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean bl) {
        super.dropCustomDeathLoot(serverLevel, damageSource, bl);
        Entity entity = damageSource.getEntity();
        // TODO 26.4: Creeper#canDropMobsSkull/increaseDroppedSkulls were removed (vanilla now uses
        // Creeper#killedEntity + charged_creeper loot table). Keep the custom-head drop for charged creepers.
        if (entity instanceof Creeper creeper && creeper.isPowered()) {
            this.spawnAtLocation(serverLevel, new ItemStack(TogesItems.CHUCKLESKULL_SKULL.get()));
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


    public boolean canFireProjectileWeapon(ProjectileWeaponItem p_32144_) {
        return p_32144_ == Items.BOW;
    }
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Normal", this.isNormal());
    }
    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setNormal(input.getBooleanOr("Normal", false));
        this.reassessWeaponGoal();
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(NORMAL, false);
    }
    public void setItemSlot(EquipmentSlot p_32138_, ItemStack p_32139_) {
        super.setItemSlot(p_32138_, p_32139_);
        if (!this.level().isClientSide()) {
            this.reassessWeaponGoal();
        }

    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose p_32154_) {
        return super.getDefaultDimensions(p_32154_).withEyeHeight(1.74F);
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity p_316322_) {
        return new Vec3(0.0, 0.6, 0.0);
    }

    public boolean isShaking() {
        return this.isFullyFrozen();
    }
}
