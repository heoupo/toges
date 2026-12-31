package com.woupeolih.toges.entity;

import com.woupeolih.toges.init.TogesEntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class AlphaCowEntity extends Cow {
	public AlphaCowEntity(EntityType<? extends AlphaCowEntity> p_28285_, Level p_28286_) {
		super(p_28285_, p_28286_);
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MAX_HEALTH, 15);
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.22);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.TEMPT_RANGE, 10.0);
		return builder;
	}

	@Nullable
	public Cow getBreedOffspring(ServerLevel p_148890_, AgeableMob p_148891_) {
		return TogesEntityType.ALPHA_COW.get().create(p_148890_, EntitySpawnReason.BREEDING);
	}
}
