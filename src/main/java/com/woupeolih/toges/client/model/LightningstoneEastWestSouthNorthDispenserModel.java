package com.woupeolih.toges.client.model;// Made with Blockbench 5.2.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.animation.LightningstoneEastWestSouthNorthDispenserAnimation;
import com.woupeolih.toges.entity.summoned.LightningstoneEastWestSouthNorthDispenserEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class LightningstoneEastWestSouthNorthDispenserModel<T extends LightningstoneEastWestSouthNorthDispenserEntity> extends HierarchicalModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Toges.MODID, "lightningstone_east_west_south_north_dispenser"), "main");
	private final ModelPart root;
	private final ModelPart pedestal;
	private final ModelPart block;
	private final ModelPart part_one;
	private final ModelPart part_two;
	private final ModelPart part_three;
	private final ModelPart part_four;

	public LightningstoneEastWestSouthNorthDispenserModel(ModelPart root) {
		super();
		this.root = root;
		this.pedestal = root.getChild("pedestal");
		this.block = root.getChild("block");
		this.part_one = this.block.getChild("part_one");
		this.part_two = this.block.getChild("part_two");
		this.part_three = this.block.getChild("part_three");
		this.part_four = this.block.getChild("part_four");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition pedestal = partdefinition.addOrReplaceChild("pedestal", CubeListBuilder.create().texOffs(0, 40).addBox(-12.0F, -2.0F, -12.0F, 24.0F, 4.0F, 24.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 22.0F, 0.0F));

		PartDefinition block = partdefinition.addOrReplaceChild("block", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

		PartDefinition part_one = block.addOrReplaceChild("part_one", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 4.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition part_two = block.addOrReplaceChild("part_two", CubeListBuilder.create().texOffs(64, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 4.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, 0.0F));

		PartDefinition part_three = block.addOrReplaceChild("part_three", CubeListBuilder.create().texOffs(0, 20).addBox(-8.0F, -4.0F, -8.0F, 16.0F, 4.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, 0.0F));

		PartDefinition part_four = block.addOrReplaceChild("part_four", CubeListBuilder.create().texOffs(64, 20).addBox(-8.0F, 0.0F, -8.0F, 16.0F, 4.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 72);
	}

	@Override
	public void setupAnim(LightningstoneEastWestSouthNorthDispenserEntity t, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.animate(t.startAnimationState, LightningstoneEastWestSouthNorthDispenserAnimation.START, ageInTicks);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}
}
