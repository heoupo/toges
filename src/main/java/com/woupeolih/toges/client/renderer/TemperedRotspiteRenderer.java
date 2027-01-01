package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.model.TemperedBabyRotspiteModel;
import com.woupeolih.toges.client.model.TemperedRotspiteModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.summoned.TemperedRotspiteEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

public class TemperedRotspiteRenderer extends HumanoidMobRenderer<TemperedRotspiteEntity, TogesHumanoidRenderState, TemperedRotspiteModel<TogesHumanoidRenderState>> {
	private static final Identifier ZOMBIE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_rotspite.png");
	private static final Identifier ZOMBIE_BABY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_rotspite_baby.png");

	public TemperedRotspiteRenderer(EntityRendererProvider.Context context) {
		// 26.4.1：幼体模型交给 HumanoidMobRenderer/AgeableMobRenderer，按 state.isBaby 自动切换。
		super(context,
				new TemperedRotspiteModel<>(context.bakeLayer(TemperedRotspiteModel.LAYER_LOCATION)),
				new TemperedBabyRotspiteModel<>(context.bakeLayer(TemperedBabyRotspiteModel.LAYER_LOCATION)),
				0.5F);
		this.addLayer(new TogesHumanoidArmorLayer<>(
				this,
				ArmorModelSet.bake(ModelLayers.ZOMBIE_ARMOR, context.getModelSet(), TogesArmorModel::new),
				ArmorModelSet.bake(ModelLayers.ZOMBIE_BABY_ARMOR, context.getModelSet(), TogesArmorModel::new),
				context.getEquipmentRenderer()));
	}

	@Override
	public TogesHumanoidRenderState createRenderState() {
		return new TogesHumanoidRenderState();
	}

	@Override
	public void extractRenderState(TemperedRotspiteEntity entity, TogesHumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isNormal = entity.isNormal();
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
		state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
		state.idle.copyFrom(entity.idleAnimationState);
		state.start.copyFrom(entity.startAnimationState);
		state.attack.copyFrom(entity.attackAnimationState);
	}

	// 26.4.1: 不再覆盖 scale() 对幼体做 PoseStack 2x —— TemperedBabyRotspiteModel 已是原生比例，
	// 由 AgeableMobRenderer 按 state.isBaby 切换即可。

	@Override
	public Identifier getTextureLocation(TogesHumanoidRenderState state) {
		return state.isBaby ? ZOMBIE_BABY_LOCATION : ZOMBIE_LOCATION;
	}
}
