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
import java.util.function.Predicate;
import javax.annotation.Nullable;

import com.woupeolih.toges.goal.HelpAlliesGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

public class TemperedRotspiteEntity extends MagicSummonedEntity{
    private static final Identifier SPEED_MODIFIER_BABY_ID = Identifier.withDefaultNamespace("baby");
    private static final AttributeModifier SPEED_MODIFIER_BABY = new AttributeModifier(SPEED_MODIFIER_BABY_ID, 0.5, Operation.ADD_MULTIPLIED_BASE);
    private static final Identifier LEADER_ZOMBIE_BONUS_ID = Identifier.withDefaultNamespace("leader_zombie_bonus");
    private static final Identifier ZOMBIE_RANDOM_SPAWN_BONUS_ID = Identifier.withDefaultNamespace("zombie_random_spawn_bonus");
    private static final EntityDataAccessor<Boolean> DATA_BABY_ID= SynchedEntityData.defineId(TemperedRotspiteEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SPECIAL_TYPE_ID = SynchedEntityData.defineId(TemperedRotspiteEntity.class, EntityDataSerializers.INT);
    private static final Predicate<Difficulty> DOOR_BREAKING_PREDICATE= (p_34284_) -> p_34284_ == Difficulty.HARD;
    private static final EntityDataAccessor<Boolean> NORMAL = SynchedEntityData.defineId(TemperedRotspiteEntity.class, EntityDataSerializers.BOOLEAN);
    public AnimationState startAnimationState = new AnimationState();
    public AnimationState idleAnimationState = new AnimationState();
    public AnimationState attackAnimationState = new AnimationState();
    private final BreakDoorGoal breakDoorGoal;
    private boolean canBreakDoors;

    public TemperedRotspiteEntity(EntityType<? extends TemperedRotspiteEntity> p_34271_, Level p_34272_) {
        super(p_34271_, p_34272_);
        this.setCanPickUpLoot(true);
        this.refreshDimensions();
        this.breakDoorGoal = new BreakDoorGoal(this, DOOR_BREAKING_PREDICATE);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.addZombiesGoal();
        this.addBehaviourGoals();
    }

    protected void addZombiesGoal() {
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(0, new EatGoal());
        this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(6, new MoveThroughVillageGoal(this, 1.0D, true, 4, this::canBreakDoors));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, (new HurtByTargetGoal(this)).setAlertOthers(ZombifiedPiglin.class));
        this.targetSelector.addGoal(1, new HelpAlliesGoal(this, LivingEntity.class, false, false, livingEntity -> livingEntity instanceof LivingEntity));
    }
    class EatGoal extends Goal {
        private int cooldown;
        public boolean canUse() {
            if (this.cooldown > TemperedRotspiteEntity.this.tickCount || TemperedRotspiteEntity.this.isUsingItem()) {
                return false;
            } else {
                List<ItemEntity> list = TemperedRotspiteEntity.this.level().getEntitiesOfClass(ItemEntity.class, TemperedRotspiteEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> TemperedRotspiteEntity.this.canHoldItem(itemEntity.getItem()));
                return !list.isEmpty();
            }
        }
        public void start() {
            List<ItemEntity> list = TemperedRotspiteEntity.this.level().getEntitiesOfClass(ItemEntity.class, TemperedRotspiteEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> TemperedRotspiteEntity.this.canHoldItem(itemEntity.getItem()));
            list.removeIf(itemEntity -> TemperedRotspiteEntity.this.canHoldItem(list.get(0).getItem()));
            if (!list.isEmpty()) {
                TemperedRotspiteEntity.this.getNavigation().moveTo(list.get(0), (double)1.2F);
            }
            this.cooldown = 0;
        }
        public void stop() {
            this.cooldown = TemperedRotspiteEntity.this.tickCount + TemperedRotspiteEntity.this.random.nextInt(100);
        }
        public void tick() {
            List<ItemEntity> list = TemperedRotspiteEntity.this.level().getEntitiesOfClass(ItemEntity.class, TemperedRotspiteEntity.this.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> TemperedRotspiteEntity.this.canHoldItem(itemEntity.getItem()));
            ItemStack itemstack = TemperedRotspiteEntity.this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (itemstack.isEmpty() && !list.isEmpty()) {
                TemperedRotspiteEntity.this.getNavigation().moveTo(list.get(0), (double)1.2F);
            }
        }
    }
    @Override
    public ItemStack equipItemIfPossible(ServerLevel level, ItemStack p_255842_) {
        EquipmentSlot equipmentslot = getEquipmentSlotForItem(p_255842_);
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
                return itemstack1;
            } else {
                this.setItemSlotAndDropWhenKilled(equipmentslot, p_255842_);
                return p_255842_;
            }
        }
        return ItemStack.EMPTY;
    }
    public boolean isFood(ItemStack itemStack) {
        return itemStack.has(DataComponents.FOOD);
    }

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();
        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.23);
        builder = builder.add(Attributes.MAX_HEALTH, 25.0F);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 3.75F);
        builder = builder.add(Attributes.ARMOR, 2.0F);
        builder = builder.add(Attributes.ARMOR_TOUGHNESS, 0.0F);
        builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.0F);
        builder = builder.add(Attributes.FOLLOW_RANGE, 48.0F);
        builder = builder.add(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
        return builder;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BABY_ID, false);
        builder.define(DATA_SPECIAL_TYPE_ID, 0);
        builder.define(NORMAL, false);
    }

    public boolean canBreakDoors() {
        return this.canBreakDoors;
    }

    public void setCanBreakDoors(boolean p_34337_) {
        if (this.supportsBreakDoorGoal() && GoalUtils.hasGroundPathNavigation(this)) {
            if (this.canBreakDoors != p_34337_) {
                this.canBreakDoors = p_34337_;
                ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(p_34337_);
                if (p_34337_) {
                    this.goalSelector.addGoal(1, this.breakDoorGoal);
                } else {
                    this.goalSelector.removeGoal(this.breakDoorGoal);
                }
            }
        } else if (this.canBreakDoors) {
            this.goalSelector.removeGoal(this.breakDoorGoal);
            this.canBreakDoors = false;
        }

    }

    protected boolean supportsBreakDoorGoal() {
        return true;
    }

    public boolean isBaby() {
        return (Boolean)this.getEntityData().get(DATA_BABY_ID);
    }

    @Override
    protected int getBaseExperienceReward(ServerLevel level) {
        if (this.isBaby()) {
            this.xpReward = (int)((double)this.xpReward * (double)2.5F);
        }

        return super.getBaseExperienceReward(level);
    }

    public void setBaby(boolean p_34309_) {
        this.getEntityData().set(DATA_BABY_ID, p_34309_);
        if (this.level() != null && !this.level().isClientSide()) {
            AttributeInstance attributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
            attributeinstance.removeModifier(SPEED_MODIFIER_BABY_ID);
            if (p_34309_) {
                attributeinstance.addTransientModifier(SPEED_MODIFIER_BABY);
            }
        }

    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> p_34307_) {
        if (DATA_BABY_ID.equals(p_34307_)) {
            this.refreshDimensions();
        }

        super.onSyncedDataUpdated(p_34307_);
    }

    public void aiStep() {
        if (this.isAlive()) {
            boolean flag = this.isSunSensitive() && this.isSunBurnTick();
            if (flag) {
                ItemStack itemstack = this.getItemBySlot(EquipmentSlot.HEAD);
                if (!itemstack.isEmpty()) {                     
                    itemstack.setDamageValue(itemstack.getDamageValue() + this.random.nextInt(2));
                    if (itemstack.getDamageValue() >= itemstack.getMaxDamage()) {
                        this.onEquippedItemBroken(itemstack, EquipmentSlot.HEAD);
                        this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);}
                    flag = false;
                }

                if (flag) {
                    this.igniteForSeconds(8.0F);
                }
            }
        }
        if (this.getMainHandItem().has(DataComponents.FOOD)) {
            this.startUsingItem(InteractionHand.MAIN_HAND);
        }
        if (this.getMainHandItem().has(DataComponents.FOOD)) {
            this.startUsingItem(InteractionHand.OFF_HAND);
        }
        //
        this.idleAnimationState.startIfStopped(this.tickCount);
        super.aiStep();
        // TODO 26.4: LivingEntity#updateSwingTime was removed; swing animation is now handled internally by LivingEntity.
        this.updateNoActionTime();
    }
    protected void updateNoActionTime() {
        float f = this.getLightLevelDependentMagicValueForNoActionTime();
        if (f > 0.5F) {
            this.noActionTime = (int)((double)this.noActionTime + 1.1);
        }

    }

    // Entity#getLightLevelDependentMagicValue() (and the LevelReader method it delegates to) are deprecated
    // in 1.21.1. Reproduce the same formula locally to keep the old no-action-time behaviour.
    private float getLightLevelDependentMagicValueForNoActionTime() {
        if (!this.level().getChunkSource().hasChunk(this.getBlockX() >> 4, this.getBlockZ() >> 4)) {
            return 0.0F;
        }

        BlockPos blockPos = BlockPos.containing(this.getX(), this.getEyeY(), this.getZ());
        float f = (float)this.level().getMaxLocalRawBrightness(blockPos) / 15.0F;
        float f1 = f / (4.0F - 3.0F * f);
        return Mth.lerp(this.level().dimensionType().ambientLight(), f1, 1.0F);
    }

    // TODO 26.4: LivingEntity#eat(Level, ItemStack, FoodProperties) was removed (food is handled by the Consumable
    // component). Preserve the old heal/burp/particle behaviour when this mob finishes using a food item.
    @Override
    protected void completeUsingItem() {
        ItemStack usedItem = this.getUseItem();
        FoodProperties foodProperties = usedItem.get(DataComponents.FOOD);
        boolean wasUsingFood = !usedItem.isEmpty() && this.isUsingItem() && foodProperties != null;
        super.completeUsingItem();
        if (wasUsingFood && !this.level().isClientSide()) {
            this.heal(foodProperties.nutrition());
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_BURP, this.getSoundSource(), 0.5F, this.random.nextFloat() * 0.1F + 0.9F);
            this.level().broadcastEntityEvent(this, (byte)6);
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions dimensions = super.getDefaultDimensions(pose);
        boolean normal = this.isNormal();
        if (normal) {
            dimensions = dimensions.scale(1f, 1.3f);
        }
        float eyeHeight = normal
                ? (this.isBaby() ? 0.93F : 1.74F)
                : (this.isBaby() ? 0.2F : 0.24F);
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
    protected boolean isSunSensitive() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource p_34288_, float p_34289_) {
        if (!super.hurtServer(level, p_34288_, p_34289_)) {
            return false;
        } else {
            return this.level() instanceof ServerLevel;
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        if (!this.level().isClientSide()) {
            this.setAnimTick(10);
            this.setAnimationState("attack");
        }
        boolean flag = super.doHurtTarget(level, entity);
        if (flag && this.getMainHandItem().isEmpty() && entity instanceof LivingEntity) {
            float f = level.getCurrentDifficultyAt(this.blockPosition()).getEffectiveDifficulty();
            ((LivingEntity)entity).addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20 * (int)f), this);
        }
        return flag;
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_34327_) {
        return SoundEvents.ZOMBIE_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }

    protected void playStepSound(BlockPos p_34316_, BlockState p_34317_) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    protected void populateDefaultEquipmentSlots(RandomSource p_219165_, DifficultyInstance p_219166_) {
        super.populateDefaultEquipmentSlots(p_219165_, p_219166_);
        if (p_219165_.nextFloat() < (this.level().getDifficulty() == Difficulty.HARD ? 0.05F : 0.01F)) {
            int i = p_219165_.nextInt(3);
            if (i == 0) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            } else {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
            }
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
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsBaby", this.isBaby());
        output.putBoolean("CanBreakDoors", this.canBreakDoors());
        output.putBoolean("Normal", this.isNormal());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setBaby(input.getBooleanOr("IsBaby", false));
        this.setCanBreakDoors(input.getBooleanOr("CanBreakDoors", false));
        this.setNormal(input.getBooleanOr("Normal", false));
    }

    @Override
    public boolean killedEntity(ServerLevel p_219160_, LivingEntity p_219161_, DamageSource source) {
        boolean flag = super.killedEntity(p_219160_, p_219161_, source);
        if ((p_219160_.getDifficulty() == Difficulty.NORMAL || p_219160_.getDifficulty() == Difficulty.HARD) && p_219161_ instanceof Villager villager) {
            if (EventHooks.canLivingConvert(p_219161_, EntityTypes.ZOMBIE_VILLAGER, (timer) -> {
            }) && p_219160_.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
                return flag;
            }
        }

        return flag;
    }

    public boolean canHoldItem(ItemStack p_34332_) {
        return (!p_34332_.is(Items.EGG) || !this.isBaby() || !this.isPassenger()) && super.canHoldItem(p_34332_);
    }

    @Override
    public boolean wantsToPickUp(ServerLevel level, ItemStack p_182400_) {
        return !p_182400_.is(Items.GLOW_INK_SAC) && super.wantsToPickUp(level, p_182400_);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34297_, DifficultyInstance p_34298_, EntitySpawnReason p_34299_, @Nullable SpawnGroupData bl) {
        RandomSource randomsource = p_34297_.getRandom();
        if (!this.level().isClientSide()) {
            this.setAnimTick(20);
            this.setAnimationState("start");
        }
        bl = super.finalizeSpawn(p_34297_, p_34298_, p_34299_, bl);
        float f = p_34298_.getSpecialMultiplier();
        this.setCanPickUpLoot(true);
        if (bl == null) {
            bl = new ZombieGroupData(getSpawnAsBabyOdds(randomsource), true);
        }

        if (bl instanceof ZombieGroupData zombie$zombiegroupdata) {
            if (zombie$zombiegroupdata.isBaby) {
                this.setBaby(true);
                if (zombie$zombiegroupdata.canSpawnJockey) {
                }
            }

            this.setCanBreakDoors(this.supportsBreakDoorGoal() && randomsource.nextFloat() < f * 0.1F);
            this.populateDefaultEquipmentSlots(randomsource, p_34298_);
            this.populateDefaultEquipmentEnchantments(p_34297_, randomsource, p_34298_);
        }

        if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            LocalDate localdate = LocalDate.now();
            int i = localdate.get(ChronoField.DAY_OF_MONTH);
            int j = localdate.get(ChronoField.MONTH_OF_YEAR);
            if (j == 10 && i == 31 && randomsource.nextFloat() < 0.25F) {
                this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(randomsource.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
                this.setDropChance(EquipmentSlot.HEAD, 0.0F);
            }
        }

        this.handleAttributes(f, p_34299_);
        return bl;
    }

    public static boolean getSpawnAsBabyOdds(RandomSource p_219163_) {
        // Forge 1.20.1 ForgeConfig.SERVER.zombieBabyChance default was 0.05; NeoForge 1.21.1 has no equivalent config.
        return p_219163_.nextFloat() < 0.05F;
    }

    /**
     * 26.4.1 vanilla {@code Zombie#handleAttributes(float, EntitySpawnReason)}:
     * leaders get a larger max health and, on a fresh spawn, are healed to that new maximum.
     */
    protected void handleAttributes(float difficultyModifier, EntitySpawnReason spawnReason) {
        this.randomizeReinforcementsChance();
        this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).addOrReplacePermanentModifier(new AttributeModifier(RANDOM_SPAWN_BONUS_ID, this.random.nextDouble() * 0.05F, Operation.ADD_VALUE));
        double d0 = this.random.nextDouble() * 1.5 * (double)difficultyModifier;
        if (d0 > 1.0) {
            this.getAttribute(Attributes.FOLLOW_RANGE).addOrReplacePermanentModifier(new AttributeModifier(ZOMBIE_RANDOM_SPAWN_BONUS_ID, d0, Operation.ADD_MULTIPLIED_TOTAL));
        }
        if (this.random.nextFloat() < difficultyModifier * 0.05F) {
            this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).addOrReplacePermanentModifier(new AttributeModifier(LEADER_ZOMBIE_BONUS_ID, this.random.nextDouble() * 0.25 + 0.5, Operation.ADD_VALUE));
            this.getAttribute(Attributes.MAX_HEALTH).addOrReplacePermanentModifier(new AttributeModifier(LEADER_ZOMBIE_BONUS_ID, this.random.nextDouble() * 3.0 + 1.0, Operation.ADD_MULTIPLIED_TOTAL));
            if (spawnReason != EntitySpawnReason.CONVERSION && spawnReason != EntitySpawnReason.LOAD && spawnReason != EntitySpawnReason.DIMENSION_TRAVEL) {
                this.setHealth(this.getMaxHealth());
            }
            this.setCanBreakDoors(true);
        }
    }

    protected void randomizeReinforcementsChance() {
        // Forge 1.20.1 ForgeConfig.SERVER.zombieBaseSummonChance default was 0.1; NeoForge 1.21.1 has no equivalent config.
        this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(this.random.nextDouble() * 0.1F);
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        return new Vec3(0.0, this.isBaby() ? 0.0 : 0.45, 0.0);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource p_34291_, boolean p_34293_) {
        super.dropCustomDeathLoot(serverLevel, p_34291_, p_34293_);
        Entity entity = p_34291_.getEntity();
        if (entity instanceof Creeper creeper) {
            // TODO 26.4: Creeper#canDropMobsSkull/increaseDroppedSkulls were removed (vanilla now uses
            // Creeper#killedEntity + charged_creeper loot table). Keep the custom-head drop for charged creepers.
            if (creeper.isPowered()) {
                ItemStack itemstack = this.getSkull();
                if (!itemstack.isEmpty()) {
                    this.spawnAtLocation(serverLevel, itemstack);
                }
            }
        }

    }

    protected ItemStack getSkull() {
        return new ItemStack(Items.ZOMBIE_HEAD);
    }

    public static class ZombieGroupData implements SpawnGroupData {
        public final boolean isBaby;
        public final boolean canSpawnJockey;

        public ZombieGroupData(boolean p_34357_, boolean p_34358_) {
            this.isBaby = p_34357_;
            this.canSpawnJockey = p_34358_;
        }
    }

    class ZombieAttackGoal extends MeleeAttackGoal {
        private final TemperedRotspiteEntity zombie;
        private int raiseArmTicks;

        public ZombieAttackGoal(TemperedRotspiteEntity p_26019_, double p_26020_, boolean p_26021_) {
            super(p_26019_, p_26020_, p_26021_);
            this.zombie = p_26019_;
        }

        public void start() {
            super.start();
            this.raiseArmTicks = 0;
        }

        public void stop() {
            super.stop();
            this.zombie.setAggressive(false);
        }

        public void tick() {
            super.tick();
            ++this.raiseArmTicks;
            if (this.raiseArmTicks >= 5 && this.getTicksUntilNextAttack() < this.getAttackInterval() / 2) {
                this.zombie.setAggressive(true);
            } else {
                this.zombie.setAggressive(false);
            }

        }
    }
}
