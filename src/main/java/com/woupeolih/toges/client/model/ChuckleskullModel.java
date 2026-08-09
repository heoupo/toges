package com.woupeolih.toges.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.animation.ChuckleSkullAnimation;
import com.woupeolih.toges.client.animation.RotspiteAnimation;
import com.woupeolih.toges.client.animation.TogeAnimation;
import com.woupeolih.toges.entity.ChuckleskullEntity;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChuckleskullModel<T extends ChuckleskullEntity> extends AnimHumanoidModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(Toges.MODID, "chuckleskull"), "main");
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

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition head_main = head.addOrReplaceChild("head_main", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.05F)), PartPose.offset(-4.0F, 4.0F, 0.0F));

		PartDefinition jaw = head_main.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, -4.0F, 4.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(8, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.0F, 2.0F, 0.0F));

		PartDefinition shield = left_arm.addOrReplaceChild("shield", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 10.5F, -0.25F, 1.5708F, 0.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition glavie = right_arm.addOrReplaceChild("glavie", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 1.5708F, 0.7854F, 1.5708F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.1F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.0F, 12.0F, 0.1F, 0.0F, -1.5708F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.1F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 12.0F, 0.1F, 0.0F, 1.5708F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	public void prepareMobModel(T p_103793_, float p_103794_, float p_103795_, float p_103796_) {
		this.rightArmPose = ArmPose.EMPTY;
		this.leftArmPose = ArmPose.EMPTY;
		ItemStack itemstack = p_103793_.getItemInHand(InteractionHand.MAIN_HAND);
		if (itemstack.is(Items.BOW) && p_103793_.isAggressive()) {
			if (p_103793_.getMainArm() == HumanoidArm.RIGHT) {
				this.rightArmPose = ArmPose.BOW_AND_ARROW;
			} else {
				this.leftArmPose = ArmPose.BOW_AND_ARROW;
			}
		}

		super.prepareMobModel(p_103793_, p_103794_, p_103795_, p_103796_);
	}

	public void setupAnim(T t, float f, float f2, float f3, float f4, float f5) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		ItemStack itemStack = t.getMainHandItem();
		ItemStack itemStacks = t.getOffhandItem();
		ModelPart mainHand;
		ModelPart offHand;
		if (!(t.isLeftHanded())) {
			mainHand = rightArm;
			offHand = leftArm;
		} else {
			mainHand = leftArm;
			offHand = rightArm;
		}
		this.animateHeadLookTarget(t, f4, f5);
		this.animateWalk(ChuckleSkullAnimation.WALKNORMAL, f, f2, 2.0f, 2.0f);
		this.animate(t.idleAnimationState, TogeAnimation.IDLE, f3);
		if (t.isNormal()) {
			this.animate(t.idleAnimationState, ChuckleSkullAnimation.NORMALBASE, f3);
		}
		else {
			this.animate(t.startAnimationState, ChuckleSkullAnimation.START, f3);
		}
		if (t.isAggressive()) {
			ItemStack handItem = t.getMainHandItem();
			if ((t.getMainHandItem().isEmpty()) && !t.getOffhandItem().isEmpty()) {
				handItem = t.getOffhandItem();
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
			else if (itemStacks.getItem() instanceof BowItem && handItem != t.getMainHandItem() && t.getUsedItemHand() == InteractionHand.OFF_HAND) {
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
	}

	private void animateHeadLookTarget(T t, float p_233517_, float p_233518_) {
		if (t.isNormal()) {
			this.head_main.xRot = p_233518_ * ((float) Math.PI / 180F);
			this.head_main.yRot = p_233517_ * ((float) Math.PI / 180F);
		}
		else {
			this.head.xRot = p_233518_ * ((float) Math.PI / 180F);
			this.head.yRot = p_233517_ * ((float) Math.PI / 180F);
		}
	}

	public void translateToHand(HumanoidArm p_103778_, PoseStack p_103779_) {
		float f = p_103778_ == HumanoidArm.RIGHT ? 1.0F : -1.0F;
		ModelPart modelpart = this.getArm(p_103778_);
		modelpart.x += f;
		modelpart.translateAndRotate(p_103779_);
		modelpart.x -= f;
	}
}