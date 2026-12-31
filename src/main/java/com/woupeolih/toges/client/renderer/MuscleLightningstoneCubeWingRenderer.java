package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.layer.HumanItemInHandLayer;
import com.woupeolih.toges.client.layer.MuscleLightningstoneCubeWingEyeLayer;
import com.woupeolih.toges.client.model.MuscleLightningstoneCubeWingModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.summoned.MuscleLightningstoneCubeWingEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1：旧版 {@code CustomHeadLayer(this, modelSet, 2.0F, 2.0F, 2.0F, ...)} 的头饰 2 倍缩放
 * 用 {@link CustomHeadLayer.Transforms} 保留；因此这里继续直接继承 {@code MobRenderer} 并手动加层，
 * 而不是用会自动添加默认 CustomHeadLayer/ItemInHandLayer 的 {@code HumanoidMobRenderer}。
 */
public class MuscleLightningstoneCubeWingRenderer extends MobRenderer<MuscleLightningstoneCubeWingEntity, TogesHumanoidRenderState, MuscleLightningstoneCubeWingModel<TogesHumanoidRenderState>> {
	private static final Identifier LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/muscle_lightningstone_cube_wing/muscle_lightningstone_cube_wing.png");
	private static final Identifier REDSTONE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/muscle_lightningstone_cube_wing/muscle_redstone_cube_wing.png");

	public MuscleLightningstoneCubeWingRenderer(EntityRendererProvider.Context context) {
		super(context, new MuscleLightningstoneCubeWingModel<>(context.bakeLayer(MuscleLightningstoneCubeWingModel.LAYER_LOCATION)), 1.0f);
		this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache(), new CustomHeadLayer.Transforms(0.0F, 0.0F, 2.0F, 2.0F)));
		this.addLayer(new TogesHumanoidArmorLayer<>(
				this,
				ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), TogesArmorModel::new),
				context.getEquipmentRenderer()));
		this.addLayer(new HumanItemInHandLayer<>(this));
		this.addLayer(new MuscleLightningstoneCubeWingEyeLayer<>(this));
	}

	@Override
	public TogesHumanoidRenderState createRenderState() {
		return new TogesHumanoidRenderState();
	}

	@Override
	public void extractRenderState(MuscleLightningstoneCubeWingEntity entity, TogesHumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		// 本渲染器继承 MobRenderer（为保留旧 CustomHeadLayer 的 2 倍头饰缩放）；手动补人形/武装状态，
		// 供 HumanoidArmorLayer、ItemInHandLayer 与 isPassenger 等使用。
		net.minecraft.client.renderer.entity.HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
		state.attackTick = entity.getAttackTick();
		state.armorScaleKind = 2;
		state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
		state.idle.copyFrom(entity.idleAnimationState);
		state.dance.copyFrom(entity.danceAnimationState);
		state.die.copyFrom(entity.dieAnimationState);
		state.combat.copyFrom(entity.combatAnimationState);
		state.attack.copyFrom(entity.attackAnimationState);
	}

	@Override
	protected float getFlipDegrees() {
		return 0.0f;
	}

	@Override
	public Identifier getTextureLocation(TogesHumanoidRenderState state) {
		String string = state.togeName;
		if ("筋肉红石怪联队".equals(string) || "Muscle Redstone Cube Wing".equals(string)) {
			return REDSTONE_LOCATION;
		}
		return LOCATION;
	}
}
