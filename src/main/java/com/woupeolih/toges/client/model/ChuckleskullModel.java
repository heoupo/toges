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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1: 泛型改为 {@link TogesHumanoidRenderState}；去掉 prepareMobModel（26.4.1 无此钩子），
 * setupAnim 全部从 state 读取（isNormal/isAggressive/isLeftHanded/useItemHand/主副手物品/各 AnimationState）。
 */
public class ChuckleskullModel<S extends TogesHumanoidRenderState> extends AnimHumanoidModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "chuckleskull"), "main");
	private final ModelPart head;
	private final ModelPart head_main;
	public ChuckleskullModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.head_main = head.getChild("head_main");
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

		PartDefinition head_r1 = head.addOrReplaceChild("head_main", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition headwear = partdefinition.addOrReplaceChild("headwear", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, 2.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition right_arm_r1 = right_arm.addOrReplaceChild("right_arm_r1", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, 12.0F, 0.1F, 0.0F, 1.5708F, 0.0F));

		PartDefinition left_leg_r1 = left_leg.addOrReplaceChild("left_leg_r1", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, -6.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 6.0F, -0.1F, 0.0F, -1.5708F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, 12.0F, 0.1F, 0.0F, -1.5708F, 0.0F));

		PartDefinition right_leg_r1 = right_leg.addOrReplaceChild("right_leg_r1", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, -0.1F, 0.0F, 1.5708F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}

	@Override
	public void setupAnim(S state) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		ItemStack itemStack = state.getMainHandItemStack();
		ItemStack itemStacks = state.getOffhandItemStack();
		ModelPart mainHand;
		if (!state.isLeftHanded) {
			mainHand = rightArm;
		} else {
			mainHand = leftArm;
		}
		this.animateHeadLookTarget(state);
		this.animateWalk(ChuckleSkullAnimation.WALKNORMAL, state.walkAnimationPos, state.walkAnimationSpeed, 2.0f, 2.0f);
		this.animate(state.idle, TogeAnimation.IDLE, state.ageInTicks);
		if (state.isNormal) {
			this.animate(state.idle, ChuckleSkullAnimation.NORMALBASE, state.ageInTicks);
		}
		else {
			this.animate(state.start, ChuckleSkullAnimation.START, state.ageInTicks);
		}
		if (state.isAggressive) {
			ItemStack handItem = state.getMainHandItemStack();
			if ((state.getMainHandItemStack().isEmpty()) && !state.getOffhandItemStack().isEmpty()) {
				handItem = state.getOffhandItemStack();
			}
			if (itemStack.getItem() instanceof BowItem) {
				if (mainHand == rightArm) {
					this.rightArm.yRot = -0.1f + this.head.yRot;
					this.leftArm.yRot = 0.1f + this.head.yRot + 0.4f;
				} else {
					this.rightArm.yRot = -0.1f + this.head.yRot - 0.4f;
					this.leftArm.yRot = 0.1f + this.head.yRot;
				}
				this.rightArm.xRot = -1.5707964f + this.head.xRot;
				this.leftArm.xRot = -1.5707964f + this.head.xRot;
			}
			else if (itemStacks.getItem() instanceof BowItem && handItem != state.getMainHandItemStack() && state.useItemHand == InteractionHand.OFF_HAND) {
				if (mainHand == leftArm) {
					this.rightArm.yRot = -0.1f + this.head.yRot;
					this.leftArm.yRot = 0.1f + this.head.yRot + 0.4f;
				} else {
					this.rightArm.yRot = -0.1f + this.head.yRot - 0.4f;
					this.leftArm.yRot = 0.1f + this.head.yRot;
				}
				this.rightArm.xRot = -1.5707964f + this.head.xRot;
				this.leftArm.xRot = -1.5707964f + this.head.xRot;
			}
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
		float f = humanoidArm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
		ModelPart modelpart = this.getArm(humanoidArm);
		modelpart.x += f;
		modelpart.translateAndRotate(poseStack);
		modelpart.x -= f;
	}
}
