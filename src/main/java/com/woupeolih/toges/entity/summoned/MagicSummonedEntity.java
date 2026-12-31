package com.woupeolih.toges.entity.summoned;

import com.woupeolih.toges.entity.ChangePoseAbout;
import com.woupeolih.toges.entity.TameMobEntity;
import com.woupeolih.toges.goal.*;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.util.AttackFind;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.scores.PlayerTeam;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MagicSummonedEntity extends PathfinderMob implements ChangePoseAbout, NeutralMob, OwnableEntity, TameMobEntity {
	public static final EntityDataAccessor<BlockPos> HOME_POS = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.BLOCK_POS);
	private static final EntityDataAccessor<Boolean> IS_WANDER = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Boolean> GOING_HOME = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_OWNER_ID = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.INT);
	protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.BYTE);
	// 26.4: OPTIONAL_UUID 已移除，主人改存 EntityReference（OwnableEntity 现在也是 EntityReference 驱动）。
	protected static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNER_UUID_ID = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
	public static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> ANIM_TICK = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> START_TICK = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ATTACK_ANIM = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> NOT_PERSISTENT = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> LIFE_TICK = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> MAX_LIFE_TICK = SynchedEntityData.defineId(MagicSummonedEntity.class, EntityDataSerializers.INT);
	public MagicSummonedEntity(EntityType<? extends MagicSummonedEntity> entityType, Level level) {
		super(entityType, level);
		setPersistenceRequired();
		this.reassessTameGoals();
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new TChangeSitWhenOrderedToGoal(this));

		this.goalSelector.addGoal(MagicSummonedGoHomeGoalUse(), new MagicSummonedGoHomeGoal(this, 1.0f));
		if (!(this.isFlyingMob())) {
			this.goalSelector.addGoal(3, new TChangeFollowOwnerGoal(this, 1.3, 5.0f, 1.0f, false));
		} else {
			this.goalSelector.addGoal(3, new TChangeFollowOwnerGoal(this, 1.3, 5.0f, 1.0f, true));
		}
		this.goalSelector.addGoal(3, new TChangeFollowMobOwnerGoal(this, 1.0f));
		this.targetSelector.addGoal(1, new TChangeHelpMobOwnerGoal(this));
		this.targetSelector.addGoal(1, new TChangeOwnerHurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new TChangeOwnerHurtTargetGoal(this));

		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Player>(this, Player.class, 10, true, false, this::isAngryAt));
		this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<MagicSummonedEntity>(this, false));
	}

	public int MagicSummonedGoHomeGoalUse() {
		return 3;
	}
	@Override
	public boolean removeWhenFarAway(double d) {
		return false;
	}
	// TODO 26.4: Mob#shouldDespawnInPeaceful was removed; whether the mob is allowed in peaceful is now decided by EntityType#isAllowedInPeaceful.
	protected void reassessTameGoals() {
	}
	public void tame(Player player) {
		this.setTame(true);
		this.setOwnerUUID(player.getUUID());
	}
	public boolean OwnerCanOrderAttack() {
		return true;
	}
	public boolean isFlyingMob() {
		return false;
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
		return 0;
	}
	public List<AnimationState> getAllAnimations(){
		List<AnimationState> list = new ArrayList<>();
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
	//
	public void setStartTick(int n){
		this.getEntityData().set(START_TICK, n);
	}
	public int getStartTick(){
		return this.getEntityData().get(START_TICK);
	}
	public int getAttackAnim() {
		return this.getEntityData().get(ATTACK_ANIM);
	}
	public void setAttackAnim(int n) {
		this.getEntityData().set(ATTACK_ANIM, n);
	}
	public boolean orderedToSit;
	public void setHomePos(BlockPos blockPos) {
		this.entityData.set(HOME_POS, blockPos);
	}
	public BlockPos getHomePos() {
		return this.entityData.get(HOME_POS);
	}
	public boolean isGoingHome() {
		return this.entityData.get(GOING_HOME);
	}
	public void setGoingHome(boolean bl) {
		this.entityData.set(GOING_HOME, bl);
	}
	@Override
	public boolean isTame() {
		return (this.entityData.get(DATA_FLAGS_ID) & 4) != 0;
	}
	@Override
	public boolean isInSittingPose() {
		return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
	}
	public boolean isOwnedBy(LivingEntity livingEntity) {
		return livingEntity == this.getOwner();
	}
	@Override
	public boolean isOrderedToSit() {
		return this.orderedToSit;
	}
	public void setOwnerUUID(@Nullable UUID uuid) {
		this.entityData.set(DATA_OWNER_UUID_ID, uuid == null ? Optional.empty() : Optional.of(EntityReference.of(uuid)));
	}
	@Nullable
	public UUID getOwnerUUID() {
		return this.entityData.get(DATA_OWNER_UUID_ID).map(EntityReference::getUUID).orElse(null);
	}
	@Nullable
	@Override
	public EntityReference<LivingEntity> getOwnerReference() {
		return this.entityData.get(DATA_OWNER_UUID_ID).orElse(null);
	}
	public void setTame(boolean bl) {
		byte bl1 = this.entityData.get(DATA_FLAGS_ID);
		if (bl) {
			this.entityData.set(DATA_FLAGS_ID, (byte)(bl1 | 4));
		} else {
			this.entityData.set(DATA_FLAGS_ID, (byte)(bl1 & -5));
		}
		this.reassessTameGoals();
	}
	@Nullable
	@Override
	public LivingEntity getOwner() {
		if (!this.level().isClientSide()){
			return EntityReference.getLivingEntity(this.getOwnerReference(), this.level());
		} else {
			int id = this.getOwnerId();
			return id <= -1 ? null : this.level().getEntity(this.getOwnerId()) instanceof LivingEntity living && living != this ? living : null;
		}
	}
	public int getOwnerId(){
		return this.entityData.get(DATA_OWNER_ID);
	}
	public void setOwnerId(int id){
		this.entityData.set(DATA_OWNER_ID, id);
	}
	//非永久存续
	public boolean isNotPersistent() {
		return (Boolean)this.getEntityData().get(NOT_PERSISTENT);
	}
	public void setNotPersistent(boolean bl) {
		this.getEntityData().set(NOT_PERSISTENT, bl);
	}
	public static LivingEntity getLivingEntityByUUID(Level level, UUID uuid) {
		return getLivingEntityByUUID(level.getServer(), uuid);
	}
	//存活时间
	public void setLifeTick(int n) {
		this.getEntityData().set(LIFE_TICK, n);
	}

	public int getLifeTick() {
		return (Integer)this.getEntityData().get(LIFE_TICK);
	}

	public void setMaxLifeTick(int n) {
		this.getEntityData().set(MAX_LIFE_TICK, n);
	}

	public int getMaxLifeTick() {
		return (Integer)this.getEntityData().get(MAX_LIFE_TICK);
	}

	public void tick() {
		super.tick();
		if (this.isNotPersistent()) {
			if (!this.level().isClientSide()) {
				this.setLifeTick(Math.min(this.getLifeTick() + 1, this.getMaxLifeTick()));
			}

			if (this.getLifeTick() >= this.getMaxLifeTick()) {
				this.notPersistentChange();
			}
		}

	}
	//自刎归天！
	public void notPersistentChange() {
		if (this.tickCount % 20 == 0) {
			// 26.4: registryOrThrow 已移除；DamageSources#starve() 与旧版 STARVE DamageSource 等价。
			DamageSource damageSource = this.level().damageSources().starve();
			if (this.level() instanceof ServerLevel serverLevel) {
				this.hurtServer(serverLevel, damageSource, 20.0F);
			}
		}

	}
	public static LivingEntity getLivingEntityByUUID(MinecraftServer server, UUID uuid){
		if (uuid != null && server != null) {
			for (ServerLevel world : server.getAllLevels()) {
				Entity entity = world.getEntity(uuid);
				if (entity instanceof LivingEntity livingEntity){
					return livingEntity;
				}
			}
		}
		return null;
	}
	@Override
	public PlayerTeam getTeam() {
		if (this.isTame()) {
			LivingEntity livingentity = this.getOwner();
			if (livingentity != null) {
				return livingentity.getTeam();
			}
		}
		return super.getTeam();
	}
	public void setOrderedToSit(boolean bl) {
		this.orderedToSit = bl;
		if (bl) {
			if (!this.level().isClientSide()) {
				this.setHomePos(this.blockPosition());
			}
		}
	}
	@Override
	public void setInSittingPose(boolean bl) {
		byte b0 = this.entityData.get(DATA_FLAGS_ID);
		if (bl) {
			this.entityData.set(DATA_FLAGS_ID, (byte)(b0 | 1));
		} else {
			this.entityData.set(DATA_FLAGS_ID, (byte)(b0 & -2));
		}
	}
	public boolean isWander() {
		return this.getEntityData().get(IS_WANDER);
	}
	public void setWander(boolean bl) {
		this.getEntityData().set(IS_WANDER, bl);
	}
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("StartTick", this.getStartTick());
		output.putInt("AnimTick", this.getAnimTick());
		output.putInt("AttackAnim", this.getAttackAnim());
		output.putBoolean("IsWander", this.isWander());
		EntityReference.store(this.getOwnerReference(), output, "Owner");
		output.putBoolean("Sitting", this.orderedToSit);
		output.putBoolean("IsGoingHome", this.isGoingHome());
		output.putInt("HomePosX", this.getHomePos().getX());
		output.putInt("HomePosY", this.getHomePos().getY());
		output.putInt("HomePosZ", this.getHomePos().getZ());
		output.putBoolean("IsNotPersistent", this.isNotPersistent());
		output.putInt("LifeTick", this.getLifeTick());
		output.putInt("MaxLifeTick", this.getMaxLifeTick());
		this.addPersistentAngerSaveData(output);
	}
	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setStartTick(input.getIntOr("StartTick", 0));
		this.setAnimTick(input.getIntOr("AnimTick", 0));
		this.setAttackAnim(input.getIntOr("AttackAnim", 0));
		this.setWander(input.getBooleanOr("IsWander", false));
		// 26.4: CompoundTag UUID 方法已移除；用 EntityReference 读取并兼容旧版字符串 owner。
		EntityReference<LivingEntity> owner = EntityReference.readWithOldOwnerConversion(input, "Owner", this.level());
		if (owner != null) {
			try {
				this.entityData.set(DATA_OWNER_UUID_ID, Optional.of(owner));
				this.setTame(true);
			} catch (Throwable throwable) {
				this.setTame(false);
			}
		}
		this.orderedToSit = input.getBooleanOr("Sitting", false);
		this.setGoingHome(input.getBooleanOr("IsGoingHome", false));
		int n = input.getIntOr("HomePosX", 0);
		int n2 = input.getIntOr("HomePosY", 0);
		int n3 = input.getIntOr("HomePosZ", 0);
		this.setNotPersistent(input.getBooleanOr("IsNotPersistent", false));
		this.setLifeTick(input.getIntOr("LifeTick", 0));
		this.setMaxLifeTick(input.getIntOr("MaxLifeTick", 0));
		this.setHomePos(new BlockPos(n, n2, n3));
		this.setInSittingPose(this.orderedToSit);
		this.readPersistentAngerSaveData(this.level(), input);
	}
	@Override
	public boolean canTeleport(Level from, Level to) {
		return super.canTeleport(from, to) && this.getChangeType() != 3;
	}
	// TODO 26.4: Mob#isSunBurnTick is private now; replicate vanilla's condition for Tempered* custom sun-armor damage.
	protected boolean isSunBurnTick() {
		if (!this.level().isClientSide() && this.level().environmentAttributes().getValue(EnvironmentAttributes.MONSTERS_BURN, this.position())) {
			BlockPos roundedPos = BlockPos.containing(this.getX(), this.getEyeY(), this.getZ());
			float br = this.getLightLevelDependentMagicValueForSunBurn(roundedPos);
			boolean isInNonBurnableBlock = this.isInWaterOrRain() || this.isInPowderSnow || this.wasInPowderSnow;
			if (br > 0.5F && this.random.nextFloat() * 30.0F < (br - 0.4F) * 2.0F && !isInNonBurnableBlock && this.level().canSeeSky(roundedPos)) {
				return true;
			}
		}
		return false;
	}
	// 26.4: Entity#getLightLevelDependentMagicValue() is deprecated; reproduce its formula locally for the sun-burn check
	// (same computation as TemperedRotspiteEntity's no-action-time helper).
	private float getLightLevelDependentMagicValueForSunBurn(BlockPos blockPos) {
		if (!this.level().getChunkSource().hasChunk(this.getBlockX() >> 4, this.getBlockZ() >> 4)) {
			return 0.0F;
		}
		float f = (float)this.level().getMaxLocalRawBrightness(blockPos) / 15.0F;
		float f1 = f / (4.0F - 3.0F * f);
		return Mth.lerp(this.level().dimensionType().ambientLight(), f1, 1.0F);
	}
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ATTACK_ANIM, 0);
		builder.define(START_TICK, 0);
		builder.define(ANIM_STATE, 0);
		builder.define(ANIM_TICK, 0);
		builder.define(IS_WANDER, false);
		builder.define(DATA_OWNER_ID, -1);
		builder.define(DATA_FLAGS_ID, (byte)0);
		builder.define(DATA_OWNER_UUID_ID, Optional.empty());
		builder.define(HOME_POS, BlockPos.ZERO);
		builder.define(GOING_HOME, false);
		builder.define(LIFE_TICK, 0);
		builder.define(MAX_LIFE_TICK, 1800);
		builder.define(NOT_PERSISTENT, false);
	}
	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
		if (ANIM_STATE.equals(entityDataAccessor)) {
			if (this.level().isClientSide()) {
				switch (this.entityData.get(ANIM_STATE)){
					case 0:
						this.stopAllAnimation();
						break;
				}
			}
		}
		super.onSyncedDataUpdated(entityDataAccessor);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand interactionHand) {
		ItemStack itemStack = player.getItemInHand(interactionHand);
		InteractionResult retval = InteractionResult.SUCCESS_SERVER;
		if (this.level().isClientSide()) {
			retval = (this.isTame() && this.isOwnedBy(player)) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
		}
		else {
			if (this.isTame()) {
				InteractionResult interactionResult;
				if (!this.isVehicle() && player == this.getOwner()) {
					int pose = this.getChangeType() + 1;
					if (pose > 4) {
						pose = 1;
					}
					this.setChangeType(pose, player);
				}
			}
			//使用传送门驯服
			else {
				if (itemStack.is(TogesItems.TOGES_PORTAL_BLOCK.get())) {
					if (!this.isTame()) {
						this.tame(player);
						this.navigation.stop();
						this.setTarget(null);
						setChangeType(1, player);
						this.level().broadcastEntityEvent(this, (byte) 7);
						return InteractionResult.SUCCESS;
					}
					else {
						this.level().broadcastEntityEvent(this, (byte) 6);
					}
					this.setPersistenceRequired();
					return InteractionResult.SUCCESS;
				}
				else {
					retval = super.mobInteract(player, interactionHand);
					if (retval == InteractionResult.SUCCESS || retval == InteractionResult.CONSUME)
						this.setPersistenceRequired();
				}
			}
		}
		return retval;
	}
	public int getChangeType() {
		return (this.isOrderedToSit() ? 1 : 2) + (this.isWander() ? 2 : 0);
	}
	public void setChangeType(int n) {
		n = Math.min(4, Math.max(1, n));
		switch (n) {
			case 1:
				this.setOrderedToSit(true);
				if (!this.level().isClientSide()) {
					this.setWander(false);
				}
				this.jumping = false;
				this.navigation.stop();
				this.setTarget(null);
				break;
			case 2:
				this.setOrderedToSit(false);
				if (!this.level().isClientSide()) {
					this.setWander(false);
				}
				this.jumping = false;
				this.navigation.stop();
				this.setTarget(null);
				break;
			case 3:
				this.setOrderedToSit(true);
				if (!this.level().isClientSide()) {
					this.setWander(true);
					this.setHomePos(this.blockPosition());
				}
				this.jumping = false;
				this.navigation.stop();
				this.setTarget(null);
				break;
			case 4:
				this.setOrderedToSit(false);
				if (!this.level().isClientSide()) {
					this.setWander(true);
				}
				this.jumping = false;
				this.navigation.stop();
				this.setTarget(null);
				break;
		}
	}
	public void setChangeType(int n, Player player) {
		this.setChangeType(n);
		if (!this.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(Component.translatable("talk.toges.pose_" + n, this.getDisplayName()).withStyle(ChatFormatting.WHITE));
		}
	}

	protected void spawnTamingParticles(boolean bl) {
		ParticleOptions particleoptions = ParticleTypes.HEART;
		if (!bl) {
			particleoptions = ParticleTypes.SMOKE;
		}
		for(int i = 0; i < 7; ++i) {
			double d0 = this.random.nextGaussian() * 0.02D;
			double d1 = this.random.nextGaussian() * 0.02D;
			double d2 = this.random.nextGaussian() * 0.02D;
			this.level().addParticle(particleoptions, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), d0, d1, d2);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.getOwner() != null && this.getOwnerId() == -1) {
			this.setOwnerId(this.getOwner().getId());
		}
		if (this.isWander() && this.isInSittingPose()) {
			if (!this.level().isClientSide()) {
				this.setInSittingPose(false);
			}
		}
		if (!this.level().isClientSide()) {
			this.updatePersistentAnger((ServerLevel) this.level(), true);
		}
		//停止战斗
		if (this.getTarget() != null && (!this.getTarget().isAlive() || this.getTarget() instanceof Player player && (player.isCreative() || player.isSpectator()))) {
			this.setTarget(null);
		}
		//
		//清除动画
		if (!this.level().isClientSide()) {
			this.setAnimTick(Math.max(-1, this.getAnimTick() - 1));
		}
		if (this.getAnimTick() == 0) {
			if (!this.level().isClientSide()) {
				this.setAnimationState(0);
			}
		}
		if (!this.level().isClientSide()) {
			this.setStartTick(this.getStartTick() + 1);
		}

		if (this.getTarget() != null) {
			if (!this.level().isClientSide()) {
				this.setAttackAnim(Math.min(this.getAttackAnim() + 1, 10));
			}
		}
		else {
			if (!this.level().isClientSide()) {
				this.setAttackAnim(Math.max(this.getAttackAnim() - 1, 0));
			}
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
		if (this.isInvulnerableTo(level, damageSource)) {
			return super.hurtServer(level, damageSource, amount);
		}
		boolean bl = super.hurtServer(level, damageSource, amount);
		if (bl) {
			//取消坐下
			if (!this.level().isClientSide()) {
				if (this.getChangeType() == 1) {
					if (this.getOwner() instanceof Player player) {
						this.setChangeType(2, player);
					}
					else {
						this.setChangeType(2);
					}
				}
			}
		}
		return bl;
	}

	@Override
	public void handleEntityEvent(byte by) {
		if (by == 7) {
			this.spawnTamingParticles(true);
		} else if (by == 6) {
			this.spawnTamingParticles(false);
		} else {
			super.handleEntityEvent(by);
		}
	}

	@Override
	protected boolean considersEntityAsAlly(Entity entity) {
		if (this.isTame()) {
			LivingEntity livingentity = this.getOwner();
			if (entity == livingentity) {
				return true;
			}
			if (livingentity != null) {
				return livingentity.isAlliedTo(entity);
			}
		}
		return super.considersEntityAsAlly(entity);
	}

	@Override
	public boolean wantsToAttack(LivingEntity livingEntity, LivingEntity livingEntity2) {
		return AttackFind.wantsToAttack(this, livingEntity, livingEntity2);
	}


	@Override
	public boolean canAttack(LivingEntity livingEntity) {
		return !this.isOwnedBy(livingEntity) && super.canAttack(livingEntity);
	}

	// NeoForge 1.21.1 marks Mob#finalizeSpawn as @Deprecated @ApiStatus.OverrideOnly: overriding it and calling
	// super is still the supported mob spawn hook; the deprecation only targets external callers.
	@SuppressWarnings("deprecation")
	@Nullable
	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverLevelAccessor, DifficultyInstance difficultyInstance, EntitySpawnReason mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
		this.setHomePos(this.blockPosition());
		return super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
	}

	@Override
	public void die(DamageSource damageSource) {
		Component deathMessage = this.getCombatTracker().getDeathMessage();
		super.die(damageSource);
		if (this.dead)
			if (this.level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES) && this.getOwner() instanceof ServerPlayer owner) {
				owner.sendSystemMessage(deathMessage);
			}
	}

	@Nullable
	private EntityReference<LivingEntity> persistentAngerTarget;
	private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
	private long persistentAngerEndTime = -1L;

	@Override
	public long getPersistentAngerEndTime() {
		return this.persistentAngerEndTime;
	}

	@Override
	public void setPersistentAngerEndTime(long endTime) {
		this.persistentAngerEndTime = endTime;
	}


	@Override
	public void startPersistentAngerTimer() {
		this.setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.random));
	}

	@Nullable
	@Override
	public EntityReference<LivingEntity> getPersistentAngerTarget() {
		return this.persistentAngerTarget;
	}

	@Override
	public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> uUID) {
		this.persistentAngerTarget = uUID;
	}
}
