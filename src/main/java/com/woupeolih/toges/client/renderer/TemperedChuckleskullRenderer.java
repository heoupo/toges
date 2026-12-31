package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.model.TemperedChuckleskullModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.summoned.TemperedChuckleskullEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

public class TemperedChuckleskullRenderer extends HumanoidMobRenderer<TemperedChuckleskullEntity, TogesHumanoidRenderState, TemperedChuckleskullModel<TogesHumanoidRenderState>> {
	private static final Identifier SKELETON_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_chuckleskull.png");

	public TemperedChuckleskullRenderer(EntityRendererProvider.Context context) {
		super(context, new TemperedChuckleskullModel<>(context.bakeLayer(TemperedChuckleskullModel.LAYER_LOCATION)), 0.5F);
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
	public void extractRenderState(TemperedChuckleskullEntity entity, TogesHumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isNormal = entity.isNormal();
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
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
