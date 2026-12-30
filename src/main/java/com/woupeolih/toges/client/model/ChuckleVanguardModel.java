package com.woupeolih.toges.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.animation.ChuckleSkullAnimation;
import com.woupeolih.toges.client.animation.TogeAnimation;
import com.woupeolih.toges.entity.ChuckleVanguardEntity;
import com.woupeolih.toges.entity.ChuckleskullEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChuckleVanguardModel<T extends ChuckleVanguardEntity> extends AnimHumanoidModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Toges.MODID, "chuckle_vanguard"), "main");
	private final ModelPart head;
	private final ModelPart left_arm;
	public final ModelPart left_shield;
	private final ModelPart left_weapon;
	private final ModelPart right_arm;
	public final ModelPart right_shield;
	private final ModelPart right_weapon;
	public ChuckleVanguardModel(ModelPart root) {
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

	public void setupAnim(T t, float f, float f2, float ageInTicks, float f4, float f5) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.animateHeadLookTarget(t, f4, f5);
		if (t.isAggressive()) {
			this.animateWalk(ChuckleSkullAnimation.RUN, f, f2, 2.0f, 2.0f);
		}
		else {
			this.animateWalk(ChuckleSkullAnimation.WALK, f, f2, 2.0f, 2.0f);
		}
		this.animate(t.idleBowLeftAnimationState, ChuckleSkullAnimation.IDLE_BOW_LEFT, ageInTicks);
		this.animate(t.idleBowRightAnimationState, ChuckleSkullAnimation.IDLE_BOW_RIGHT, ageInTicks);
		this.animate(t.idleAnimationState, TogeAnimation.IDLE, ageInTicks);
		if (t.isLeftHanded()){		this.animate(t.idleAnimationState, ChuckleSkullAnimation.LEFT_SHIELD, ageInTicks);}
		else{		this.animate(t.idleAnimationState, ChuckleSkullAnimation.RIGHT_SHIELD, ageInTicks);}
		if (t.isNormal()) {
			this.animate(t.idleAnimationState, ChuckleSkullAnimation.NORMALBASE, ageInTicks);
		}
		else {
			this.animate(t.startAnimationState, ChuckleSkullAnimation.START, ageInTicks);
		}
		if (t.isLeftHanded()){this.animate(t.attackAnimationState, ChuckleSkullAnimation.LEFT_ATTACK, ageInTicks);}
		else{
		this.animate(t.attackAnimationState, ChuckleSkullAnimation.RIGHT_ATTACK, ageInTicks);}
		//骑乘
		if (this.riding) {
			this.rightLeg.xRot = -1.4137167F;
			this.rightLeg.yRot = ((float)Math.PI / 10F);
			this.rightLeg.zRot = 0.07853982F;
			this.leftLeg.xRot = -1.4137167F;
			this.leftLeg.yRot = (-(float)Math.PI / 10F);
			this.leftLeg.zRot = -0.07853982F;
		}
	}

	private void animateHeadLookTarget(T t, float p_233517_, float p_233518_) {
			this.head.xRot = p_233518_ * ((float) Math.PI / 180F);
			this.head.yRot = p_233517_ * ((float) Math.PI / 180F);
	}


	@Override
	public void translateToHand(HumanoidArm humanoidArm, PoseStack poseStack) {
		this.getArm(humanoidArm).translateAndRotate(poseStack);
		this.getWeapon(humanoidArm).translateAndRotate(poseStack);
	}

	protected ModelPart getArm(HumanoidArm humanoidArm) {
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
