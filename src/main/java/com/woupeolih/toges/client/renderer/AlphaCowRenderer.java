package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.AlphaCowModel;
import com.woupeolih.toges.entity.AlphaCowEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

public class AlphaCowRenderer extends MobRenderer<AlphaCowEntity, CowRenderState, AlphaCowModel<CowRenderState>> {
	private static final Identifier COW_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/alpha_cow.png");
	private static final Identifier BABY_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/alpha_cow_baby.png");

	public AlphaCowRenderer(EntityRendererProvider.Context context) {
		super(context, new AlphaCowModel<>(context.bakeLayer(AlphaCowModel.LAYER_LOCATION)), 0.7F);
	}

	@Override
	public CowRenderState createRenderState() {
		return new CowRenderState();
	}

	@Override
	public Identifier getTextureLocation(CowRenderState state) {
		if (state.isBaby) {
			return BABY_LOCATION;
		}
		return COW_LOCATION;
	}
}
