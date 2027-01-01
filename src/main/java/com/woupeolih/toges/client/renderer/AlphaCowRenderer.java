package com.woupeolih.toges.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.AlphaCowModel;
import com.woupeolih.toges.client.model.BabyAlphaCowModel;
import com.woupeolih.toges.entity.AlphaCowEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class AlphaCowRenderer extends MobRenderer<AlphaCowEntity, CowRenderState, AlphaCowModel<CowRenderState>> {
	private static final Identifier COW_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/alpha_cow/alpha_cow.png");
	private static final Identifier BABY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/alpha_cow/alpha_cow_baby.png");
	private final AlphaCowModel<CowRenderState> adultModel;
	private final AlphaCowModel<CowRenderState> babyModel;
	public AlphaCowRenderer(EntityRendererProvider.Context context) {
		super(context, new AlphaCowModel<>(context.bakeLayer(AlphaCowModel.LAYER_LOCATION)), 0.7F);
		this.adultModel = this.model;
		this.babyModel = new BabyAlphaCowModel<>(context.bakeLayer(BabyAlphaCowModel.LAYER_LOCATION));;
	}

	@Override
	public CowRenderState createRenderState() {
		return new CowRenderState();
	}
	@Override
	public void submit(CowRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		this.model = state.isBaby ? this.babyModel : this.adultModel;
		super.submit(state, poseStack, submitNodeCollector, camera);
	}
	@Override
	public Identifier getTextureLocation(CowRenderState state) {
		if (state.isBaby) {
			return BABY_LOCATION;
		}
		return COW_LOCATION;
	}
}
