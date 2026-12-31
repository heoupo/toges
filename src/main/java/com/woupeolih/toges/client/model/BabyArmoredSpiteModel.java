package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;

/**
 * 26.4.1: 原生比例的幼年武装烂恶意模型，几何由 {@code baby_armor_spite.bbmodel} 直接转换。
 * <ul>
 *   <li>Blockbench modded_entity 坐标：x 取反、y = 24 - bbY、z 不变；旋转取 (-rx, -ry, +rz)。</li>
 *   <li>头部 6x6x2（外层装甲 6x6x6 inflate 0.25）、躯干 6x6x2（+ 0.25 装甲层与两块 2x2x1 护甲片）、
 *       四肢 2x6x2；总高 18（成人 24），即 vanilla {@code BabyZombieModel} 式的原生幼体比例。</li>
 *   <li>不再使用旧版半尺寸模型 + {@code PoseStack.scale(2,2,2)} / {@code root/head} 手动放大的折中方案。</li>
 * </ul>
 * 继承 {@link ArmoredSpiteModel}，直接复用其头部朝向、行走/攻击/骑乘动画（parts 名称一致）。
 * 切换由 {@code HumanoidMobRenderer/AgeableMobRenderer} 按 {@code state.isBaby} 完成。
 */
public class BabyArmoredSpiteModel<S extends TogesHumanoidRenderState> extends ArmoredSpiteModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "baby_armored_spite"), "main");

	public BabyArmoredSpiteModel(ModelPart root) {
		super(root);
	}

	/** 头盔/头颅等 CustomHeadLayer 的附加物随幼体头部一起缩小（vanilla BabyZombieModel 同为 0.75）。 */
	@Override
	public float getCustomHeadLayerScale() {
		return 0.75F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		partdefinition.addOrReplaceChild("ear", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("cloak", CubeListBuilder.create(), PartPose.ZERO);

		partdefinition.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("left_sleeve", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("right_sleeve", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("jacket", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("left_pants", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("right_pants", CubeListBuilder.create(), PartPose.ZERO);

		// head: bb origin (0,0,0) -> PartPose (0,24,0)；内层头 6x6x2 + 外层装甲头 6x6x6 (inflate 0.25)
		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 16).addBox(-3.0F, -6.0F, -3.0F, 6, 6, 6, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 24.0F, 0.0F));
		// 26.4.1: HumanoidModel 构造需要 head 的 "hat" 子节点（root 的 hat 保留给旧覆盖层）。
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

		PartDefinition head_main = head.addOrReplaceChild("head_main", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -6.0F, -1.0F, 6, 6, 2), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition head_other = head.addOrReplaceChild("head_other", CubeListBuilder.create().texOffs(16, 0).addBox(-3.0F, -6.0F, -1.0F, 6, 6, 2, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		// body: bb origin (0,12,0) rot (-180,0,0)
		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(8, 8).addBox(-3.0F, -6.0F, -1.0F, 6, 6, 2).texOffs(0, 28).addBox(-3.0F, -6.0F, -1.0F, 6, 6, 2, new CubeDeformation(0.25F)).texOffs(16, 28).addBox(-3.0F, -5.0F, -2.0F, 2, 2, 1).texOffs(16, 28).addBox(1.0F, -5.0F, -2.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 3.1416F, 0.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 8).mirror().addBox(0.0F, -1.0F, -1.0F, 2, 6, 2).mirror(false).texOffs(24, 16).mirror().addBox(0.0F, -1.0F, -1.5F, 2, 2, 3, new CubeDeformation(0.25F)).mirror(false), PartPose.offsetAndRotation(3.0F, 17.0F, 0.0F, 3.1416F, 0.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 8).addBox(-2.0F, -1.0F, -1.0F, 2, 6, 2).texOffs(24, 16).addBox(-2.0F, -1.0F, -1.5F, 2, 2, 3, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-3.0F, 17.0F, 0.0F, 3.1416F, 0.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 8).mirror().addBox(-1.0F, 0.0F, -1.0F, 2, 6, 2).mirror(false), PartPose.offset(4.0F, 18.0F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 8).addBox(-1.0F, 0.0F, -1.0F, 2, 6, 2), PartPose.offset(-4.0F, 18.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
