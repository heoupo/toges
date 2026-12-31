package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * 26.4.1: 方块实体模型无动画数据，直接用 {@code EntityModel<EntityRenderState>}。
 * 旧 {@code renderToBuffer} 覆写已删除（Model#renderToBuffer 现在为 final，默认就渲染 root/block）。
 */
public class BlockEntityModel extends EntityModel<EntityRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "block"), "main");
	private final ModelPart block;

	public BlockEntityModel(ModelPart root) {
		super(root);
		this.block = root.getChild("block");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition block = partdefinition.addOrReplaceChild("block", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -24.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}

	@Override
	public void setupAnim(EntityRenderState state) {
	}
}
