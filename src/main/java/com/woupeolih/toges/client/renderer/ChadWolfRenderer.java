package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.ChadWolfHeldItemLayer;
import com.woupeolih.toges.client.model.ChadWolfModel;
import com.woupeolih.toges.client.model.TogesWolfRenderState;
import com.woupeolih.toges.entity.ChadWolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1 RenderPearl：`Wolf` 的风化深色、尾巴角度等都改由 {@link TogesWolfRenderState}（继承
 * {@code WolfRenderState}）承载；旧的 `getBob` 覆写已随渲染状态化移除。
 * 旧 `render()` 里 `model.setColor(wetShade)` 改由 {@link #getModelTint} 实现（与原版 WolfRenderer 一致）。
 */
public class ChadWolfRenderer extends MobRenderer<ChadWolfEntity, TogesWolfRenderState, ChadWolfModel<TogesWolfRenderState>> {
	private static final Identifier WOLF_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chad_wolf.png");

	public ChadWolfRenderer(EntityRendererProvider.Context context) {
		super(context, new ChadWolfModel<>(context.bakeLayer(ChadWolfModel.LAYER_LOCATION)), 0.5F);
		this.addLayer(new ChadWolfHeldItemLayer<>(this));
	}

	@Override
	public TogesWolfRenderState createRenderState() {
		return new TogesWolfRenderState();
	}

	@Override
	public void extractRenderState(ChadWolfEntity entity, TogesWolfRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isAngry = entity.isAngry();
		state.isSitting = entity.isInSittingPose();
		state.tailAngle = entity.getTailAngle();
		state.headRollAngle = entity.getHeadRollAngle(partialTicks);
		state.shakeAnim = entity.getShakeAnim(partialTicks);
		state.wetShade = entity.getWetShade(partialTicks);
		state.mainArm = entity.getMainArm();
		state.mainHandItemStack = entity.getMainHandItem();
		state.offHandItemStack = entity.getOffhandItem();
	}

	@Override
	protected int getModelTint(TogesWolfRenderState state) {
		float wetShade = state.wetShade;
		return wetShade == 1.0F ? -1 : ARGB.colorFromFloat(1.0F, wetShade, wetShade, wetShade);
	}

	@Override
	protected void scale(TogesWolfRenderState state, PoseStack poseStack) {
		poseStack.scale(1.2F, 1.2F, 1.2F);
		super.scale(state, poseStack);
	}

	@Override
	public Identifier getTextureLocation(TogesWolfRenderState state) {
		return WOLF_LOCATION;
	}
}
