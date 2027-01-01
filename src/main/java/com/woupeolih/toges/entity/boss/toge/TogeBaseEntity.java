package com.woupeolih.toges.entity.boss.toge;

import com.google.common.collect.Maps;
import com.woupeolih.toges.client.sound.BossMusicPlayer;
import com.woupeolih.toges.compat.CuriosCompat;
import com.woupeolih.toges.config.TogesConfig;
import com.woupeolih.toges.entity.boss.in.IBossEntity;
import com.woupeolih.toges.entity.boss.in.ITogeGlowEntity;
import com.woupeolih.toges.event.ArmorEvent;
import com.woupeolih.toges.event.TogesBossEvent;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesSoundEvents;
import com.woupeolih.toges.util.TogeGlow;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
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
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.damagesource.DamageContainer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

public abstract class TogeBaseEntity extends Animal implements ITogeGlowEntity , IBossEntity {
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
	public boolean wantsToPickUp(ServerLevel level, ItemStack itemStack) {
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
		return super.wantsToPickUp(level, itemStack);
	}

	@Override
	protected boolean canReplaceCurrentItem(ItemStack newItem, ItemStack oldItem, EquipmentSlot slot) {
		if (newItem.getItem() instanceof BowItem) {
			return false;
		}
		if (newItem.getItem() instanceof CrossbowItem) {
			return false;
		}
		if (newItem.getItem() instanceof ShieldItem) {
			return false;
		}
		return super.canReplaceCurrentItem(newItem, oldItem, slot);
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
	public void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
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
		return SoundEvents.ANVIL_LAND;
	}
	@Override
	public boolean isLeftHanded() {
		return false;
	}
	@Override
	public boolean isPushedByFluid(Fluid fluid) {
		return false;
	}
	// 26.4: the old minecraft:freeze_immune_entity_types tag no longer exists; keep the two Toge
	// lords freeze-immune via the vanilla LivingEntity#canFreeze hook instead.
	@Override
	public boolean canFreeze() {
		return false;
	}
	//	@Override
//	public boolean isPushable() {
//		return false;
//	}
	//禁用拴绳拴住
	@Override
	public boolean canBeLeashed() {
		return false;
	}
	// 26.4: Mob#canDisableShield 已移除，禁盾时长改由 getSecondsToDisableBlocking 控制（5 秒 = 旧版 100 tick）。
	@Override
	public float getSecondsToDisableBlocking() {
		return 5.0F;
	}
	@Override
	public void knockback(double power, double xd, double zd, DamageSource source, float damage, boolean comesFromEffect) {
		super.knockback(0.0D, 0.0D, 0.0D, source, 0.0F, comesFromEffect);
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
	public SoundEvent getTBossMusic() {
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
	public void kill(ServerLevel level) {
		this.setHealthTrue(0);
	}
	public void setHealthTrue(float p_21154_) {
		super.setHealth(p_21154_);
		//血量变化时立即同步BOSS血条，保证死亡一击也能把血条清空
		if (this.bossEvent != null) {
			this.bossEvent.setProgress(Math.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));
		}
	}
	@Override
	public void setHealth(float p_21154_) {
	}

	@Override
	public void die(DamageSource damageSource) {
		//死亡一击时清空血条（死亡动画期间血条还会显示一会儿）
		this.bossEvent.setProgress(0.0F);
		super.die(damageSource);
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
	private boolean breedingEasterEggSpoken;
	public int hurtAboutTick;
	public boolean isFight;
	public boolean isTogeGlow() {
		return this.getEntityData().get(IS_TOGE_GLOW);
	}
	public void setTogeGlow(boolean bl) {
		this.getEntityData().set(IS_TOGE_GLOW, bl);
	}

	/**
	 * 26.4: replaces the old LivingEntityMixin#getTypeName override for Toge lords. Only the
	 * default type name gets the prefix (a custom name keeps precedence, as in 1.21.1).
	 */
	@Override
	protected Component getTypeName() {
		Component base = Component.translatable(this.getType().getDescriptionId());
		return this.isTogeGlow() ? TogeGlow.withPrefix(base) : base;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("StartTick", this.startTick);
		output.putInt("Talk", this.talk);
		output.putInt("TalkTick", this.talkTick);
		output.putInt("HurtAboutTick", this.hurtAboutTick);
		output.putInt("NewSpawn", this.newSpawn);
		output.putBoolean("IsFight", this.isFight);
		output.putBoolean("IsTogeGlow", this.isTogeGlow());
	}
	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		if (this.hasCustomName()) {
			this.bossEvent.setName(this.getDisplayName());
		}
		this.startTick = input.getIntOr("StartTick", 0);
		this.talk = input.getIntOr("Talk", 0);
		this.talkTick = input.getIntOr("TalkTick", 0);
		this.hurtAboutTick = input.getIntOr("HurtAboutTick", 0);
		this.newSpawn = input.getIntOr("NewSpawn", 0);
		this.isFight = input.getBooleanOr("IsFight", false);
		// Toge lords glow by default (TogeEntity/TogeNecromancerEntity define the synched default as true).
		// A /summon or empty NBT load still runs readAdditionalSaveData with a missing key; defaulting to
		// false here silently removed the "无敌宇宙" name prefix and glow from freshly summoned bosses.
		this.setTogeGlow(input.getBooleanOr("IsTogeGlow", true));
		this.bossEvent.setId(this.getUUID());
	}


	@Override
	public void aiStep() {
		super.aiStep();
		this.bossEvent.update();
		this.heal(0.01f);
		this.hurtAboutTick = Math.max(0, this.hurtAboutTick - 1);
		if (!this.isInLove()) {
			this.breedingEasterEggSpoken = false;
		}
	}

	protected void speakBreedingEasterEgg() {
		if (this.breedingEasterEggSpoken || !this.isInLove()) {
			return;
		}
		this.breedingEasterEggSpoken = true;
		this.speakEasterEgg("talk.toges.easter_egg_breeding");
	}

	protected void speakEasterEgg(String translationKey) {
		Component message = Component.translatable(translationKey, this.getName()).withStyle(ChatFormatting.DARK_PURPLE);
		// Give the easter egg some room before TogeEntity's regular talk loop speaks again.
		this.talkTick = Math.max(this.talkTick, 120);
		for (ServerPlayer player : this.level().getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64.0D))) {
			player.sendSystemMessage(message);
			player.sendOverlayMessage(message);
		}
	}
	public void heal(float p_21116_) {
		p_21116_ = net.neoforged.neoforge.event.EventHooks.onLivingHeal(this, p_21116_);
		if (p_21116_ <= 0) return;
		float f = this.getHealth();
		if (f > 0.0F) {
			this.setHealthTrue(f + p_21116_);
		}

	}

	@Override
	public boolean isInvulnerableTo(ServerLevel level, DamageSource damageSource) {
		if (damageSource.is(DamageTypes.CACTUS)
				|| damageSource.is(DamageTypes.SWEET_BERRY_BUSH)
				|| damageSource.is(DamageTypeTags.IS_EXPLOSION))
			return true;
		return super.isInvulnerableTo(level, damageSource);
	}


	public boolean togeHurt(ServerLevel level, DamageSource source, float amount) {
		if (this.isInvulnerableTo(level, source)) {
			return false;
		} else if (this.level().isClientSide()) {
			return false;
		} else if (this.isDeadOrDying()) {
			return false;
		} else if (source.is(DamageTypeTags.IS_FIRE) && this.hasEffect(MobEffects.FIRE_RESISTANCE)) {
			return false;
		} else {
			this.damageContainers.push(new DamageContainer(source, amount));
			if (CommonHooks.onEntityIncomingDamage(this, this.damageContainers.peek())) {
				this.damageContainers.pop();
				return false;
			}
			if (this.isSleeping() && !this.level().isClientSide()) {
				this.stopSleeping();
			}
			this.noActionTime = 0;
			amount = this.damageContainers.peek().getNewDamage();
			float f = amount;
			boolean flag = false;
			float f1 = 0.0F;
			// 26.4: 格挡/盾牌结算统一由 LivingEntity#applyItemBlocking 处理（含 LivingShieldBlockEvent、
			// 盾牌耐久与 blockedByItem）；旧的 isDamageSourceBlocked/onDamageBlock/hurtCurrentlyUsedShield/blockUsingShield 已移除。
			if (amount > 0.0F) {
				var blockedDamage = this.applyItemBlocking(level, source, amount);
				if (blockedDamage.isPresent()) {
					f1 = blockedDamage.get();
					amount = this.damageContainers.peek().getNewDamage();
					flag = amount <= 0.0F;
				}
			}

			if (source.is(DamageTypeTags.IS_FREEZING) && this.is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
				amount *= 5.0F;
			}
			if (!source.is(DamageTypes.GENERIC_KILL) && amount > TogesConfig.TOGEHelmetDamageCap) {
				boolean helmet = getItemBySlot(EquipmentSlot.HEAD).getItem() == TogesItems.TOGE_HELMET.get()
						|| CuriosCompat.hasCurio(this, TogesItems.TOGE_HELMET.get());
				if (helmet) amount = (float) TogesConfig.TOGEHelmetDamageCap;
			}
			if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.ThasDamageCap()) {
				float cap = this.TDamageCap(source, source.getEntity());
				if (amount > cap) amount = cap;
			}
			if (amount <= 0.0F) {
				this.damageContainers.pop();
				return false;
			}
			this.damageContainers.peek().setNewDamage(amount);

			this.walkAnimation.setSpeed(1.5F);
			boolean flag1 = true;
			if ((float)this.damageCooldownTime > 10.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
				if (amount <= this.lastHurt) {
					this.damageContainers.pop();
					return false;
				}

				this.actuallyHurt(level, source, amount - this.lastHurt);
				this.lastHurt = amount;
				flag1 = false;
			} else {
				this.lastHurt = amount;
				this.damageCooldownTime = 20;
				this.actuallyHurt(level, source, amount);
				this.hurtDuration = 10;
				this.hurtTime = this.hurtDuration;
			}
			if (source.is(DamageTypeTags.DAMAGES_HELMET) && !this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
				this.hurtHelmet(source, amount);
				amount *= 0.75F;
			}
			Entity entity1 = source.getEntity();
			if (entity1 != null) {
				if (entity1 instanceof LivingEntity) {
					LivingEntity livingentity1 = (LivingEntity)entity1;
					if (!source.is(DamageTypeTags.NO_ANGER)) {
						this.setLastHurtByMob(livingentity1);
					}
				}
				if (entity1 instanceof Player) {
					Player player1 = (Player)entity1;
					this.setLastHurtByPlayer(player1, 100);
				} else if (entity1 instanceof net.minecraft.world.entity.TamableAnimal tamableEntity) {
					if (tamableEntity.isTame()) {
						LivingEntity livingentity2 = tamableEntity.getOwner();
						if (livingentity2 instanceof Player player) {
							this.setLastHurtByPlayer(player, 100);
						}
					}
				}
			}
			if (flag1) {
				if (flag) {
					this.level().broadcastEntityEvent(this, (byte)29);
				} else {
					this.level().broadcastDamageEvent(this, source);
				}
				if (!source.is(DamageTypeTags.NO_IMPACT) && (!flag || amount > 0.0F)) {
					this.markHurt();
				}
				if (entity1 != null && !source.is(DamageTypeTags.IS_EXPLOSION)) {
					double d0 = entity1.getX() - this.getX();

					double d1;
					for(d1 = entity1.getZ() - this.getZ(); d0 * d0 + d1 * d1 < 1.0E-4D; d1 = (Math.random() - Math.random()) * 0.01D) {
						d0 = (Math.random() - Math.random()) * 0.01D;
					}

					this.knockback((double)0.4F, d0, d1, source, amount);
					if (!flag) {
						this.indicateDamage(d0, d1);
					}
				}
			}
			if (this.isDeadOrDying()) {
				if (!this.checkTotemDeathProtection(source)) {
					SoundEvent soundevent = this.getDeathSound();
					if (flag1 && soundevent != null) {
						this.playSound(soundevent, this.getSoundVolume(), this.getVoicePitch());
					}

					this.die(source);
				}
			} else if (flag1) {
				this.playHurtSound(source);
			}
			boolean flag2 = !flag || amount > 0.0F;
			if (flag2) {
				this.lastDamageSource = source;
				this.lastDamageStamp = this.level().getGameTime();
			}
			if (entity1 instanceof ServerPlayer) {
				CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayer)entity1, this, source, f, amount, flag);
			}
			this.damageContainers.pop();
			return flag2;
		}
	}
	@Override
	public void handleDamageEvent(DamageSource p_270229_) {
		this.walkAnimation.setSpeed(1.5F);
		this.damageCooldownTime = 20;
		this.hurtDuration = 10;
		this.hurtTime = this.hurtDuration;
		SoundEvent soundevent = this.getHurtSound(p_270229_);
		if (soundevent != null) {
			this.playSound(soundevent, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
		}

		this.lastDamageSource = p_270229_;
		this.lastDamageStamp = this.level().getGameTime();
	}
	@Override
	protected void actuallyHurt(ServerLevel level, DamageSource p_21240_, float p_21241_) {
		if (!this.isInvulnerableTo(level, p_21240_)) {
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


	private boolean checkTotemDeathProtection(DamageSource p_21263_) {
		if (p_21263_.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		} else {
			ItemStack itemstack = null;

			for(InteractionHand interactionhand : InteractionHand.values()) {
				ItemStack itemstack1 = this.getItemInHand(interactionhand);
				if (itemstack1.is(Items.TOTEM_OF_UNDYING) && net.neoforged.neoforge.common.CommonHooks.onLivingUseTotem(this, p_21263_, itemstack1, interactionhand)) {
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
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverLevelAccessor, DifficultyInstance difficultyInstance, EntitySpawnReason mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
		super.finalizeSpawn(serverLevelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
		this.setHealthTrue(getMaxHealth());
		return spawnGroupData;
	}



	@Override
	public boolean canTeleport(Level p_352904_, Level p_352909_) {
		return false;
	}
	@Override
	public boolean addEffect(MobEffectInstance p_182397_, @Nullable Entity p_182398_) {
		return false;
	}
	@Override
	@SuppressWarnings("deprecation")
	public boolean canBeAffected(MobEffectInstance p_31495_) {
		return false;
	}
	@Override
	public Collection<MobEffectInstance> getActiveEffects() {
		return new ArrayList<>();
	}
	@Override
	public Map<Holder<MobEffect>, MobEffectInstance> getActiveEffectsMap() {
		return Maps.newHashMap();
	}
	@Override
	public boolean hasEffect(Holder<MobEffect> p_21024_) {
		return false;
	}
	@Override
	@Nullable
	public MobEffectInstance getEffect(Holder<MobEffect> p_21125_) {
		return null;
	}
	@Override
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
	protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean bl) {
		super.dropCustomDeathLoot(serverLevel, damageSource, bl);
		Entity entity = damageSource.getEntity();
		// TODO 26.4: Creeper#canDropMobsSkull/increaseDroppedSkulls were removed; vanilla now drops charged-creeper
		// loot through Creeper#killedEntity + the charged_creeper loot table. The mod has no table entry for its
		// custom heads, so keep the old charged-creeper head drop here.
		if (entity instanceof Creeper creeper && creeper.isPowered()) {
			this.spawnAtLocation(serverLevel, new ItemStack(TogesItems.TOGE_HEAD.get()));
		}
	}
}
