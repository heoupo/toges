package com.woupeolih.toges.client.model;// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.animation.LightningstoneEastWestSouthNorthDispenserGolemAnimation;
import com.woupeolih.toges.entity.summoned.LightningstoneEastWestSouthNorthDispenserGolemEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class LightningstoneEastWestSouthNorthDispenserGolemModel<T extends LightningstoneEastWestSouthNorthDispenserGolemEntity> extends HierarchicalModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Toges.MODID, "lightningstone_east_west_south_north_dispenser_golem"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart body_main;
	private final ModelPart body_block;
	private final ModelPart pedestal;
	private final ModelPart head;
	private final ModelPart wing;
	private final ModelPart right_arm;
	private final ModelPart rigtht_arm_down;
	private final ModelPart right_hand_finger1;
	private final ModelPart right_hand_finger2;
	private final ModelPart right_hand_finger3;
	private final ModelPart left_arm;
	private final ModelPart left_arm_down;
	private final ModelPart left_hand_finger1;
	private final ModelPart left_hand_finger2;
	private final ModelPart left_hand_finger3;
	private final ModelPart right_leg;
	private final ModelPart rigtht_leg_down;
	private final ModelPart right_foot_finger1;
	private final ModelPart right_foot_finger2;
	private final ModelPart right_doot_finger3;
	private final ModelPart left_leg;
	private final ModelPart left_leg_down;
	private final ModelPart left_foot_finger1;
	private final ModelPart left_foot_finger2;
	private final ModelPart left_foot_finger3;

	public LightningstoneEastWestSouthNorthDispenserGolemModel(ModelPart root) {
		super();
		this.root = root;
		this.body = root.getChild("body");
		this.body_main = this.body.getChild("body_main");
		this.body_block = this.body_main.getChild("body_block");
		this.pedestal = this.body.getChild("pedestal");
		this.head = this.body.getChild("head");
		this.wing = root.getChild("wing");
		this.right_arm = this.wing.getChild("right_arm");
		this.rigtht_arm_down = this.right_arm.getChild("rigtht_arm_down");
		this.right_hand_finger1 = this.rigtht_arm_down.getChild("right_hand_finger1");
		this.right_hand_finger2 = this.rigtht_arm_down.getChild("right_hand_finger2");
		this.right_hand_finger3 = this.rigtht_arm_down.getChild("right_hand_finger3");
		this.left_arm = this.wing.getChild("left_arm");
		this.left_arm_down = this.left_arm.getChild("left_arm_down");
		this.left_hand_finger1 = this.left_arm_down.getChild("left_hand_finger1");
		this.left_hand_finger2 = this.left_arm_down.getChild("left_hand_finger2");
		this.left_hand_finger3 = this.left_arm_down.getChild("left_hand_finger3");
		this.right_leg = this.wing.getChild("right_leg");
		this.rigtht_leg_down = this.right_leg.getChild("rigtht_leg_down");
		this.right_foot_finger1 = this.rigtht_leg_down.getChild("right_foot_finger1");
		this.right_foot_finger2 = this.rigtht_leg_down.getChild("right_foot_finger2");
		this.right_doot_finger3 = this.rigtht_leg_down.getChild("right_doot_finger3");
		this.left_leg = this.wing.getChild("left_leg");
		this.left_leg_down = this.left_leg.getChild("left_leg_down");
		this.left_foot_finger1 = this.left_leg_down.getChild("left_foot_finger1");
		this.left_foot_finger2 = this.left_leg_down.getChild("left_foot_finger2");
		this.left_foot_finger3 = this.left_leg_down.getChild("left_foot_finger3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -25.0F, 0.0F));

		PartDefinition body_main = body.addOrReplaceChild("body_main", CubeListBuilder.create().texOffs(0, 0).addBox(-20.0F, -23.0F, -9.0F, 40.0F, 32.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition body_block = body_main.addOrReplaceChild("body_block", CubeListBuilder.create().texOffs(49, 90).addBox(-11.0F, -15.0F, -1.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, 4.0F, 0.0F));

		PartDefinition pedestal = body.addOrReplaceChild("pedestal", CubeListBuilder.create().texOffs(120, 8).addBox(-12.0F, 8.0F, -12.0F, 24.0F, 4.0F, 24.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -13.0F, -17.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(192, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -13.0F, -17.0F));

		PartDefinition wing = partdefinition.addOrReplaceChild("wing", CubeListBuilder.create(), PartPose.offset(0.0F, -32.0F, 2.0F));

		PartDefinition right_arm = wing.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 52).addBox(-7.0F, -3.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-18.0F, -14.0F, 0.0F, 0.0F, 0.0F, 2.3562F));

		PartDefinition rigtht_arm_down = right_arm.addOrReplaceChild("rigtht_arm_down", CubeListBuilder.create().texOffs(3, 88).addBox(-5.5F, 0.0F, -6.0F, 11.0F, 22.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 21.0F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition right_hand_finger1 = rigtht_arm_down.addOrReplaceChild("right_hand_finger1", CubeListBuilder.create().texOffs(97, 55).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 27.0F, -2.5F));

		PartDefinition right_hand_finger2 = rigtht_arm_down.addOrReplaceChild("right_hand_finger2", CubeListBuilder.create().texOffs(97, 55).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 27.0F, 3.5F));

		PartDefinition right_hand_finger3 = rigtht_arm_down.addOrReplaceChild("right_hand_finger3", CubeListBuilder.create().texOffs(81, 57).addBox(-1.5F, -4.0F, -5.5F, 3.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 26.0F, 3.5F));

		PartDefinition left_arm = wing.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(3, 122).addBox(-7.0F, -3.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(18.0F, -14.0F, 0.0F, 0.0F, 0.0F, -2.3562F));

		PartDefinition left_arm_down = left_arm.addOrReplaceChild("left_arm_down", CubeListBuilder.create().texOffs(55, 124).addBox(-5.5F, 0.0F, -6.0F, 11.0F, 22.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, 21.0F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition left_hand_finger1 = left_arm_down.addOrReplaceChild("left_hand_finger1", CubeListBuilder.create().texOffs(97, 73).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 27.0F, -2.5F));

		PartDefinition left_hand_finger2 = left_arm_down.addOrReplaceChild("left_hand_finger2", CubeListBuilder.create().texOffs(97, 73).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 27.0F, 3.5F));

		PartDefinition left_hand_finger3 = left_arm_down.addOrReplaceChild("left_hand_finger3", CubeListBuilder.create().texOffs(81, 75).addBox(-1.5F, -4.0F, -5.5F, 3.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 26.0F, 3.5F));

		PartDefinition right_leg = wing.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 52).addBox(-7.0F, -3.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-18.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition rigtht_leg_down = right_leg.addOrReplaceChild("rigtht_leg_down", CubeListBuilder.create().texOffs(3, 88).addBox(-5.5F, 0.0F, -6.0F, 11.0F, 22.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 21.0F, 0.0F, 0.0F, 0.0F, -0.3927F));

		PartDefinition right_foot_finger1 = rigtht_leg_down.addOrReplaceChild("right_foot_finger1", CubeListBuilder.create().texOffs(97, 55).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 27.0F, -2.5F));

		PartDefinition right_foot_finger2 = rigtht_leg_down.addOrReplaceChild("right_foot_finger2", CubeListBuilder.create().texOffs(97, 55).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 27.0F, 3.5F));

		PartDefinition right_doot_finger3 = rigtht_leg_down.addOrReplaceChild("right_doot_finger3", CubeListBuilder.create().texOffs(81, 57).addBox(-1.5F, -4.0F, -5.5F, 3.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 26.0F, 3.5F));

		PartDefinition left_leg = wing.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(3, 122).addBox(-7.0F, -3.0F, -6.0F, 14.0F, 24.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(18.0F, 14.0F, 0.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition left_leg_down = left_leg.addOrReplaceChild("left_leg_down", CubeListBuilder.create().texOffs(55, 124).addBox(-5.5F, 1.0F, -6.0F, 11.0F, 22.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, 21.0F, 0.0F, 0.0F, 0.0F, 0.3927F));

		PartDefinition left_foot_finger1 = left_leg_down.addOrReplaceChild("left_foot_finger1", CubeListBuilder.create().texOffs(97, 73).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 27.0F, -2.5F));

		PartDefinition left_foot_finger2 = left_leg_down.addOrReplaceChild("left_foot_finger2", CubeListBuilder.create().texOffs(97, 73).addBox(-1.5F, -5.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 27.0F, 3.5F));

		PartDefinition left_foot_finger3 = left_leg_down.addOrReplaceChild("left_foot_finger3", CubeListBuilder.create().texOffs(81, 75).addBox(-1.5F, -4.0F, -5.5F, 3.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 26.0F, 3.5F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public void setupAnim(LightningstoneEastWestSouthNorthDispenserGolemEntity t, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		if(!(t.minesAnimationState.isStarted()||t.startAnimationState.isStarted())) {
			this.animate(t.idleAnimationState, LightningstoneEastWestSouthNorthDispenserGolemAnimation.IDLE, ageInTicks);
		}
		this.animate(t.startAnimationState, LightningstoneEastWestSouthNorthDispenserGolemAnimation.START, ageInTicks);
		this.animate(t.minesAnimationState, LightningstoneEastWestSouthNorthDispenserGolemAnimation.MINES, ageInTicks);
		this.animate(t.combatAnimationState, LightningstoneEastWestSouthNorthDispenserGolemAnimation.COMBAT, ageInTicks);
		this.animate(t.rayAnimationState, LightningstoneEastWestSouthNorthDispenserGolemAnimation.RAY, ageInTicks);
		this.animate(t.dieAnimationState, LightningstoneEastWestSouthNorthDispenserGolemAnimation.DIE, ageInTicks);
		if (t.getAttackTick() <= 0){
			this.animateWalk(LightningstoneEastWestSouthNorthDispenserGolemAnimation.WALK, limbSwing, limbSwingAmount, 2.0f, 2.0f);
		}
	}

	@Override
	public ModelPart root() {
		return this.root;
	}
}
