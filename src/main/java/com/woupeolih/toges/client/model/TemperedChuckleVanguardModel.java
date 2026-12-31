package com.woupeolih.toges.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.animation.ChuckleSkullAnimation;
import com.woupeolih.toges.client.animation.TogeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1: 泛型改为 {@link TogesHumanoidRenderState}；动画状态/攻击性/左右手从 state 读取。
 */
public class TemperedChuckleVanguardModel<S extends TogesHumanoidRenderState> extends AnimHumanoidModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "tempered_chuckle_vanguard"), "main");
	private final ModelPart head;
	private final ModelPart left_arm;
	public final ModelPart left_shield;
	private final ModelPart left_weapon;
	private final ModelPart right_arm;
	public final ModelPart right_shield;
	private final ModelPart right_weapon;
	public TemperedChuckleVanguardModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.left_arm = root.getChild("left_arm");
		this.left_shield = this.left_arm.getChild("left_shield");
		this.left_weapon = this.left_arm.getChild("left_weapon");
		this.right_arm = root.getChild("right_arm");
		this.right_shield = this.right_arm.getChild("right_shield");
		this.right_weapon = this.right_arm.getChild("right_weapon");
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

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		// 26.4.1: HumanoidModel 构造需要 head 的 "hat" 子节点（root 的 hat 仍保留给旧覆盖层）。
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

		PartDefinition head_main = head.addOrReplaceChild("head_main", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.05F))
				.texOffs(64, 0).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(64, 0).addBox(-1.0F, -12.0F, -6.0F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, -4.0F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition jaw = head_main.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, -4.0F, 4.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(8, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(64, 18).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, 2.0F, 0.0F));

		PartDefinition left_shield = left_arm.addOrReplaceChild("left_shield", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 10.5F, -0.25F, 1.5708F, 0.0F, 0.0F));

		PartDefinition left_weapon = left_arm.addOrReplaceChild("left_weapon", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition right_shield = right_arm.addOrReplaceChild("right_shield", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 10.5F, -0.25F, 1.5708F, 0.0F, 0.0F));

		PartDefinition right_weapon = right_arm.addOrReplaceChild("right_weapon", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.1F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(104, 0).addBox(-2.0F, -2.0F, -3.1F, 5.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 12.0F, 0.1F, 0.0F, -1.5708F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.1F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(104, 14).addBox(-2.0F, -2.0F, -3.1F, 5.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 12.0F, 0.1F, 0.0F, 1.5708F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 32);
	}

	@Override
	public void setupAnim(S state) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.animateHeadLookTarget(state);
		if (state.isAggressive) {
			this.animateWalk(ChuckleSkullAnimation.RUN, state.walkAnimationPos, state.walkAnimationSpeed, 2.0f, 2.0f);
		}
		else {
			this.animateWalk(ChuckleSkullAnimation.WALK, state.walkAnimationPos, state.walkAnimationSpeed, 2.0f, 2.0f);
		}
		this.animate(state.idleBowLeft, ChuckleSkullAnimation.IDLE_BOW_LEFT, state.ageInTicks);
		this.animate(state.idleBowRight, ChuckleSkullAnimation.IDLE_BOW_RIGHT, state.ageInTicks);
		this.animate(state.idle, TogeAnimation.IDLE, state.ageInTicks);
		if (state.isLeftHanded) {
			this.animate(state.idle, ChuckleSkullAnimation.LEFT_SHIELD, state.ageInTicks);
		} else {
			this.animate(state.idle, ChuckleSkullAnimation.RIGHT_SHIELD, state.ageInTicks);
		}
		if (state.isNormal) {
			this.animate(state.idle, ChuckleSkullAnimation.NORMALBASE, state.ageInTicks);
		}
		else {
			this.animate(state.start, ChuckleSkullAnimation.START, state.ageInTicks);
		}
		if (state.isLeftHanded) {
			this.animate(state.attack, ChuckleSkullAnimation.LEFT_ATTACK, state.ageInTicks);
		} else {
			this.animate(state.attack, ChuckleSkullAnimation.RIGHT_ATTACK, state.ageInTicks);
		}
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
		this.head.xRot = state.xRot * ((float) Math.PI / 180F);
		this.head.yRot = state.yRot * ((float) Math.PI / 180F);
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
