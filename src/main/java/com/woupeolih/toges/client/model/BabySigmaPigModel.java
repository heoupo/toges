package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;

/**
 * 26.4.1: 原生比例的幼年西格玛猪模型，几何由 {@code baby_sigma_pig.bbmodel} 直接转换（64x64 贴图）。
 * <ul>
 *   <li>Blockbench modded_entity 坐标：x 取反、y = 24 - bbY、z 不变；组旋转 (rx,ry,rz) 映射为 Java
 *       (-rx, -ry, +rz)，与成年 {@link SigmaPigModel} 的转换规则一致（头部/躯干 -90 绕 X 变为 +PI/2）。</li>
 *   <li>头 7x6x6（inflate 0.01）、躯干 7x9x6、四条腿 2x5x2；总高 16（成年 24），原生幼体比例。</li>
 *   <li>鼻子、左右耳是带自身旋转的子网格，按 Blockbench 的 cube origin 拆成 {@code nose_r1} /
 *       {@code right_ear_r1} / {@code left_ear_r1}（与成年模型同样的写法）。</li>
 * </ul>
 * 继承 {@link SigmaPigModel}，直接复用其头部朝向（+PI/2 基础俯仰）与四足步态动画（parts 名称一致），
 * 不再使用 PoseStack.scale 之类的缩放折中。切换由 {@code AgeableMobRenderer} 按 {@code state.isBaby} 完成。
 */
public class BabySigmaPigModel<S extends TogesHumanoidRenderState> extends SigmaPigModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "baby_sigma_pig"), "main");

	public BabySigmaPigModel(ModelPart root) {
		super(root);
	}

	/** 头颅/头盔等 CustomHeadLayer 的附加物随幼体头部一起缩小（幼体头 7x6x6 vs 成年 8x8x8）。 */
	@Override
	public float getCustomHeadLayerScale() {
		return 0.75F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		// HumanoidModel/AnimHumanoidModel 约定的空占位部件（与成年 SigmaPigModel 一致）。
		partdefinition.addOrReplaceChild("ear", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("cloak", CubeListBuilder.create(), PartPose.ZERO);

		partdefinition.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("left_sleeve", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("right_sleeve", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("jacket", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("left_pants", CubeListBuilder.create(), PartPose.ZERO);
		partdefinition.addOrReplaceChild("right_pants", CubeListBuilder.create(), PartPose.ZERO);

		// body: bb origin (0,8,-4) rot (-90,0,0)，cube (-3.5,-1,-7)..(3.5,8,-1)，uv (26,0)
		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(26, 0).addBox(-3.5F, 0.0F, -3.0F, 7, 9, 6), PartPose.offsetAndRotation(0.0F, 16.0F, -4.0F, 1.5708F, 0.0F, 0.0F));

		// head: bb origin (0,14,-6) rot (-90,0,0)，cube (-3.5,10,-13)..(3.5,16,-7)，uv (0,0)，inflate 0.01
		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -2.0F, -7.0F, 7, 6, 6, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 10.0F, -6.0F, 1.5708F, 0.0F, 0.0F));
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

		// nose: bb group origin (0,20,-7)；cube origin (0,16.5,-11)，rot (90,0,0)，uv (8,12)
		PartDefinition nose = head.addOrReplaceChild("nose", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, -1.0F));
		PartDefinition nose_r1 = nose.addOrReplaceChild("nose_r1", CubeListBuilder.create().texOffs(8, 12).addBox(-1.5F, -1.0F, -0.5F, 3, 2, 1), PartPose.offsetAndRotation(0.0F, 3.5F, -4.0F, -1.5708F, 0.0F, 0.0F));

		// right_ear: bb group origin (4.5,19,-2)；cube origin (4,13,-7.5)，rot (90,-10,0)，uv (12,12)
		PartDefinition right_ear = head.addOrReplaceChild("right_ear", CubeListBuilder.create(), PartPose.offset(-4.5F, -5.0F, 4.0F));
		PartDefinition right_ear_r1 = right_ear.addOrReplaceChild("right_ear_r1", CubeListBuilder.create().texOffs(12, 12).addBox(-0.5F, -0.5F, -2.0F, 1, 8, 4), PartPose.offsetAndRotation(0.5F, 6.0F, -5.5F, -1.5708F, 0.1745F, 0.0F));

		// left_ear: bb group origin (-4.5,19,-2)；cube origin (-4,13,-7.5)，rot (90,10,0)，uv (12,12) 镜像
		PartDefinition left_ear = head.addOrReplaceChild("left_ear", CubeListBuilder.create(), PartPose.offset(4.5F, -5.0F, 4.0F));
		PartDefinition left_ear_r1 = left_ear.addOrReplaceChild("left_ear_r1", CubeListBuilder.create().texOffs(12, 12).mirror().addBox(-0.5F, -0.5F, -2.0F, 1, 8, 4).mirror(false), PartPose.offsetAndRotation(-0.5F, 6.0F, -5.5F, -1.5708F, -0.1745F, 0.0F));

		// 四条腿：bb 的 *hind_leg / *front_leg 对应 Java 的 leg（后）/ arm（前），与成年 SigmaPigModel 命名一致。
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2), PartPose.offset(-2.5F, 19.0F, 4.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2).mirror(false), PartPose.offset(2.5F, 19.0F, 4.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2), PartPose.offset(-2.5F, 19.0F, -3.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-1.0F, 0.0F, -1.0F, 2, 5, 2).mirror(false), PartPose.offset(2.5F, 19.0F, -3.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
