package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.BlockEntityModel;
import com.woupeolih.toges.entity.projectile.RollingEastLightningstoneMudEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class RollingEastLightningstoneMudEntityRenderer extends EntityRenderer<RollingEastLightningstoneMudEntity> {
	private final BlockEntityModel model;
	private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/projectiles/rolling_east_lightningstone_mud.png");

	public RollingEastLightningstoneMudEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
		model = new BlockEntityModel(context.bakeLayer(BlockEntityModel.LAYER_LOCATION));
	}

	@Override
	public void render(RollingEastLightningstoneMudEntity entityIn, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
		VertexConsumer vb = bufferIn.getBuffer(RenderType.entityCutout(this.getTextureLocation(entityIn)));
		poseStack.pushPose();
		if (entityIn.getDeltaMovement().lengthSqr() > 0) {
			double velocity = entityIn.getDeltaMovement().length(); // 运动速度
			// 旋转角度与速度成正比，速度越大角度增量越快
			float spinAngle = (entityIn.tickCount + partialTicks) * 10.0f * (float) velocity;
			poseStack.mulPose(Axis.YP.rotationDegrees(spinAngle));
		}
		model.renderToBuffer(poseStack, vb, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
		poseStack.popPose();
		super.render(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
	}

	@Override
	public ResourceLocation getTextureLocation(RollingEastLightningstoneMudEntity entity) {
		return LOCATION;
	}
}
