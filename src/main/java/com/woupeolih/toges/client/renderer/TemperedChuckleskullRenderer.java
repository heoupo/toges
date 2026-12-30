package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.ChuckleskullModel;
import com.woupeolih.toges.client.model.TemperedChuckleskullModel;
import com.woupeolih.toges.entity.ChuckleskullEntity;
import com.woupeolih.toges.entity.summoned.TemperedChuckleskullEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TemperedChuckleskullRenderer extends HumanoidMobRenderer<TemperedChuckleskullEntity, TemperedChuckleskullModel<TemperedChuckleskullEntity>> {
	private static final ResourceLocation SKELETON_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_chuckleskull.png");

	public TemperedChuckleskullRenderer(EntityRendererProvider.Context p_174380_) {
		this(p_174380_, TemperedChuckleskullModel.LAYER_LOCATION, ModelLayers.PLAYER_INNER_ARMOR, ModelLayers.PLAYER_OUTER_ARMOR);
	}

	public TemperedChuckleskullRenderer(EntityRendererProvider.Context p_174382_, ModelLayerLocation p_174383_, ModelLayerLocation p_174384_, ModelLayerLocation p_174385_) {
		super(p_174382_, new TemperedChuckleskullModel<>(p_174382_.bakeLayer(p_174383_)), 0.5F);
		this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel(p_174382_.bakeLayer(p_174384_)), new HumanoidArmorModel(p_174382_.bakeLayer(p_174385_)), p_174382_.getModelManager()));
	}

	public ResourceLocation getTextureLocation(TemperedChuckleskullEntity abstractSkeleton) {
		return SKELETON_LOCATION;
	}

	protected boolean isShaking(TemperedChuckleskullEntity abstractSkeleton) {
		return abstractSkeleton.isShaking();
	}
}