package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.layer.HumanItemInHandLayer;
import com.woupeolih.toges.client.model.TogeNecromancerModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.boss.toge.TogeNecromancerEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

public class TogeNecromancerRenderer extends HumanoidMobRenderer<TogeNecromancerEntity, TogesHumanoidRenderState, TogeNecromancerModel<TogesHumanoidRenderState>> {
	private static final Identifier LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge_necromancer.png");
	private static final Identifier GLOW_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/toge_necromancer_glow.png");

	public TogeNecromancerRenderer(EntityRendererProvider.Context context) {
		super(context, new TogeNecromancerModel<>(context.bakeLayer(TogeNecromancerModel.LAYER_LOCATION)), 0.35F);
		this.addLayer(new TogesHumanoidArmorLayer<>(
				this,
				ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), TogesArmorModel::new),
				context.getEquipmentRenderer()));
		// 26.4.1: HumanoidMobRenderer auto-adds vanilla ItemInHandLayer, whose 26.4 offset differs
		// from the 1.21.1 Toges HumanItemInHandLayer. Replace it with the Toges-offset layer.
		this.layers.removeIf(layer -> layer instanceof ItemInHandLayer<?, ?>);
		this.addLayer(new HumanItemInHandLayer<>(this));
	}

	@Override
	public TogesHumanoidRenderState createRenderState() {
		return new TogesHumanoidRenderState();
	}

	@Override
	public void extractRenderState(TogeNecromancerEntity entity, TogesHumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
		state.attackTick = entity.getAttackTick();
		state.togeGlow = entity.isTogeGlow();
		state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
		state.idle.copyFrom(entity.idleAnimationState);
		state.start.copyFrom(entity.startAnimationState);
		state.shoot.copyFrom(entity.shootAnimationState);
		state.summon.copyFrom(entity.summonAnimationState);
		state.dead.copyFrom(entity.deadAnimationState);
	}

	@Override
	public void submit(TogesHumanoidRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		int spellLevel = 3;
		for (int i = 0; i < spellLevel; ++i) {
			poseStack.pushPose();
			poseStack.translate(
					spellLevel * 0.015f * (TogeRenderer.jitter(state.ageInTicks, i * 3 + 10) - 0.5f),
					spellLevel * 0.015f * (TogeRenderer.jitter(state.ageInTicks, i * 3 + 11) - 0.5f),
					spellLevel * 0.015f * (TogeRenderer.jitter(state.ageInTicks, i * 3 + 12) - 0.5f)
			);
			super.submit(state, poseStack, submitNodeCollector, camera);
			poseStack.popPose();
		}
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	@Override
	protected float getFlipDegrees() {
		return 0.0f;
	}

	@Override
	protected int getBlockLightLevel(TogeNecromancerEntity livingEntity, BlockPos blockPos) {
		return 15;
	}

	@Override
	public Identifier getTextureLocation(TogesHumanoidRenderState state) {
		return LOCATION;
	}
}
