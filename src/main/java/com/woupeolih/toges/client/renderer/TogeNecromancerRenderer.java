package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.HumanItemInHandLayer;
import com.woupeolih.toges.client.model.TogeNecromancerModel;
import com.woupeolih.toges.entity.boss.toge.TogeNecromancerEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TogeNecromancerRenderer extends MobRenderer<TogeNecromancerEntity, TogeNecromancerModel<TogeNecromancerEntity>> {
	private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge_necromancer.png");
	private static final ResourceLocation GLOW_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge_necromancer_glow.png");

	public TogeNecromancerRenderer(EntityRendererProvider.Context context) {
		super(context, new TogeNecromancerModel<>(context.bakeLayer(TogeNecromancerModel.LAYER_LOCATION)), 0.35F);
		this.addLayer(new CustomHeadLayer(this, context.getModelSet(), 1.0F, 1.0F, 1.0F, context.getItemInHandRenderer()));
		this.addLayer(new HumanoidArmorLayer(this, new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
		this.addLayer(new HumanItemInHandLayer<>(this, context.getItemInHandRenderer()));
	}

	@Override
	protected float getFlipDegrees(TogeNecromancerEntity t) {
		return 0.0f;
	}

	@Override
	public void render(TogeNecromancerEntity entity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
		int spellLevel = 3;
		for (int i = 0; i < spellLevel; ++i) {
			poseStack.pushPose();
			poseStack.translate(
					spellLevel * 0.015f * (entity.getRandom().nextFloat() - 0.5f),
					spellLevel * 0.015f * (entity.getRandom().nextFloat() - 0.5f),
					spellLevel * 0.015f * (entity.getRandom().nextFloat() - 0.5f)
			);
			super.render(entity, f, f2, poseStack, multiBufferSource, n);
			poseStack.popPose();
		}
		super.render(entity, f, f2, poseStack, multiBufferSource, n);
	}

	protected int getBlockLightLevel(TogeNecromancerEntity livingEntity, BlockPos blockPos) {
		return 15;
	}

	public ResourceLocation getTextureLocation(TogeNecromancerEntity livingEntity) {
		return LOCATION;
	}
}
