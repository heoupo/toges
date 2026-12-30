package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.TogeArmParticleLayer;
import com.woupeolih.toges.client.model.TogeModel;
import com.woupeolih.toges.entity.boss.toge.TogeEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TogeRenderer extends MobRenderer<TogeEntity, TogeModel<TogeEntity>> {
	private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge.png");
	private static final ResourceLocation GLOW_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge_glow.png");

	public TogeRenderer(EntityRendererProvider.Context context) {
		super(context, new TogeModel<>(context.bakeLayer(TogeModel.LAYER_LOCATION)), 0.35F);
		this.addLayer(new TogeArmParticleLayer(this));
		this.addLayer(new CustomHeadLayer(this, context.getModelSet(), 1.0F, 1.0F, 1.0F, context.getItemInHandRenderer()));
		this.addLayer(new HumanoidArmorLayer(this, new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
		this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
	}

	@Override
	protected float getFlipDegrees(TogeEntity t) {
		return 0.0f;
	}

	@Override
	public void render(TogeEntity entity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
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

	protected int getBlockLightLevel(TogeEntity livingEntity, BlockPos blockPos) {
		return 15;
	}

	public ResourceLocation getTextureLocation(TogeEntity livingEntity) {
		return LOCATION;
	}
}
