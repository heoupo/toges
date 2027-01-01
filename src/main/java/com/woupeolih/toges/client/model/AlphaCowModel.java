package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * 26.4.1: {@code AlphaCowModel<T extends Entity> extends QuadrupedModel<T>} →
 * {@code AlphaCowModel<S extends CowRenderState> extends QuadrupedModel<S>}。
 * QuadrupedModel 旧版 7 参构造（含 legSize/offset）已删除，本模型的 createBodyLayer 自带完整几何，
 * 改为 {@code super(root)}；setupAnim 保持原来只驱动四条腿的行为（不调用 super 的头部朝向）。
 */
public class AlphaCowModel<S extends CowRenderState> extends QuadrupedModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "alpha_cow"), "main");
	public AlphaCowModel(ModelPart p_170515_) {
		super(p_170515_);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(68, 0).addBox(4.0F, -4.0F, -6.0F, 2.0F, 2.0F, 28.0F, new CubeDeformation(0.0F))
				.texOffs(108, 24).addBox(4.0F, 2.0F, 18.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(100, 50).addBox(4.0F, -2.0F, 20.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(68, 30).addBox(-6.0F, -4.0F, -6.0F, 2.0F, 2.0F, 28.0F, new CubeDeformation(0.0F))
				.texOffs(108, 54).addBox(-6.0F, 2.0F, 18.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(100, 20).addBox(-6.0F, -2.0F, 20.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(1, 33).addBox(-3.0F, 1.0F, -7.0F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, -8.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(18, 4).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, 1.5708F, 0.0F, 0.0F));

		PartDefinition right_hind_leg = partdefinition.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 12.0F, 7.0F));

		PartDefinition left_hind_leg = partdefinition.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(4.0F, 12.0F, 7.0F));

		PartDefinition right_front_leg = partdefinition.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 12.0F, -6.0F));

		PartDefinition left_front_leg = partdefinition.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -1.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(4.0F, 12.0F, -6.0F));

		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	@Override
	public void setupAnim(S state) {
		this.rightHindLeg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;
		this.leftHindLeg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float)Math.PI) * 1.4F * state.walkAnimationSpeed;
		this.rightFrontLeg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float)Math.PI) * 1.4F * state.walkAnimationSpeed;
		this.leftFrontLeg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;
		if (state.isBaby){
			this.head.xRot = state.xRot * ((float)Math.PI / 180F);
			this.head.yRot = state.yRot * ((float)Math.PI / 180F);
		}
	}

	public ModelPart getHead() {
		return this.head;
	}
}
