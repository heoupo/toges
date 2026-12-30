package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.AlphaCowModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AlphaCowRenderer extends MobRenderer<Cow, AlphaCowModel<Cow>> {
	private static final ResourceLocation COW_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/alpha_cow.png");
	private static final ResourceLocation BABY_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/alpha_cow_baby.png");

	public AlphaCowRenderer(EntityRendererProvider.Context context) {
		super(context, new AlphaCowModel<>(context.bakeLayer(AlphaCowModel.LAYER_LOCATION)), 0.7F);
	}

	public ResourceLocation getTextureLocation(Cow cow) {
		if (cow.isBaby()) {
			return BABY_LOCATION;
		}
		return COW_LOCATION;
	}
}