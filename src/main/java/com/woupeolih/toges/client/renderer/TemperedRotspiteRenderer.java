package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.BabyRotspiteModel;
import com.woupeolih.toges.client.model.RotspiteModel;
import com.woupeolih.toges.client.model.TemperedBabyRotspiteModel;
import com.woupeolih.toges.client.model.TemperedRotspiteModel;
import com.woupeolih.toges.entity.RotspiteEntity;
import com.woupeolih.toges.entity.summoned.TemperedRotspiteEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TemperedRotspiteRenderer extends HumanoidMobRenderer<TemperedRotspiteEntity, TemperedRotspiteModel<TemperedRotspiteEntity>> {
	private static final ResourceLocation ZOMBIE_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_rotspite.png");
	private static final ResourceLocation ZOMBIE_BABY_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_rotspite_baby.png");
	private final TemperedRotspiteModel<TemperedRotspiteEntity> base;
	private final TemperedBabyRotspiteModel<TemperedRotspiteEntity> baby;

	public TemperedRotspiteRenderer(EntityRendererProvider.Context context) {
		super(context, new TemperedRotspiteModel<>(context.bakeLayer(TemperedRotspiteModel.LAYER_LOCATION)),
				0.5F);
		this.addLayer(new HumanoidArmorLayer(this, new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
		this.base = new TemperedRotspiteModel<>(context.bakeLayer(TemperedRotspiteModel.LAYER_LOCATION));
		this.baby = new TemperedBabyRotspiteModel<>(context.bakeLayer(TemperedBabyRotspiteModel.LAYER_LOCATION));

	}
	@Override
	public void render(TemperedRotspiteEntity t, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
		this.model = t.isBaby() ? this.baby : this.base;
		super.render(t, f, f2, poseStack, multiBufferSource, n);
	}
	@Override
	protected void scale(TemperedRotspiteEntity entity, PoseStack poseStack, float f) {
		if(entity.isBaby()) {
			poseStack.scale(2.0f, 2.0f, 2.0f);
		}
		super.scale(entity, poseStack, f);
	}
	public ResourceLocation getTextureLocation(TemperedRotspiteEntity entity) {
		return entity.isBaby() ? ZOMBIE_BABY_LOCATION : ZOMBIE_LOCATION;
	}

	protected boolean isShaking(TemperedRotspiteEntity p_113773_) {
		return super.isShaking(p_113773_) ;
	}
}
