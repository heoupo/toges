package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.model.TemperedArmoredSpiteModel;
import com.woupeolih.toges.client.model.TemperedBabyArmoredSpiteModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.summoned.TemperedArmoredSpiteEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.resources.Identifier;

/**
 * 26.4.1: 历战武装烂恶意渲染器。幼体改用原生比例 {@link TemperedBabyArmoredSpiteModel}，
 * 与成年模型一起交给 {@code HumanoidMobRenderer/AgeableMobRenderer} 按 {@code state.isBaby} 自动切换；
 * 贴图同步切到 {@code tempered/tempered_armored_spite_baby.png}，不再做任何缩放折中。
 */
public class TemperedArmoredSpiteRenderer extends HumanoidMobRenderer<TemperedArmoredSpiteEntity, TogesHumanoidRenderState, TemperedArmoredSpiteModel<TogesHumanoidRenderState>> {
	private static final Identifier ZOMBIE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_armored_spite.png");
	private static final Identifier ZOMBIE_BABY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_armored_spite_baby.png");

	public TemperedArmoredSpiteRenderer(EntityRendererProvider.Context context) {
		super(context,
				new TemperedArmoredSpiteModel<>(context.bakeLayer(TemperedArmoredSpiteModel.LAYER_LOCATION)),
				new TemperedBabyArmoredSpiteModel<>(context.bakeLayer(TemperedBabyArmoredSpiteModel.LAYER_LOCATION)),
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
	public void extractRenderState(TemperedArmoredSpiteEntity entity, TogesHumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isNormal = entity.isNormal();
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
		state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
		state.idle.copyFrom(entity.idleAnimationState);
		state.start.copyFrom(entity.startAnimationState);
		state.attack.copyFrom(entity.attackAnimationState);
	}

	@Override
	public Identifier getTextureLocation(TogesHumanoidRenderState state) {
		return state.isBaby ? ZOMBIE_BABY_LOCATION : ZOMBIE_LOCATION;
	}
}
