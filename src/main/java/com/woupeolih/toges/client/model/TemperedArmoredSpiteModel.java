package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.animation.RotspiteAnimation;
import com.woupeolih.toges.client.animation.TogeAnimation;
import com.woupeolih.toges.entity.ArmoredSpiteEntity;
import com.woupeolih.toges.entity.summoned.TemperedArmoredSpiteEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class TemperedArmoredSpiteModel<T extends TemperedArmoredSpiteEntity> extends AnimHumanoidModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Toges.MODID, "tempered_armored_spite"), "main");

	public TemperedArmoredSpiteModel(ModelPart root) {
		super(root);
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

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 20.0F, 0.0F));

		PartDefinition head_main = head.addOrReplaceChild("head_main", CubeListBuilder.create().texOffs(4, 4).addBox(-4.0F, -4.0F, -2.0F, 8.0F, 8.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, -4.0F, 0.0F));

		PartDefinition head_other = head.addOrReplaceChild("head_other", CubeListBuilder.create().texOffs(28, 4).addBox(-4.0F, -4.0F, -2.0F, 8.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 0.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(0, 48).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F))
				.texOffs(20, 48).addBox(-4.25F, 2.0F, -3.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(20, 48).addBox(0.25F, 2.0F, -3.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 3.1416F, 0.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(32, 32).mirror().addBox(-1.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.25F)).mirror(false), PartPose.offsetAndRotation(5.0F, 10.0F, 0.0F, 3.1416F, 0.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(32, 32).addBox(-3.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-5.0F, 10.0F, 0.0F, 3.1416F, 0.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.9F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(5.9F, 12.0F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.1F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.9F, 12.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	public void setupAnim(T t, float f, float f2, float f3, float f4, float f5) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if (t.isBaby()) {
			if (!t.isNormal()) {
				this.head.y -= 7;
				this.head.xScale = 0.7f;
				this.head.yScale = 0.7f;
				this.head.zScale = 0.7f;
			}
		}
		this.animateHeadLookTarget(f4, f5);
		if (t.isAggressive()) {
			this.animateWalk(RotspiteAnimation.RUN, f, f2, 1.0f, 2.0f);
		}
		else {
			this.animateWalk(RotspiteAnimation.WALK, f, f2, 2f, 2.0f);
		}
		if (t.isNormal()) {
			this.animate(t.idleAnimationState, RotspiteAnimation.NORMALBASE, f3);
		}
		else {
			this.animate(t.startAnimationState, RotspiteAnimation.START, f3);
		}
		this.animate(t.idleAnimationState, TogeAnimation.IDLE, f3);
		this.animate(t.attackAnimationState, RotspiteAnimation.ATTACK, f3);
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

	private void animateHeadLookTarget(float p_233517_, float p_233518_) {
		this.head.xRot = p_233518_ * ((float)Math.PI / 180F);
		this.head.yRot = p_233517_ * ((float)Math.PI / 180F);
	}
}