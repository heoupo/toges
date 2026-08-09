package com.woupeolih.toges.entity.toge;

import com.google.common.collect.Maps;
import com.woupeolih.toges.client.sound.BossMusicPlayer;
import com.woupeolih.toges.entity.ITogeGlowEntity;
import com.woupeolih.toges.event.TogesBossEvent;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.mixin.LivingEntityMixin;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public abstract class TogeBaseEntity extends Animal implements ITogeGlowEntity {
	private final TogesBossEvent bossEvent = new TogesBossEvent(this, this.getUUID(), BossEvent.BossBarColor.BLUE, false);
	public TogeBaseEntity(EntityType<? extends TogeBaseEntity> entityType, Level level) {
		super(entityType, level);
	}
	public static final EntityDataAccessor<Boolean> IS_TOGE_GLOW = SynchedEntityData.defineId(TogeBaseEntity.class, EntityDataSerializers.BOOLEAN);
	public int newSpawn;

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource randomSource, DifficultyInstance difficultyInstance) {
		this.maybeWearArmor(EquipmentSlot.HEAD, new ItemStack(TogesItems.TOGE_HELMET.get()), randomSource);
	}

	private void maybeWearArmor(EquipmentSlot equipmentSlot, ItemStack itemStack, RandomSource randomSource) {
		this.setItemSlot(equipmentSlot, itemStack);
	}

	@Override
	public boolean wantsToPickUp(ItemStack itemStack) {
		if (itemStack.canEquip(EquipmentSlot.HEAD,this)) {
			return false;
		}
		if (itemStack.canEquip(EquipmentSlot.CHEST,this)) {
			return false;
		}
		if (itemStack.canEquip(EquipmentSlot.LEGS,this)) {
			return false;
		}
		if (itemStack.canEquip(EquipmentSlot.FEET,this)) {
			return false;
		}
		return super.wantsToPickUp(itemStack);
	}

	@Override
	protected boolean canReplaceCurrentItem(ItemStack newItem, ItemStack oldItem) {
		if (newItem.getItem() instanceof BowItem) {
			return false;
		}
		if (newItem.getItem() instanceof CrossbowItem) {
			return false;
		}
		if (newItem.getItem() instanceof ShieldItem) {
			return false;
		}
		return super.canReplaceCurrentItem(newItem, oldItem);
	}

	@Override
	public void startSeenByPlayer(ServerPlayer serverPlayer) {
		super.startSeenByPlayer(serverPlayer);
		this.bossEvent.addPlayer(serverPlayer);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer serverPlayer) {
		super.stopSeenByPlayer(serverPlayer);
		this.bossEvent.removePlayer(serverPlayer);
	}

	@Override
	public void customServerAiStep() {
		super.customServerAiStep();
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.PLAYER_BREATH;
	}
	@Override
	protected SoundEvent getDeathSound() {
		return TogesSoundEvents.TOGE_DEATH;
	}
	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.ANVIL_FALL;
	}
	@Override
	public boolean isLeftHanded() {
		return false;
	}
	@Override
	public boolean isPushedByFluid() {
		return false;
	}
	//	@Override
//	public boolean isPushable() {
//		return false;
//	}
	//禁用拴绳拴住
	@Override
	public boolean canBeLeashed(Player player) {
		return false;
	}
	@Override
	public boolean canDisableShield() {
		return true;
	}
	@Override
	public void knockback(double d, double d2, double d3) {
		super.knockback(0, 0, 0);
	}
	@Override
	public void push(double d, double d2, double d3) {
		super.push(0, 0, 0);
	}
	@Override
	public void travel(Vec3 vec3) {
		super.travel(vec3);
		if (this.startTick > 0) {
			this.setDeltaMovement(this.getDeltaMovement().multiply(0.05d, 1d, 0.05d));
		}
	}
	@Override
	protected float getSoundVolume() {
		return 5.0f;
	}
	public SoundEvent getBossMusic() {
		return TogesSoundEvents.TOGE_MUSIC;
	}
	@Nullable
	public DamageSource getLastDamageSource() {
		if (this.level().getGameTime() - this.lastDamageStamp > 40L) {
			this.lastDamageSource = null;
		}
		return this.lastDamageSource;
	}
	@Override
	public void kill() {
		this.setHealthTrue(0);
	}
	public void setHealthTrue(float p_21154_) {
		super.setHealth(p_21154_);
	}
	@Override
	public void setHealth(float p_21154_) {
	}
	public boolean canMate(Animal animal) {
		return animal instanceof TogeBaseEntity;
	}

	@Override
	public void setCustomName(@Nullable Component component) {
		super.setCustomName(component);
		this.bossEvent.setName(this.getDisplayName());
	}
	@Nullable
	private DamageSource lastDamageSource;
	private long lastDamageStamp;
	public int startTick;
	public int talk;
	public int talkTick;
	public int hurtAboutTick;
	public boolean isFight;
	public boolean isTogeGlow() {
		return this.getEntityData().get(IS_TOGE_GLOW);
	}
	public void setTogeGlow(boolean bl) {
		this.getEntityData().set(IS_TOGE_GLOW, bl);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compoundTag) {
		super.addAdditionalSaveData(compoundTag);
		compoundTag.putInt("StartTick", this.startTick);
		compoundTag.putInt("Talk", this.talk);
		compoundTag.putInt("TalkTick", this.talkTick);
		compoundTag.putInt("HurtAboutTick", this.hurtAboutTick);
		compoundTag.putInt("NewSpawn", this.newSpawn);
		compoundTag.putBoolean("IsFight", this.isFight);
		compoundTag.putBoolean("IsTogeGlow", this.isTogeGlow());
	}
	@Override
	public void readAdditionalSaveData(CompoundTag compoundTag) {
		super.readAdditionalSaveData(compoundTag);
		if (this.hasCustomName()) {
			this.bossEvent.setName(this.getDisplayName());
		}
		this.startTick = compoundTag.getInt("StartTick");
		this.talk = compoundTag.getInt("Talk");
		this.talkTick = compoundTag.getInt("TalkTick");
		this.hurtAboutTick = compoundTag.getInt("HurtAboutTick");
		this.newSpawn = compoundTag.getInt("NewSpawn");
		this.isFight = compoundTag.getBoolean("IsFight");
		this.setTogeGlow(compoundTag.getBoolean("IsTogeGlow"));
		this.bossEvent.setId(this.getUUID());
	}


	@Override
	public void aiStep() {
		super.aiStep();
		this.bossEvent.update();
		this.heal(0.01f);
		this.hurtAboutTick = Math.max(0, this.hurtAboutTick - 1);
	}
	public void heal(float p_21116_) {
		p_21116_ = net.minecraftforge.event.ForgeEventFactory.onLivingHeal(this, p_21116_);
		if (p_21116_ <= 0) return;
		float f = this.getHealth();
		if (f > 0.0F) {
			this.setHealthTrue(f + p_21116_);
		}

	}

	@Override
	public boolean isInvulnerableTo(DamageSource damageSource) {
		if (damageSource.is(DamageTypes.CACTUS)
				|| damageSource.is(DamageTypes.SWEET_BERRY_BUSH)
				|| damageSource.is(DamageTypeTags.IS_EXPLOSION))
			return true;
		return super.isInvulnerableTo(damageSource);
	}


	public boolean togeHurt(DamageSource p_21016_, float p_21017_) {
		if (!net.minecraftforge.common.ForgeHooks.onLivingAttack(this, p_21016_, p_21017_)) return false;
		if (this.isInvulnerableTo(p_21016_)) {
			return false;
		} else if (this.level().isClientSide) {
			return false;
		} else if (this.isDeadOrDying()) {
			return false;
		} else if (p_21016_.is(DamageTypeTags.IS_FIRE) && this.hasEffect(MobEffects.FIRE_RESISTANCE)) {
			return false;
		} else {
			if (this.isSleeping() && !this.level().isClientSide) {
				this.stopSleeping();
			}

			this.noActionTime = 0;
			float f = p_21017_;
			boolean flag = false;
			float f1 = 0.0F;
			if (p_21017_ > 0.0F && this.isDamageSourceBlocked(p_21016_)) {
				net.minecraftforge.event.entity.living.ShieldBlockEvent ev = net.minecraftforge.common.ForgeHooks.onShieldBlock(this, p_21016_, p_21017_);
				if(!ev.isCanceled()) {
					if(ev.shieldTakesDamage()) this.hurtCurrentlyUsedShield(p_21017_);
					f1 = ev.getBlockedDamage();
					p_21017_ -= ev.getBlockedDamage();
					if (!p_21016_.is(DamageTypeTags.IS_PROJECTILE)) {
						Entity entity = p_21016_.getDirectEntity();
						if (entity instanceof LivingEntity) {
							LivingEntity livingentity = (LivingEntity)entity;
							this.blockUsingShield(livingentity);
						}
					}

					flag = p_21017_ <= 0;
				}
			}

			if (p_21016_.is(DamageTypeTags.IS_FREEZING) && this.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
				p_21017_ *= 5.0F;
			}

			this.walkAnimation.setSpeed(1.5F);
			boolean flag1 = true;
			if ((float)this.invulnerableTime > 10.0F && !p_21016_.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
				if (p_21017_ <= this.lastHurt) {
					return false;
				}

				this.actuallyHurt(p_21016_, p_21017_ - this.lastHurt);
				this.lastHurt = p_21017_;
				flag1 = false;
			} else {
				this.lastHurt = p_21017_;
				this.invulnerableTime = 20;
				this.actuallyHurt(p_21016_, p_21017_);
				this.hurtDuration = 10;
				this.hurtTime = this.hurtDuration;
			}
			if (p_21016_.is(DamageTypeTags.DAMAGES_HELMET) && !this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
				this.hurtHelmet(p_21016_, p_21017_);
				p_21017_ *= 0.75F;
			}
			Entity entity1 = p_21016_.getEntity();
			if (entity1 != null) {
				if (entity1 instanceof LivingEntity) {
					LivingEntity livingentity1 = (LivingEntity)entity1;
					if (!p_21016_.is(DamageTypeTags.NO_ANGER)) {
						this.setLastHurtByMob(livingentity1);
					}
				}
				if (entity1 instanceof Player) {
					Player player1 = (Player)entity1;
					this.lastHurtByPlayerTime = 100;
					this.lastHurtByPlayer = player1;
				} else if (entity1 instanceof net.minecraft.world.entity.TamableAnimal tamableEntity) {
					if (tamableEntity.isTame()) {
						this.lastHurtByPlayerTime = 100;
						LivingEntity livingentity2 = tamableEntity.getOwner();
						if (livingentity2 instanceof Player) {
							Player player = (Player)livingentity2;
							this.lastHurtByPlayer = player;
						} else {
							this.lastHurtByPlayer = null;
						}
					}
				}
			}
			if (flag1) {
				if (flag) {
					this.level().broadcastEntityEvent(this, (byte)29);
				} else {
					this.level().broadcastDamageEvent(this, p_21016_);
				}
				if (!p_21016_.is(DamageTypeTags.NO_IMPACT) && (!flag || p_21017_ > 0.0F)) {
					this.markHurt();
				}
				if (entity1 != null && !p_21016_.is(DamageTypeTags.IS_EXPLOSION)) {
					double d0 = entity1.getX() - this.getX();

					double d1;
					for(d1 = entity1.getZ() - this.getZ(); d0 * d0 + d1 * d1 < 1.0E-4D; d1 = (Math.random() - Math.random()) * 0.01D) {
						d0 = (Math.random() - Math.random()) * 0.01D;
					}

					this.knockback((double)0.4F, d0, d1);
					if (!flag) {
						this.indicateDamage(d0, d1);
					}
				}
			}
			if (this.isDeadOrDying()) {
				if (!this.checkTotemDeathProtection(p_21016_)) {
					SoundEvent soundevent = this.getDeathSound();
					if (flag1 && soundevent != null) {
						this.playSound(soundevent, this.getSoundVolume(), this.getVoicePitch());
					}

					this.die(p_21016_);
				}
			} else if (flag1) {
				this.playHurtSound(p_21016_);
			}
			boolean flag2 = !flag || p_21017_ > 0.0F;
			if (flag2) {
				this.lastDamageSource = p_21016_;
				this.lastDamageStamp = this.level().getGameTime();
			}
			if (entity1 instanceof ServerPlayer) {
				CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayer)entity1, this, p_21016_, f, p_21017_, flag);
			}
			return flag2;
		}
	}
	public void handleDamageEvent(DamageSource p_270229_) {
		this.walkAnimation.setSpeed(1.5F);
		this.invulnerableTime = 20;
		this.hurtDuration = 10;
		this.hurtTime = this.hurtDuration;
		SoundEvent soundevent = this.getHurtSound(p_270229_);
		if (soundevent != null) {
			this.playSound(soundevent, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
		}

		this.hurt(this.damageSources().generic(), 0.0F);
		this.lastDamageSource = p_270229_;
		this.lastDamageStamp = this.level().getGameTime();
	}
	protected void actuallyHurt(DamageSource p_21240_, float p_21241_) {
		if (!this.isInvulnerableTo(p_21240_)) {
			if (p_21241_ <= 0) return;
			p_21241_ = this.getDamageAfterArmorAbsorb(p_21240_, p_21241_);
			p_21241_ = this.getDamageAfterMagicAbsorb(p_21240_, p_21241_);
			float f1 = Math.max(p_21241_ - this.getAbsorptionAmount(), 0.0F);
			this.setAbsorptionAmount(this.getAbsorptionAmount() - (p_21241_ - f1));
			float f = p_21241_ - f1;
			if (f > 0.0F && f < 3.4028235E37F) {
				Entity entity = p_21240_.getEntity();
				if (entity instanceof ServerPlayer) {
					ServerPlayer serverplayer = (ServerPlayer)entity;
					serverplayer.awardStat(Stats.DAMAGE_DEALT_ABSORBED, Math.round(f * 10.0F));
				}
			}

			if (f1 != 0.0F) {
				this.getCombatTracker().recordDamage(p_21240_, f1);
				this.setHealthTrue(this.getHealth() - f1);
				this.setAbsorptionAmount(this.getAbsorptionAmount() - f1);
				this.gameEvent(GameEvent.ENTITY_DAMAGE);
			}
		}
	}
	public static boolean canSee(Entity target, Entity self) {
		float f = 0.0f * ((float)Math.PI / 180F);
		float f1 = -self.getYHeadRot() * ((float)Math.PI / 180F);
		float f2 = Mth.cos(f1);
		float f3 = Mth.sin(f1);
		float f4 = Mth.cos(f);
		float f5 = Mth.sin(f);
		Vec3 vec3 = new Vec3((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
		Vec3 object = target.getPosition(0.5f);
		Vec3 vec32 = object.vectorTo(self.position());
		vec32 = new Vec3(vec32.x, 0.0, vec32.z).normalize();
		return vec32.dot(vec3) < 0.0;
	}
	public static void maybeDisableShield(Player player, ItemStack itemStack, ItemStack itemStack2, LivingEntity attacker) {
		if (!itemStack.isEmpty() && !itemStack2.isEmpty() && itemStack.getItem().canDisableShield(itemStack2,itemStack2,player,attacker) && itemStack2.getItem() instanceof ShieldItem) {
			float f = 0.25F + (float) EnchantmentHelper.getBlockEfficiency(attacker) * 0.05F;
			if (attacker.getRandom().nextFloat() < f) {
				player.getCooldowns().addCooldown(itemStack2.getItem(), 100);
				attacker.level().broadcastEntityEvent(player, (byte)30);
			}
		}
	}
	public static BlockPos findSpawnPositionNearFillOnBlock(Entity entity, int n) {
		return findSpawnPositionNearFillOnBlock(entity.level(), entity.blockPosition(), n);
	}
	public static BlockPos findSpawnPositionNearFillOnBlock(LevelReader levelReader, BlockPos blockPos, int n) {
		BlockPos blockPos2 = findSpawnPositionNearFill(levelReader, blockPos, n);
		if (levelReader.getBlockState(new BlockPos(blockPos2.getX(), blockPos2.getY() - 1, blockPos2.getZ())).isAir()) {
			for(int i = 0; i < n * 4; ++i) {
				if (!levelReader.getBlockState(new BlockPos(blockPos2.getX(), blockPos2.getY() - i, blockPos2.getZ())).isAir()) {
					return new BlockPos(blockPos2.getX(), blockPos2.getY() - i + 1, blockPos2.getZ());
				}
			}
		}

		return blockPos2;
	}
	public static BlockPos findSpawnPositionNearFill(LevelReader levelReader, BlockPos blockPos, int n) {
		if (levelReader instanceof ServerLevel serverLevel) {
			PoiManager poiManager = serverLevel.getPoiManager();
			Optional<BlockPos> optional = poiManager.find((holder) -> holder.is(PoiTypes.MEETING), (blockPos1) -> true, blockPos, n, PoiManager.Occupancy.ANY);
			BlockPos blockPos3 = (BlockPos)optional.orElse(blockPos);
			return findSpawnPositionNear(serverLevel, blockPos3, n);
		} else {
			return findSpawnPositionNear(levelReader, blockPos, n);
		}
	}
	public static BlockPos findSpawnPositionNear(LevelReader levelReader, BlockPos blockPos, int n) {
		BlockPos blockPos2 = blockPos.above();
		for(int i = 0; i < 128; ++i) {
			int n4 = blockPos.getX() + RandomSource.create().nextInt(n * 2) - n;
			BlockPos blockPos3 = (new BlockPos(n4, blockPos.getY() + RandomSource.create().nextInt(n), blockPos.getZ() + RandomSource.create().nextInt(n * 2) - n)).above().above().above();
			BlockState blockState = levelReader.getBlockState(blockPos3);
			if (blockState.isAir()) {
				blockPos2 = blockPos3;
				break;
			}
		}
		return blockPos2;
	}

	private boolean checkTotemDeathProtection(DamageSource p_21263_) {
		if (p_21263_.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		} else {
			ItemStack itemstack = null;

			for(InteractionHand interactionhand : InteractionHand.values()) {
				ItemStack itemstack1 = this.getItemInHand(interactionhand);
				if (itemstack1.is(Items.TOTEM_OF_UNDYING) && net.minecraftforge.common.ForgeHooks.onLivingUseTotem(this, p_21263_, itemstack1, interactionhand)) {
					itemstack = itemstack1.copy();
					itemstack1.shrink(1);
					break;
				}
			}
			if (itemstack != null) {
				this.setHealthTrue(1.0F);
				this.removeAllEffects();
				this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
				this.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
				this.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
				this.level().broadcastEntityEvent(this, (byte)35);
			}

			return itemstack != null;
		}
	}

	@Nullable
	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverLevelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData, @Nullable CompoundTag compoundTag) {
		super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData, compoundTag);
		this.setHealthTrue(getMaxHealth());
		return spawnGroupData;
	}



	public boolean canChangeDimensions() {
		return false;
	}
	public boolean addEffect(MobEffectInstance p_182397_, @Nullable Entity p_182398_) {
		return false;
	}
	public boolean canBeAffected(MobEffectInstance p_31495_) {
		return false;
	}
	public Collection<MobEffectInstance> getActiveEffects() {
		return new ArrayList<>();
	}
	public Map<MobEffect, MobEffectInstance> getActiveEffectsMap() {
		return Maps.newHashMap();
	}
	public boolean hasEffect(MobEffect p_21024_) {
		return false;
	}
	@Nullable
	public MobEffectInstance getEffect(MobEffect p_21125_) {
		return null;
	}
	protected void onEffectUpdated(MobEffectInstance p_147192_, boolean p_147193_, @Nullable Entity p_147194_) {
	}

	//移除防御
	@Override
	public void remove(RemovalReason removalReason) {
		if (this.getHealth() <= 0) {
			super.remove(removalReason);
		}
	}

	@Override
	public void handleEntityEvent(byte by) {
		if (by == 67) {
			BossMusicPlayer.playBossMusic(this);
		}
		else if (by == 68) {
			BossMusicPlayer.stopBossMusic(this);
		}
		else {
			super.handleEntityEvent(by);
		}
	}

	@Override
	protected void dropCustomDeathLoot(DamageSource damageSource, int n, boolean bl) {
		Creeper creeper;
		super.dropCustomDeathLoot(damageSource, n, bl);
		Entity entity = damageSource.getEntity();
		if (entity instanceof Creeper && (creeper = (Creeper)entity).canDropMobsSkull()) {
			creeper.increaseDroppedSkulls();
			this.spawnAtLocation(TogesItems.TOGE_HEAD.get());
		}
	}
}
