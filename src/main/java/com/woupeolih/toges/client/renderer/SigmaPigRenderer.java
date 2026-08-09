package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.GlowOtherBodyLayer;
import com.woupeolih.toges.client.model.SigmaPigModel;
import com.woupeolih.toges.client.model.TogeModel;
import com.woupeolih.toges.entity.SigmaPigEntity;
import com.woupeolih.toges.entity.toge.TogeNecromancerEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.SaddleLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Pig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SigmaPigRenderer extends MobRenderer<SigmaPigEntity, SigmaPigModel<SigmaPigEntity>> {
	private static final ResourceLocation PIG_LOCATION = new ResourceLocation(Toges.MODID, "textures/entity/sigma_pig.png");

	public SigmaPigRenderer(EntityRendererProvider.Context context) {
		super(context, new SigmaPigModel<>(context.bakeLayer(SigmaPigModel.LAYER_LOCATION)), 0.7F);
		this.addLayer(new SaddleLayer<>(this, new SigmaPigModel<>(context.bakeLayer(SigmaPigModel.LAYER_LOCATION)), new ResourceLocation(Toges.MODID, "textures/entity/sigma_pig_saddle.png")));
		this.addLayer(new HumanoidArmorLayer(this, new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));;
		this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
	}
	@Override
	public void render(SigmaPigEntity entity, float f, float f2, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
		int spellLevel = 3;
		if (entity.isTogeGlow()){
			for (int i = 0; i < spellLevel; ++i) {
				poseStack.pushPose();
				poseStack.translate(
					spellLevel * 0.015f * (entity.getRandom().nextFloat() - 0.5f),
					spellLevel * 0.015f * (entity.getRandom().nextFloat() - 0.5f),
					spellLevel * 0.015f * (entity.getRandom().nextFloat() - 0.5f)
			);
			super.render(entity, f, f2, poseStack, multiBufferSource, n);
			poseStack.popPose();
		}}
		super.render(entity, f, f2, poseStack, multiBufferSource, n);
	}
	public ResourceLocation getTextureLocation(SigmaPigEntity pig) {
		return PIG_LOCATION;
	}
}