package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.ChadWolfArmorLayer;
import com.woupeolih.toges.client.layer.ChadWolfCollarLayer;
import com.woupeolih.toges.client.layer.ChadWolfHeldItemLayer;
import com.woupeolih.toges.client.model.BabyChadWolfModel;
import com.woupeolih.toges.client.model.ChadWolfModel;
import com.woupeolih.toges.client.model.ChadWolfRenderState;
import com.woupeolih.toges.entity.ChadWolfEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class ChadWolfRenderer extends MobRenderer<ChadWolfEntity, ChadWolfRenderState, ChadWolfModel<ChadWolfRenderState>> {
	private static final Identifier WOLF_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chad_wolf/chad_wolf.png");
	private static final Identifier WOLF_BABY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chad_wolf/chad_wolf_baby.png");
	private final ChadWolfModel<ChadWolfRenderState> adultModel;
	private final ChadWolfModel<ChadWolfRenderState> babyModel;

	public ChadWolfRenderer(EntityRendererProvider.Context context) {
		super(context, new ChadWolfModel<>(context.bakeLayer(ChadWolfModel.LAYER_LOCATION)), 0.5F);
        this.adultModel = this.model;
        this.babyModel = new BabyChadWolfModel<>(context.bakeLayer(BabyChadWolfModel.LAYER_LOCATION));
		this.addLayer(new ChadWolfArmorLayer(this, this.adultModel, context.getEquipmentRenderer()));
        this.addLayer(new ChadWolfHeldItemLayer<>(this));
		this.addLayer(new ChadWolfCollarLayer(this));
	}
	@Override
	public void submit(ChadWolfRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		this.model = state.isBaby ? this.babyModel : this.adultModel;
		super.submit(state, poseStack, submitNodeCollector, camera);
	}
	@Override
	public ChadWolfRenderState createRenderState() {
		return new ChadWolfRenderState();
	}

	@Override
	public void extractRenderState(ChadWolfEntity entity, ChadWolfRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.bodyArmorItem = entity.getBodyArmorItem().copy();
		state.collarColor = entity.isTame() ? entity.getCollarColor() : null;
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
	protected int getModelTint(ChadWolfRenderState state) {
		float wetShade = state.wetShade;
		return wetShade == 1.0F ? -1 : ARGB.colorFromFloat(1.0F, wetShade, wetShade, wetShade);
	}

	@Override
	public Identifier getTextureLocation(ChadWolfRenderState state) {
		return state.isBaby ? WOLF_BABY_LOCATION : WOLF_LOCATION;
	}
}
