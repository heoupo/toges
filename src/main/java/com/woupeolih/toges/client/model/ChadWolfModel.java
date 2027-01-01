package com.woupeolih.toges.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1: {@code ColorableAgeableListModel<T extends Wolf>} 已删除（其 young/颜色等职责分别交给
 * RenderState / renderer），改为 {@code EntityModel<S extends WolfRenderState>}。
 * 旧 {@code prepareMobModel} 的坐姿/尾巴/甩水逻辑合并进 setupAnim，数据全部来自原版
 * {@link WolfRenderState}（isAngry/isSitting/tailAngle/headRollAngle/getBodyRollAngle）。
 */
public class ChadWolfModel<S extends WolfRenderState> extends EntityModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "chad_wolf"), "main");
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart real_head;
	private final ModelPart left_ear;
	private final ModelPart right_ear;
	private final ModelPart upper_body;
	private final ModelPart body;
	private final ModelPart right_hind_leg;
	private final ModelPart left_hind_leg;
	private final ModelPart right_front_leg;
	private final ModelPart left_front_leg;
	private final ModelPart tail;
	private final ModelPart real_tail;
	private static final int LEG_SIZE = 8;

	public ChadWolfModel(ModelPart root) {
		super(root);
		this.root = root;
		this.head = root.getChild("head");
		this.real_head = this.head.getChild("real_head");
		this.left_ear = this.real_head.getChild("left_ear");
		this.right_ear = this.real_head.getChild("right_ear");
		this.upper_body = root.getChild("upper_body");
		this.body = root.getChild("body");
		this.right_hind_leg = root.getChild("right_hind_leg");
		this.left_hind_leg = root.getChild("left_hind_leg");
		this.right_front_leg = root.getChild("right_front_leg");
		this.left_front_leg = root.getChild("left_front_leg");
		this.tail = root.getChild("tail");
		this.real_tail = this.tail.getChild("real_tail");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(-1.0F, 13.5F, -7.0F));

		PartDefinition real_head = head.addOrReplaceChild("real_head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(0, 28).addBox(-2.5F, 1.0F, -1.0F, 7.0F, 2.0F, 3.0F, new CubeDeformation(0.05F))
				.texOffs(0, 23).addBox(-1.5F, 1.7F, -1.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.05F))
				.texOffs(0, 10).addBox(-0.5F, -0.02F, -5.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition head_r1 = real_head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(0, 10).addBox(-1.5F, -1.5F, -2.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(1.0F, 0.98F, -2.8F, 0.2182F, 0.0F, 0.0F));

		PartDefinition left_ear = real_head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(16, 14).mirror().addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(3.0F, -4.0F, 0.5F, 0.6545F, 0.0F, 0.0F));

		PartDefinition right_ear = real_head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(16, 14).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -4.0F, 0.5F, 0.6545F, 0.0F, 0.0F));

		PartDefinition upper_body = partdefinition.addOrReplaceChild("upper_body", CubeListBuilder.create().texOffs(20, 0).addBox(-4.0F, -3.0F, -3.0F, 10.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 14.0F, -3.0F, 1.5708F, 0.0F, 0.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(17, 14).addBox(-3.0F, -3.0F, -2.5F, 6.0F, 6.0F, 9.0F, new CubeDeformation(0.2F)), PartPose.offset(0.0F, 13.5F, 2.5F));

		PartDefinition right_hind_leg = partdefinition.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 16.0F, 7.5F));

		PartDefinition left_hind_leg = partdefinition.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(0, 33).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.5F, 16.0F, 7.5F));

		PartDefinition right_front_leg = partdefinition.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 16.0F, -3.0F));

		PartDefinition left_front_leg = partdefinition.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(0, 33).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.5F, 16.0F, -3.0F));

		PartDefinition tail = partdefinition.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(-1.0F, 12.0F, 9.5F));

		PartDefinition real_tail = tail.addOrReplaceChild("real_tail", CubeListBuilder.create().texOffs(16, 33).addBox(-1.0F, -1.0F, -1.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	public void translateToHead(PoseStack poseStack) {
		this.root.translateAndRotate(poseStack);
		this.head.translateAndRotate(poseStack);
	}

	@Override
	public void setupAnim(S state) {
		super.setupAnim(state);
		float animationPos = state.walkAnimationPos;
		float animationSpeed = state.walkAnimationSpeed;
		if (state.isAngry) {
			this.tail.yRot = 0.0F;
		} else {
			this.tail.yRot = Mth.cos((double)(animationPos * 0.6662F)) * 1.4F * animationSpeed;
		}

		if (state.isSitting) {
			this.setSittingPose(state);
		} else {
			this.right_hind_leg.xRot = Mth.cos((double)(animationPos * 0.6662F)) * 1.4F * animationSpeed;
			this.left_hind_leg.xRot = Mth.cos((double)(animationPos * 0.6662F + (float)Math.PI)) * 1.4F * animationSpeed;
			this.right_front_leg.xRot = Mth.cos((double)(animationPos * 0.6662F + (float)Math.PI)) * 1.4F * animationSpeed;
			this.left_front_leg.xRot = Mth.cos((double)(animationPos * 0.6662F)) * 1.4F * animationSpeed;
		}

		this.shakeOffWater(state);
		this.head.xRot = state.xRot * ((float)Math.PI / 180F);
		this.head.yRot = state.yRot * ((float)Math.PI / 180F);
		this.tail.xRot = state.tailAngle;
	}
	protected void shakeOffWater(WolfRenderState state) {
		this.body.zRot = state.getBodyRollAngle(-0.16F);
	}

	protected void setSittingPose(WolfRenderState state) {
		float ageScale = state.ageScale;
		ModelPart var10000 = this.body;
		var10000.y += 4.0F * ageScale;
        var10000.z -= 2.0F * ageScale;
		this.body.xRot = (-(float)Math.PI / 4F);
		var10000 = this.tail;
		var10000.y += 9.0F * ageScale;
        var10000.z -= 2.0F * ageScale;
		var10000 = this.right_hind_leg;
		var10000.y += 6.7F * ageScale;
        var10000.z -= 5.0F * ageScale;
		this.right_hind_leg.xRot = ((float)Math.PI * 1.5F);
		var10000 = this.left_hind_leg;
		var10000.y += 6.7F * ageScale;
        var10000.z -= 5.0F * ageScale;
		this.left_hind_leg.xRot = ((float)Math.PI * 1.5F);
		this.right_front_leg.xRot = 5.811947F;
		var10000 = this.right_front_leg;
		var10000.x += 0.01F * ageScale;
        var10000.y += ageScale;
		this.left_front_leg.xRot = 5.811947F;
		var10000 = this.left_front_leg;
		var10000.x -= 0.01F * ageScale;
        var10000.y += ageScale;
	}
}
