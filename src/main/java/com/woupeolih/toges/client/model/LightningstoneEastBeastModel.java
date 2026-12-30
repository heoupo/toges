package com.woupeolih.toges.client.model;// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.animation.LightningstoneEastBeastAnimation;
import com.woupeolih.toges.entity.boss.LightningstoneEastBeastEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class LightningstoneEastBeastModel<T extends LightningstoneEastBeastEntity> extends HierarchicalModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Toges.MODID, "lightningstone_east_beast"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart eye;
	private final ModelPart eye2;
	private final ModelPart eye3;
	private final ModelPart jaw;
	private final ModelPart right_arm;
	private final ModelPart right_arm_between;
	private final ModelPart right_hand;
	private final ModelPart left_arm;
	private final ModelPart left_arm_between;
	private final ModelPart left_hand;
	private final ModelPart right_leg;
	private final ModelPart right_leg_between;
	private final ModelPart right_leg_down;
	private final ModelPart left_leg;
	private final ModelPart left_leg_between;
	private final ModelPart left_leg_down;

	public LightningstoneEastBeastModel(ModelPart root) {
		super();
		this.root = root;
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.eye = this.head.getChild("eye");
		this.eye2 = this.head.getChild("eye2");
		this.eye3 = this.head.getChild("eye3");
		this.jaw = this.head.getChild("jaw");
		this.right_arm = this.body.getChild("right_arm");
		this.right_arm_between = this.right_arm.getChild("right_arm_between");
		this.right_hand = this.right_arm_between.getChild("right_hand");
		this.left_arm = this.body.getChild("left_arm");
		this.left_arm_between = this.left_arm.getChild("left_arm_between");
		this.left_hand = this.left_arm_between.getChild("left_hand");
		this.right_leg = this.body.getChild("right_leg");
		this.right_leg_between = this.right_leg.getChild("right_leg_between");
		this.right_leg_down = this.right_leg_between.getChild("right_leg_down");
		this.left_leg = this.body.getChild("left_leg");
		this.left_leg_between = this.left_leg.getChild("left_leg_between");
		this.left_leg_down = this.left_leg_between.getChild("left_leg_down");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 52).addBox(-37.6667F, -35.3333F, 10.6667F, 74.0F, 57.0F, 30.0F, new CubeDeformation(0.0F))
		.texOffs(0, 52).addBox(-37.6667F, -35.3333F, -49.3333F, 74.0F, 57.0F, 30.0F, new CubeDeformation(0.0F))
		.texOffs(0, 139).addBox(-14.6667F, 21.6667F, 15.6667F, 28.0F, 11.0F, 21.0F, new CubeDeformation(0.0F))
		.texOffs(0, 139).addBox(-14.6667F, 21.6667F, -44.3333F, 28.0F, 11.0F, 21.0F, new CubeDeformation(0.0F))
		.texOffs(98, 139).addBox(-14.6667F, -28.3333F, 39.6667F, 28.0F, 16.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.6667F, -33.6667F, 5.3333F));

		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(0, 52).mirror().addBox(-37.0F, -28.5F, -15.0F, 74.0F, 57.0F, 30.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-0.6667F, -6.8333F, -4.3333F, 0.0F, 3.1416F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -11.75F, -30.25F, 28.0F, 31.0F, 21.0F, new CubeDeformation(0.0F))
		.texOffs(196, 0).addBox(-24.0F, -9.75F, -25.25F, 11.0F, 13.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(292, 0).addBox(-33.0F, -24.75F, -25.25F, 9.0F, 28.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(244, 0).addBox(14.0F, -9.75F, -25.25F, 11.0F, 13.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(336, 0).addBox(25.0F, -24.75F, -25.25F, 9.0F, 28.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.6667F, -19.5833F, -35.3333F));

		PartDefinition eye = head.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -15.0F, 4.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(-12.25F, 9.25F, -15.5F));

		PartDefinition eye2 = head.addOrReplaceChild("eye2", CubeListBuilder.create().texOffs(0, 4).addBox(-3.0F, -1.5F, -15.0F, 6.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5F, 5.75F, -15.5F));

		PartDefinition eye3 = head.addOrReplaceChild("eye3", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -15.0F, 4.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(12.25F, 9.25F, -15.5F));

		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(98, 0).addBox(-14.0F, -5.5F, -30.25F, 28.0F, 10.0F, 21.0F, new CubeDeformation(0.0F))
		.texOffs(77, 31).addBox(-14.0F, 0.5F, -30.25F, 28.0F, 0.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.75F, 0.0F));

		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(208, 41).addBox(-18.75F, -27.0F, -10.5F, 20.0F, 23.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(208, 91).addBox(-35.75F, -4.0F, -10.5F, 37.0F, 23.0F, 27.0F, new CubeDeformation(0.0F)), PartPose.offset(-38.9167F, -23.3333F, -35.3333F));

		PartDefinition right_arm_between = right_arm.addOrReplaceChild("right_arm_between", CubeListBuilder.create().texOffs(380, 0).addBox(-11.0F, -2.0F, -5.0F, 22.0F, 22.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(-16.75F, 19.0F, -0.5F));

		PartDefinition right_hand = right_arm_between.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(172, 209).addBox(-13.5F, -2.0F, -10.5F, 29.0F, 20.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(0, 206).addBox(-10.0F, 11.0F, -7.0F, 22.0F, 29.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 22.0F, 0.0F));

		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(303, 41).addBox(-1.25F, -27.0F, -10.5F, 20.0F, 23.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(336, 91).addBox(-1.25F, -4.0F, -10.5F, 37.0F, 23.0F, 27.0F, new CubeDeformation(0.0F)), PartPose.offset(37.5833F, -23.3333F, -35.3333F));

		PartDefinition left_arm_between = left_arm.addOrReplaceChild("left_arm_between", CubeListBuilder.create().texOffs(380, 0).mirror().addBox(-11.0F, -2.0F, -5.0F, 22.0F, 22.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(16.75F, 19.0F, -0.5F));

		PartDefinition left_hand = left_arm_between.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(284, 209).addBox(-15.5F, -2.0F, -10.5F, 29.0F, 20.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(0, 206).addBox(-12.0F, 11.0F, -7.5F, 22.0F, 29.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 22.0F, 0.0F));

		PartDefinition right_leg = body.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(208, 41).addBox(-18.75F, -27.0F, -10.5F, 20.0F, 23.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(208, 91).addBox(-35.75F, -4.0F, -10.5F, 37.0F, 23.0F, 27.0F, new CubeDeformation(0.0F)), PartPose.offset(-38.9167F, -23.3333F, 23.1667F));

		PartDefinition right_leg_between = right_leg.addOrReplaceChild("right_leg_between", CubeListBuilder.create().texOffs(380, 0).addBox(-11.0F, -2.0F, -5.0F, 22.0F, 22.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(-16.75F, 19.0F, -0.5F));

		PartDefinition right_leg_down = right_leg_between.addOrReplaceChild("right_leg_down", CubeListBuilder.create().texOffs(172, 209).addBox(-13.5F, -2.0F, -10.5F, 29.0F, 20.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(0, 206).addBox(-10.0F, 11.0F, -7.5F, 22.0F, 29.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 22.0F, 0.0F));

		PartDefinition left_leg = body.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(303, 41).addBox(-1.25F, -27.0F, -10.5F, 20.0F, 23.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(336, 91).addBox(-1.25F, -4.0F, -10.5F, 37.0F, 23.0F, 27.0F, new CubeDeformation(0.0F)), PartPose.offset(37.5833F, -23.3333F, 23.1667F));

		PartDefinition left_leg_between = left_leg.addOrReplaceChild("left_leg_between", CubeListBuilder.create().texOffs(380, 0).mirror().addBox(-11.0F, -2.0F, -5.0F, 22.0F, 22.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(16.75F, 19.0F, -0.5F));

		PartDefinition left_leg_down = left_leg_between.addOrReplaceChild("left_leg_down", CubeListBuilder.create().texOffs(284, 209).addBox(-15.5F, -2.0F, -10.5F, 29.0F, 20.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(0, 206).addBox(-12.0F, 11.0F, -7.25F, 22.0F, 29.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 22.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 512, 256);
	}

	@Override
	public void setupAnim(LightningstoneEastBeastEntity t, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.head.yRot = netHeadYaw * ((float)Math.PI / 180F);
		this.head.xRot = headPitch * ((float)Math.PI / 180F);
		this.animate(t.idleAnimationState, LightningstoneEastBeastAnimation.IDLE, ageInTicks);
		this.animate(t.asleepAnimationState, LightningstoneEastBeastAnimation.SLEEP, ageInTicks);
		this.animate(t.wakeUpAnimationState, LightningstoneEastBeastAnimation.WAKE_UP, ageInTicks);
		this.animate(t.combatAnimationState, LightningstoneEastBeastAnimation.COMBAT, ageInTicks);
		this.animate(t.speedCombatAnimationState, LightningstoneEastBeastAnimation.SPEED_COMBAT, ageInTicks);
		this.animate(t.summonAnimationState, LightningstoneEastBeastAnimation.SUMMON, ageInTicks);
		this.animate(t.shootAnimationState, LightningstoneEastBeastAnimation.SHOOT, ageInTicks);
		this.animate(t.roarStartAnimationState, LightningstoneEastBeastAnimation.ROAR, ageInTicks);
		this.animate(t.rushAnimationState, LightningstoneEastBeastAnimation.RUSH, ageInTicks);
		this.animate(t.dieAnimationState, LightningstoneEastBeastAnimation.DIE, ageInTicks);
		if (t.getAttackTick() <= 0 && !t.rushAnimationState.isStarted()){
			this.animateWalk(LightningstoneEastBeastAnimation.WALK, limbSwing, limbSwingAmount, 2.0f, 2.0f);
		}
	}

	@Override
	public ModelPart root() {
		return this.root;
	}
}
