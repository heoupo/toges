package com.woupeolih.toges.entity;

import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class ArmoredSpiteEntity extends RotspiteEntity {
	public ArmoredSpiteEntity(EntityType<? extends ArmoredSpiteEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
		this.setCanPickUpLoot(false);
	}

	protected void populateDefaultEquipmentSlots(RandomSource p_218949_, DifficultyInstance p_218950_) {
		this.setItemSlot(EquipmentSlot.MAINHAND, Items.IRON_SWORD.getDefaultInstance());
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 24);
		builder = builder.add(Attributes.ARMOR, 12);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 3);
		builder = builder.add(Attributes.FOLLOW_RANGE, 32);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
		builder = builder.add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0);
		return builder;
	}
	// TODO 26.4: Mob#isSunBurnTick() 已变为 private，日晒燃烧改由 BURN_IN_DAYLIGHT 标签 + Mob#burnUndead 驱动。
	// 旧实现覆写 isSunBurnTick() 返回 false 使武装恶意不受日晒燃烧；此处等价地屏蔽该标签（仅 Mob#aiStep 使用它）。
	@Override
	public boolean is(TagKey<EntityType<?>> tag) {
		return !EntityTypeTags.BURN_IN_DAYLIGHT.equals(tag) && super.is(tag);
	}

	@Nullable
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34297_, DifficultyInstance p_34298_, EntitySpawnReason p_34299_, @Nullable SpawnGroupData p_34300_) {
		p_34300_ = super.finalizeSpawn(p_34297_, p_34298_, p_34299_, p_34300_);
		this.setCanPickUpLoot(false);
		return p_34300_;
	}
}
