package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.model.BabySigmaPigModel;
import com.woupeolih.toges.client.model.SigmaPigModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import com.woupeolih.toges.entity.SigmaPigEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import com.woupeolih.toges.client.layer.TogesHumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * 26.4.1 RenderPearl：
 * <ul>
 *   <li>26.4 高版本幼体做法：成人 {@link SigmaPigModel} + 原生比例幼体 {@link BabySigmaPigModel}
 *       一起保存在本类；{@link #submit} 开头按 {@code state.isBaby} 切换 {@code this.model}
 *       （与 vanilla ZombieRenderer/BabyZombieModel 同一机制，无需 PoseStack 缩放；26.4 的
 *       AgeableMobRenderer 已弃用，这里保留它原来“选模型”的那一步）。</li>
 *   <li>旧 1.21.1 的 {@code SaddleLayer} 已移除；这里用内部 {@link SigmaPigSaddleLayer}（贴图
 *       {@code sigma_pig_saddle.png}）保留马鞍叠加层，仍只在 {@code EquipmentSlot.SADDLE} 非空时绘制。
 *       鞍贴图只按成年 64x64 UV 布局绘制，和 vanilla 26.4 {@code PigRenderer} 给鞍层传
 *       {@code babyModel = null} 一样，<b>幼体不绘制鞍</b>（否则 UV 对不上会画出乱码）。</li>
 *   <li>发光重影：旧 {@code render()} 里在 {@code isTogeGlow()} 时做 3 次随机位移叠画，改到
 *       {@link #submit} 用 {@code state.togeGlow} + 确定性伪随机实现。</li>
 * </ul>
 */
public class SigmaPigRenderer extends MobRenderer<SigmaPigEntity, SigmaPigRenderer.SigmaPigRenderState, SigmaPigModel<SigmaPigRenderer.SigmaPigRenderState>> {
	private static final Identifier PIG_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/sigma_pig.png");
	private static final Identifier PIG_BABY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/sigma_pig_baby.png");
	private static final Identifier SADDLE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/sigma_pig_saddle.png");
	private final SigmaPigModel<SigmaPigRenderState> adultModel;
	private final SigmaPigModel<SigmaPigRenderState> babyModel;

	public SigmaPigRenderer(EntityRendererProvider.Context context) {
		super(context,
				new SigmaPigModel<>(context.bakeLayer(SigmaPigModel.LAYER_LOCATION)),
				0.7F);
		this.adultModel = this.model;
		this.babyModel = new BabySigmaPigModel<>(context.bakeLayer(BabySigmaPigModel.LAYER_LOCATION));
		this.addLayer(new SigmaPigSaddleLayer(this, SADDLE_LOCATION));
		this.addLayer(new TogesHumanoidArmorLayer<>(
				this,
				ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), TogesArmorModel::new),
				context.getEquipmentRenderer()));
		this.addLayer(new ItemInHandLayer<>(this));
	}

	@Override
	public SigmaPigRenderState createRenderState() {
		return new SigmaPigRenderState();
	}

	@Override
	public void extractRenderState(SigmaPigEntity entity, SigmaPigRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		// 本渲染器继承的是 MobRenderer（不是 HumanoidMobRenderer，没有它的自动抽取）；手动补上人形/武装状态，
		// 否则 HumanoidArmorLayer 和 ItemInHandLayer 的装备/手持物品栈都是空的。
		net.minecraft.client.renderer.entity.HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
		state.togeGlow = entity.isTogeGlow();
		state.isAggressive = entity.isAggressive();
		state.isLeftHanded = entity.isLeftHanded();
		state.armorScaleKind = 1;
		state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
		state.saddle = entity.getItemBySlot(EquipmentSlot.SADDLE).copy();
	}

	@Override
	public void submit(SigmaPigRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		// 26.4: AgeableMobRenderer 已弃用；原实现只在 submit 时按 state.isBaby 选 adult/baby 模型。
		this.model = state.isBaby ? this.babyModel : this.adultModel;
		int spellLevel = 3;
		if (state.togeGlow) {
			for (int i = 0; i < spellLevel; ++i) {
				poseStack.pushPose();
				poseStack.translate(
						spellLevel * 0.015f * (TogeRenderer.jitter(state.ageInTicks, i * 3 + 20) - 0.5f),
						spellLevel * 0.015f * (TogeRenderer.jitter(state.ageInTicks, i * 3 + 21) - 0.5f),
						spellLevel * 0.015f * (TogeRenderer.jitter(state.ageInTicks, i * 3 + 22) - 0.5f)
				);
				// 上面的 model 选择已按 state.isBaby 选好 adult/baby 模型，super.submit 直接交给 MobRenderer。
				super.submit(state, poseStack, submitNodeCollector, camera);
				poseStack.popPose();
			}
		}
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	@Override
	public Identifier getTextureLocation(SigmaPigRenderState state) {
		return state.isBaby ? PIG_BABY_LOCATION : PIG_LOCATION;
	}

	/** 26.4.1 {@link TogesHumanoidRenderState} 的扩展：保存鞍物品以及旧 {@code SaddleLayer} 需要的状态。 */
	public static class SigmaPigRenderState extends TogesHumanoidRenderState {
		public ItemStack saddle = ItemStack.EMPTY;
	}

	/**
	 * 26.4.1: 原版 {@code SaddleLayer} 已删除（鞍改为 equipment asset 渲染），这里保留旧的外观：
	 * 用父渲染器当前的（成年）{@link SigmaPigModel} 以 {@code sigma_pig_saddle.png} 再绘制一遍。
	 * <p>
	 * 幼体不绘制：{@code sigma_pig_saddle.png} 的像素只落在成年身体的 64x64 UV 区域里，套到
	 * {@link BabySigmaPigModel} 上 UV 对不上；vanilla 26.4 的 {@code PigRenderer} 给鞍层传
	 * {@code babyModel = null}（即幼体无鞍）也是同样处理。
	 */
	private static final class SigmaPigSaddleLayer extends RenderLayer<SigmaPigRenderState, SigmaPigModel<SigmaPigRenderState>> {
		private final Identifier texture;

		private SigmaPigSaddleLayer(RenderLayerParent<SigmaPigRenderState, SigmaPigModel<SigmaPigRenderState>> parent, Identifier texture) {
			super(parent);
			this.texture = texture;
		}

		@Override
		public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, SigmaPigRenderState state, float yRot, float xRot) {
			if (state.saddle.isEmpty() || state.isBaby) {
				return;
			}
			// 用父渲染器当前的模型（成年 SigmaPigModel），即旧版自建 adult model 的等价物。
			submitNodeCollector.submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityCutout(this.texture), lightCoords,
					OverlayTexture.NO_OVERLAY, -1, null, 0);
		}
	}
}
