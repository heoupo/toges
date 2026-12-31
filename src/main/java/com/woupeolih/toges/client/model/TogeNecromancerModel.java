package com.woupeolih.toges.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.animation.TogeAnimation;
import com.woupeolih.toges.client.animation.TogeNecromancerAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;

/**
 * 26.4.1: 泛型参数由实体改为 {@link TogesHumanoidRenderState}；动画状态从 state 读取，
 * translateToHand 采用新的 {@code (HumanoidRenderState, HumanoidArm, PoseStack)} 签名。
 */
public class TogeNecromancerModel<S extends TogesHumanoidRenderState> extends AnimHumanoidModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "toge_necromancer"), "main");
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart headwear;
	private final ModelPart body;
	private final ModelPart front;
	private final ModelPart cape;
	private final ModelPart right_shoulder_pad;
	private final ModelPart left_shoulder_pad;
	private final ModelPart left_arm;
	private final ModelPart right_arm;
	private final ModelPart right_weapon;
	private final ModelPart left_leg;
	private final ModelPart left_weapon;
	private final ModelPart right_leg;

	public TogeNecromancerModel(ModelPart root) {
		super(root);
		this.root = root;
		this.head = root.getChild("head");
		this.headwear = this.head.getChild("headwear");
		this.body = root.getChild("body");
		this.front = this.body.getChild("front");
		this.cape = this.body.getChild("cape");
		this.right_shoulder_pad = this.cape.getChild("right_shoulder_pad");
		this.left_shoulder_pad = this.cape.getChild("left_shoulder_pad");
		this.left_arm = root.getChild("left_arm");
		this.right_arm = root.getChild("right_arm");
		this.right_weapon = this.right_arm.getChild("right_weapon");
		this.left_leg = root.getChild("left_leg");
		this.left_weapon = this.left_leg.getChild("left_weapon");
		this.right_leg = root.getChild("right_leg");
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

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(64, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		// 26.4.1: HumanoidModel 构造需要 head 的 "hat" 子节点（root 的 hat 仍保留给旧覆盖层）。
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

		PartDefinition headwear = head.addOrReplaceChild("headwear", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F))
				.texOffs(96, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.75F))
				.texOffs(0, 65).addBox(-5.0F, -9.0F, -4.0F, 10.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(80, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition front = body.addOrReplaceChild("front", CubeListBuilder.create().texOffs(124, 20).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, -2.0F));

		PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(36, 67).addBox(-8.0F, -0.6667F, -1.3333F, 16.0F, 23.0F, 4.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, 0.6667F, 0.3333F));

		PartDefinition right_shoulder_pad = cape.addOrReplaceChild("right_shoulder_pad", CubeListBuilder.create().texOffs(76, 65).addBox(-15.5F, -2.5F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.3F)), PartPose.offset(6.5F, -0.1667F, 0.6667F));

		PartDefinition left_shoulder_pad = cape.addOrReplaceChild("left_shoulder_pad", CubeListBuilder.create().texOffs(76, 76).addBox(-2.5F, -3.5F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.3F)), PartPose.offset(6.5F, 0.8333F, 0.6667F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(96, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(5.0F, 2.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(104, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition right_weapon = right_arm.addOrReplaceChild("right_weapon", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(80, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(1.9F, 12.0F, 0.1F));

		PartDefinition left_weapon = left_leg.addOrReplaceChild("left_weapon", CubeListBuilder.create(), PartPose.offset(4.1F, -2.0F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(64, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-1.9F, 12.0F, 0.1F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(S state) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.animateHeadLookTarget(state);
		this.animate(state.idle, TogeNecromancerAnimation.IDLE, state.ageInTicks);
		if (state.isAggressive) {
			this.animateWalk(TogeNecromancerAnimation.RUN, state.walkAnimationPos, state.walkAnimationSpeed, 2.0f, 2.0f);
		}
		else {
			this.animateWalk(TogeNecromancerAnimation.WALK, state.walkAnimationPos, state.walkAnimationSpeed, 2.0f, 2.0f);
		}
		this.animate(state.shoot, TogeNecromancerAnimation.SHOOT, state.ageInTicks);
		this.animate(state.summon, TogeNecromancerAnimation.SUMMON, state.ageInTicks);
		this.animate(state.dead, TogeAnimation.DEAD, state.ageInTicks);
		this.animate(state.start, TogeAnimation.START, state.ageInTicks);
		copyPose(this.head, this.hat);
		copyPose(this.body, this.jacket);
		copyPose(this.left_arm, this.left_sleeve);
		copyPose(this.right_arm, this.right_sleeve);
		copyPose(this.left_leg, this.left_pants);
		copyPose(this.right_leg, this.right_pants);
		//骑乘
		if (state.isPassenger) {
			this.rightLeg.xRot = -1.4137167F;
			this.rightLeg.yRot = ((float)Math.PI / 10F);
			this.rightLeg.zRot = 0.07853982F;
			this.leftLeg.xRot = -1.4137167F;
			this.leftLeg.yRot = (-(float)Math.PI / 10F);
			this.leftLeg.zRot = -0.07853982F;
		}
	}

	private void animateHeadLookTarget(S state) {
		this.head.xRot = state.xRot * ((float)Math.PI / 180F);
		this.head.yRot = state.yRot * ((float)Math.PI / 180F);
	}

	@Override
	public void translateToHand(HumanoidRenderState state, HumanoidArm humanoidArm, PoseStack poseStack) {
		this.getArm(humanoidArm).translateAndRotate(poseStack);
		this.getWeapon(humanoidArm).translateAndRotate(poseStack);
	}

	@Override
	public ModelPart getArm(HumanoidArm humanoidArm) {
		if (humanoidArm == HumanoidArm.LEFT) {
			return this.left_arm;
		}
		return this.right_arm;
	}

	protected ModelPart getWeapon(HumanoidArm humanoidArm) {
		if (humanoidArm == HumanoidArm.LEFT) {
			return this.left_weapon;
		}
		return this.right_weapon;
	}
}
