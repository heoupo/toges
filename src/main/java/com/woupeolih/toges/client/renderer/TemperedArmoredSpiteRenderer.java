package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.ArmoredSpiteModel;
import com.woupeolih.toges.client.model.TemperedArmoredSpiteModel;
import com.woupeolih.toges.entity.ArmoredSpiteEntity;
import com.woupeolih.toges.entity.summoned.TemperedArmoredSpiteEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TemperedArmoredSpiteRenderer extends HumanoidMobRenderer<TemperedArmoredSpiteEntity, TemperedArmoredSpiteModel<TemperedArmoredSpiteEntity>> {
	private static final ResourceLocation ZOMBIE_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_armored_spite.png");

	public TemperedArmoredSpiteRenderer(EntityRendererProvider.Context context) {
		super(context, new TemperedArmoredSpiteModel<>(context.bakeLayer(TemperedArmoredSpiteModel.LAYER_LOCATION)), 0.5F);
		this.addLayer(new HumanoidArmorLayer(this, new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
	}

	public ResourceLocation getTextureLocation(TemperedArmoredSpiteEntity p_113771_) {
		return ZOMBIE_LOCATION;
	}

	protected boolean isShaking(TemperedArmoredSpiteEntity p_113773_) {
		return super.isShaking(p_113773_);
	}
}