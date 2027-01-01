package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.CowRenderState;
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
public class BabyAlphaCowModel<S extends CowRenderState> extends AlphaCowModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "baby_alpha_cow"), "main");

	public BabyAlphaCowModel(ModelPart root) {
		super(root);
	}


	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -4.569F, -4.8333F, 6.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
				.texOffs(12, 29).addBox(-2.0F, -1.569F, -5.8333F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 29).addBox(3.0F, -5.569F, -3.8333F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(18, 58).addBox(3.0F, -5.569F, 13.1667F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 47).addBox(3.0F, -5.569F, -2.8333F, 1.0F, 1.0F, 16.0F, new CubeDeformation(0.0F))
				.texOffs(22, 61).addBox(3.0F, -2.569F, 12.1667F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(4, 29).addBox(-4.0F, -5.569F, -3.8333F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(30, 36).addBox(-4.0F, -5.569F, -2.8333F, 1.0F, 1.0F, 16.0F, new CubeDeformation(0.0F))
				.texOffs(48, 47).addBox(-4.0F, -5.569F, 13.1667F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(52, 50).addBox(-4.0F, -2.569F, 12.1667F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.569F, -5.1667F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -7.0F, -1.0F, 8.0F, 6.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, 19.0F, -5.0F));

		PartDefinition right_front_leg = partdefinition.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(22, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 18.0F, -3.5F));

		PartDefinition left_front_leg = partdefinition.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(34, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 18.0F, -3.5F));

		PartDefinition right_hind_leg = partdefinition.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(22, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 18.0F, 3.5F));

		PartDefinition left_hind_leg = partdefinition.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(34, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 18.0F, 3.5F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}
}
