package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.layer.HumanItemInHandLayer;
import com.woupeolih.toges.client.layer.ShieldLayer;
import com.woupeolih.toges.client.model.ChuckleVanguardModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.ChuckleVanguardEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

public class ChuckleVanguardRenderer extends HumanoidMobRenderer<ChuckleVanguardEntity, TogesHumanoidRenderState, ChuckleVanguardModel<TogesHumanoidRenderState>> {
	private static final Identifier SKELETON_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chuckle_vanguard.png");
	private static final Identifier SHIELD_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/chuckle_vanguard_shield.png");

	public ChuckleVanguardRenderer(EntityRendererProvider.Context context) {
		super(context, new ChuckleVanguardModel<>(context.bakeLayer(ChuckleVanguardModel.LAYER_LOCATION)), 0.5F);
		// 26.4.1 HumanoidMobRenderer 自带 CustomHeadLayer / WingsLayer / ItemInHandLayer，旧的自定义手持层/头颅层不再重复添加。
		this.addLayer(new ShieldLayer(this, context.getModelSet(), SHIELD_LOCATION));
		this.addLayer(new TogesHumanoidArmorLayer<>(
				this,
				ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), TogesArmorModel::new),
				context.getEquipmentRenderer()));
		// Use the 1.21.1 Toges hand offset instead of 26.4 vanilla ItemInHandLayer's offset.
		this.layers.removeIf(layer -> layer instanceof ItemInHandLayer<?, ?>);
		this.addLayer(new HumanItemInHandLayer<>(this));
	}

	@Override
	public TogesHumanoidRenderState createRenderState() {
		return new TogesHumanoidRenderState();
	}

	@Override
	public void extractRenderState(ChuckleVanguardEntity entity, TogesHumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isNormal = entity.isNormal();
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
		state.isShield = entity.isShield();
		state.attackTick = entity.getAttackTick();
		state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
		state.idle.copyFrom(entity.idleAnimationState);
		state.start.copyFrom(entity.startAnimationState);
		state.attack.copyFrom(entity.attackAnimationState);
		state.idleBowLeft.copyFrom(entity.idleBowLeftAnimationState);
		state.idleBowRight.copyFrom(entity.idleBowRightAnimationState);
	}

	@Override
	public Identifier getTextureLocation(TogesHumanoidRenderState state) {
		return SKELETON_LOCATION;
	}
}
