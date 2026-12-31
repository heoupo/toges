package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.layer.TogeArmParticleLayer;
import com.woupeolih.toges.client.model.TogeModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.boss.toge.TogeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1 RenderPearl：旧 {@code render(entity, ...)} 里的 3 次随机位移叠画改在
 * {@link #submit} 中用 {@link TogesHumanoidRenderState#ageInTicks} 的确定性伪随机实现，
 * 仍然在正常绘制前后各叠 3 层，保持“发光重影”观感。
 * 26.4.1 的 {@code HumanoidMobRenderer} 自带 CustomHeadLayer / WingsLayer / ItemInHandLayer。
 */
public class TogeRenderer extends HumanoidMobRenderer<TogeEntity, TogesHumanoidRenderState, TogeModel<TogesHumanoidRenderState>> {
	private static final Identifier LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge.png");
	private static final Identifier GLOW_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge_glow.png");

	public TogeRenderer(EntityRendererProvider.Context context) {
		super(context, new TogeModel<>(context.bakeLayer(TogeModel.LAYER_LOCATION)), 0.35F);
		this.addLayer(new TogeArmParticleLayer(this));
		this.addLayer(new TogesHumanoidArmorLayer<>(
				this,
				ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), TogesArmorModel::new),
				context.getEquipmentRenderer()));
	}

	@Override
	public TogesHumanoidRenderState createRenderState() {
		return new TogesHumanoidRenderState();
	}

	@Override
	public void extractRenderState(TogeEntity entity, TogesHumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
		state.attackTick = entity.getAttackTick();
		state.togeGlow = entity.isTogeGlow();
		state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
		state.idle.copyFrom(entity.idleAnimationState);
		state.start.copyFrom(entity.startAnimationState);
		state.attack1.copyFrom(entity.attack1AnimationState);
		state.attack2.copyFrom(entity.attack2AnimationState);
		state.dead.copyFrom(entity.deadAnimationState);
	}

	@Override
	public void submit(TogesHumanoidRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		int spellLevel = 3;
		for (int i = 0; i < spellLevel; ++i) {
			poseStack.pushPose();
			poseStack.translate(
					spellLevel * 0.015f * (jitter(state.ageInTicks, i * 3) - 0.5f),
					spellLevel * 0.015f * (jitter(state.ageInTicks, i * 3 + 1) - 0.5f),
					spellLevel * 0.015f * (jitter(state.ageInTicks, i * 3 + 2) - 0.5f)
			);
			super.submit(state, poseStack, submitNodeCollector, camera);
			poseStack.popPose();
		}
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	/** 等价于旧 {@code entity.getRandom().nextFloat()}：按帧/序号产生 [0,1) 的确定性伪随机数。 */
	public static float jitter(float ageInTicks, int salt) {
		float v = Mth.sin(ageInTicks * 12.9898F + salt * 78.233F) * 43758.5453F;
		return v - Mth.floor(v);
	}

	@Override
	protected float getFlipDegrees() {
		return 0.0f;
	}

	@Override
	protected int getBlockLightLevel(TogeEntity livingEntity, BlockPos blockPos) {
		return 15;
	}

	@Override
	public Identifier getTextureLocation(TogesHumanoidRenderState state) {
		return LOCATION;
	}
}
