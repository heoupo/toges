package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.ChadWolfHeldItemLayer;
import com.woupeolih.toges.client.model.ChadWolfModel;
import com.woupeolih.toges.entity.ChadWolfEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.animal.Wolf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChadWolfRenderer extends MobRenderer<ChadWolfEntity, ChadWolfModel<ChadWolfEntity>> {
	private static final ResourceLocation WOLF_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/chad_wolf.png");

	public ChadWolfRenderer(EntityRendererProvider.Context context) {
		super(context, new ChadWolfModel<>(context.bakeLayer(ChadWolfModel.LAYER_LOCATION)), 0.5F);
		this.addLayer(new ChadWolfHeldItemLayer(this, context.getItemInHandRenderer()));
	}

	protected float getBob(ChadWolfEntity p_116528_, float p_116529_) {
		return p_116528_.getTailAngle();
	}

	public void render(ChadWolfEntity p_116531_, float p_116532_, float p_116533_, PoseStack p_116534_, MultiBufferSource p_116535_, int p_116536_) {
		if (p_116531_.isWet()) {
			float f = p_116531_.getWetShade(p_116533_);
			this.model.setColor(FastColor.ARGB32.colorFromFloat(1.0F, f, f, f));
		}

		super.render(p_116531_, p_116532_, p_116533_, p_116534_, p_116535_, p_116536_);
		if (p_116531_.isWet()) {
			this.model.setColor(-1);
		}

	}

	protected void scale(ChadWolfEntity entity, PoseStack poseStack, float f) {
		poseStack.scale(1.2F, 1.2F, 1.2F);
		super.scale(entity, poseStack, f);
	}
	public ResourceLocation getTextureLocation(ChadWolfEntity p_116526_) {
		return WOLF_LOCATION;
	}
}
