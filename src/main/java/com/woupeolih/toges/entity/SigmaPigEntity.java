package com.woupeolih.toges.entity;

import com.woupeolih.toges.entity.boss.in.ITogeGlowEntity;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.util.TogeGlow;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import javax.annotation.Nullable;

public class SigmaPigEntity extends Pig implements ITogeGlowEntity {
	private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.CARROT, Items.POTATO, Items.BEETROOT);
	public static final EntityDataAccessor<Boolean> IS_TOGE_GLOW = SynchedEntityData.defineId(SigmaPigEntity.class, EntityDataSerializers.BOOLEAN);
	public SigmaPigEntity(EntityType<? extends Pig> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
	}

	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, Ingredient.of(Items.CARROT_ON_A_STICK), false));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.2D, FOOD_ITEMS, false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1D));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MAX_HEALTH, 15);
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.22);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.TEMPT_RANGE, 10.0);
		return builder;
	}
	public boolean isTogeGlow() {
		return this.getEntityData().get(IS_TOGE_GLOW);
	}
	public void setTogeGlow(boolean bl) {
		this.getEntityData().set(IS_TOGE_GLOW, bl);
	}

	@Override
	protected Component getTypeName() {
		Component base = Component.translatable(this.getType().getDescriptionId());
		return this.isTogeGlow() ? TogeGlow.withPrefix(base) : base;
	}

	@Override
	public void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("IsTogeGlow", this.isTogeGlow());
	}
	@Override
	public void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setTogeGlow(input.getBooleanOr("IsTogeGlow", false));
	}
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(IS_TOGE_GLOW, false);
	}
	@Nullable
	public Pig getBreedOffspring(ServerLevel p_148890_, AgeableMob p_148891_) {
		return TogesEntityType.SIGMA_PIG.get().create(p_148890_, EntitySpawnReason.BREEDING);
	}
}
