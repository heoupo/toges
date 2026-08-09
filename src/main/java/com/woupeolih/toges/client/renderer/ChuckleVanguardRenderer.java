package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.ShieldLayer;
import com.woupeolih.toges.client.model.ChuckleVanguardModel;
import com.woupeolih.toges.entity.ChuckleVanguardEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChuckleVanguardRenderer extends HumanoidMobRenderer<ChuckleVanguardEntity, ChuckleVanguardModel<ChuckleVanguardEntity>> {
	private static final ResourceLocation SKELETON_LOCATION = new ResourceLocation(Toges.MODID, "textures/entity/chuckle_vanguard.png");
	private static final ResourceLocation SHIELD_LOCATION = new ResourceLocation(Toges.MODID, "textures/entity/chuckle_vanguard_shield.png");

	public ChuckleVanguardRenderer(EntityRendererProvider.Context p_174380_) {
		this(p_174380_, ChuckleVanguardModel.LAYER_LOCATION, ModelLayers.PLAYER_INNER_ARMOR, ModelLayers.PLAYER_OUTER_ARMOR);
	}

	public ChuckleVanguardRenderer(EntityRendererProvider.Context p_174382_, ModelLayerLocation p_174383_, ModelLayerLocation p_174384_, ModelLayerLocation p_174385_) {
		super(p_174382_, new ChuckleVanguardModel<>(p_174382_.bakeLayer(p_174383_)), 0.5F);
		this.addLayer(new ShieldLayer<>(this, new ChuckleVanguardModel<>(p_174382_.bakeLayer(ChuckleVanguardModel.LAYER_LOCATION)), SHIELD_LOCATION));
		this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel(p_174382_.bakeLayer(p_174384_)), new HumanoidArmorModel(p_174382_.bakeLayer(p_174385_)), p_174382_.getModelManager()));
	}

	public ResourceLocation getTextureLocation(ChuckleVanguardEntity abstractSkeleton) {
		return SKELETON_LOCATION;
	}

	protected boolean isShaking(ChuckleVanguardEntity abstractSkeleton) {
		return abstractSkeleton.isShaking();
	}
}