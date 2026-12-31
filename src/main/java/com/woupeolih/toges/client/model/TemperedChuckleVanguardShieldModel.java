package com.woupeolih.toges.client.model;// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import com.woupeolih.toges.Toges;
import com.woupeolih.toges.entity.summoned.TemperedChuckleVanguardEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;

public class TemperedChuckleVanguardShieldModel<S extends TogesHumanoidRenderState> extends TemperedChuckleVanguardModel<S> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "tempered_chuckle_vanguard_shield"), "main");
	private final ModelPart head;
	private final ModelPart head_main;
	private final ModelPart jaw;
	private final ModelPart body;
	private final ModelPart left_arm;
	public final ModelPart left_shield;
	private final ModelPart left_weapon;
	private final ModelPart right_arm;
	public final ModelPart right_shield;
	private final ModelPart right_weapon;
	private final ModelPart left_leg;
	private final ModelPart right_leg;

	public TemperedChuckleVanguardShieldModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.head_main = this.head.getChild("head_main");
		this.jaw = this.head_main.getChild("jaw");
		this.body = root.getChild("body");
		this.left_arm = root.getChild("left_arm");
		this.left_shield = this.left_arm.getChild("left_shield");
		this.left_weapon = this.left_arm.getChild("left_weapon");
		this.right_arm = root.getChild("right_arm");
		this.right_shield = this.right_arm.getChild("right_shield");
		this.right_weapon = this.right_arm.getChild("right_weapon");
		this.left_leg = root.getChild("left_leg");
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
		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

		PartDefinition head_main = head.addOrReplaceChild("head_main", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, -4.0F, 0.0F, 0.0F, 0.0F, 1.5708F));

		PartDefinition jaw = head_main.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, 4.0F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));

		PartDefinition left_shield = left_arm.addOrReplaceChild("left_shield", CubeListBuilder.create().texOffs(0, 9).addBox(-5.0F, -6.25F, -0.5F, 10.0F, 19.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 1).addBox(-6.0F, -6.25F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 0).addBox(-8.0F, -2.25F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(4, 1).addBox(5.0F, -6.25F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(16, 0).addBox(5.0F, -2.25F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 6).addBox(-3.0F, -8.25F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 10.5F, -0.25F, 1.5708F, 0.0F, 0.0F));

		PartDefinition left_weapon = left_arm.addOrReplaceChild("left_weapon", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition right_shield = right_arm.addOrReplaceChild("right_shield", CubeListBuilder.create().texOffs(0, 9).addBox(-5.0F, -6.25F, -0.5F, 10.0F, 19.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 1).addBox(-6.0F, -6.25F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(8, 0).addBox(-8.0F, -2.25F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(4, 1).addBox(5.0F, -6.25F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(16, 0).addBox(5.0F, -2.25F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 6).addBox(-3.0F, -8.25F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 10.5F, -0.25F, 1.5708F, 0.0F, 0.0F));

		PartDefinition right_weapon = right_arm.addOrReplaceChild("right_weapon", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, 12.0F, 0.1F, 0.0F, -1.5708F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, 12.0F, 0.1F, 0.0F, 1.5708F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

}