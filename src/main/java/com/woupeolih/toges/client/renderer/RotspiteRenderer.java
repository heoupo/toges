package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.model.BabyRotspiteModel;
import com.woupeolih.toges.client.model.RotspiteModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.RotspiteEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1 RenderPearl：
 * <ul>
 *   <li>渲染逻辑从 {@code render(entity, yaw, partial, PoseStack, MultiBufferSource, light)} 改为
 *       {@code createRenderState/extractRenderState/submit(state, PoseStack, SubmitNodeCollector, CameraRenderState)}。</li>
 *   <li>贴图切换、幼体模型切换、isShaking 都改从 {@link TogesHumanoidRenderState} 读取。</li>
 *   <li>旧的人形渲染器在 {@code HumanoidMobRenderer} 里不再自动加发光的层；26.4.1 的
 *       {@code HumanoidMobRenderer} 自带 CustomHeadLayer / WingsLayer / ItemInHandLayer，这里只额外加盔甲层。</li>
 * </ul>
 */
public class RotspiteRenderer extends HumanoidMobRenderer<RotspiteEntity, TogesHumanoidRenderState, RotspiteModel<TogesHumanoidRenderState>> {
	private static final Identifier ZOMBIE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/rotspite.png");
	private static final Identifier ZOMBIE_BABY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/rotspite_baby.png");

	public RotspiteRenderer(EntityRendererProvider.Context context) {
		// 26.4.1：HumanoidMobRenderer 经 AgeableMobRenderer 在 submit 里按 state.isBaby 自动切换 model/babyModel，
		// 所以把幼体模型直接交给父构造器（旧版是在 render 里手动 this.model = t.isBaby() ? baby : base）。
		super(context,
				new RotspiteModel<>(context.bakeLayer(RotspiteModel.LAYER_LOCATION)),
				new BabyRotspiteModel<>(context.bakeLayer(BabyRotspiteModel.LAYER_LOCATION)),
				0.5F);
		this.addLayer(new TogesHumanoidArmorLayer<>(
				this,
				net.minecraft.client.renderer.entity.ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), TogesArmorModel::new),
				context.getEquipmentRenderer()));
	}

	@Override
	public TogesHumanoidRenderState createRenderState() {
		return new TogesHumanoidRenderState();
	}

	@Override
	public void extractRenderState(RotspiteEntity entity, TogesHumanoidRenderState state, float partialTicks) {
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

	// 26.4.1: 不再覆盖 scale() 对幼体做 PoseStack 2x —— BabyRotspiteModel 本身就是原生比例，
	// AgeableMobRenderer 按 state.isBaby 切换 model/babyModel 即可（同 vanilla ZombieRenderer/BabyZombieModel）。

	@Override
	protected boolean isShaking(TogesHumanoidRenderState state) {
		return super.isShaking(state) || state.isUnderWaterConverting;
	}

	@Override
	public Identifier getTextureLocation(TogesHumanoidRenderState state) {
		return state.isBaby ? ZOMBIE_BABY_LOCATION : ZOMBIE_LOCATION;
	}
}
