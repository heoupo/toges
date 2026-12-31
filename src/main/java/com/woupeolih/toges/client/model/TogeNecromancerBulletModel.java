package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * 26.4.1: 旧 {@code Model} + {@code setupAnim(age, yaw, pitch)} + {@code renderToBuffer} 覆写不再适用。
 * 改为 {@code EntityModel<TogesRenderState>}：朝向从 state 的 {@code yRot/xRot}（度）读取
 * （渲染器 extractRenderState 里写入 {@code state.yRot = yaw; state.xRot = pitch;}）。
 */
public class TogeNecromancerBulletModel extends EntityModel<TogesRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "toge_necromancer_bullet"), "main");
	private final ModelPart root;
	protected final ModelPart cube;

	public TogeNecromancerBulletModel(ModelPart p_170945_) {
		super(p_170945_, RenderTypes::entityTranslucent);
		this.root = p_170945_;
		this.cube = p_170945_.getChild("cube");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition cube = partdefinition.addOrReplaceChild("cube", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(0, 12).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(-6.5F)), PartPose.offset(0.0F, -3.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	@Override
	public void setupAnim(TogesRenderState state) {
		this.cube.yRot = state.yRot * ((float)Math.PI / 180F);
		this.cube.xRot = state.xRot * ((float)Math.PI / 180F);
	}
}
