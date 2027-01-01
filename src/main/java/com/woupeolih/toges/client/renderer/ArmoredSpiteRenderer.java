package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.model.ArmoredSpiteModel;
import com.woupeolih.toges.client.model.BabyArmoredSpiteModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.ArmoredSpiteEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.resources.Identifier;

/**
 * 26.4.1: 武装烂恶意渲染器。幼体改用原生比例 {@link BabyArmoredSpiteModel}，通过
 * {@code HumanoidMobRenderer -> AgeableMobRenderer} 的 adultModel/babyModel 参数交给父类，
 * 由 {@code state.isBaby} 自动切换模型（贴图同步切到 {@code armored_spite_baby.png}）；
 * 不再做任何 PoseStack/root/head 缩放。
 */
public class ArmoredSpiteRenderer extends HumanoidMobRenderer<ArmoredSpiteEntity, TogesHumanoidRenderState, ArmoredSpiteModel<TogesHumanoidRenderState>> {
	private static final Identifier ZOMBIE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/armored_spite.png");
	private static final Identifier ZOMBIE_BABY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/armored_spite_baby.png");

	public ArmoredSpiteRenderer(EntityRendererProvider.Context context) {
		super(context,
				new ArmoredSpiteModel<>(context.bakeLayer(ArmoredSpiteModel.LAYER_LOCATION)),
				new BabyArmoredSpiteModel<>(context.bakeLayer(BabyArmoredSpiteModel.LAYER_LOCATION)),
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
	public void extractRenderState(ArmoredSpiteEntity entity, TogesHumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isNormal = entity.isNormal();
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
		state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
		state.isUnderWaterConverting = entity.isUnderWaterConverting();
		state.idle.copyFrom(entity.idleAnimationState);
		state.start.copyFrom(entity.startAnimationState);
		state.attack.copyFrom(entity.attackAnimationState);
	}

	@Override
	protected boolean isShaking(TogesHumanoidRenderState state) {
		return super.isShaking(state) || state.isUnderWaterConverting;
	}

	@Override
	public Identifier getTextureLocation(TogesHumanoidRenderState state) {
		return state.isBaby ? ZOMBIE_BABY_LOCATION : ZOMBIE_LOCATION;
	}
}
