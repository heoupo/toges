package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.HumanItemInHandLayer;
import com.woupeolih.toges.client.layer.ShieldLayer;
import com.woupeolih.toges.client.layer.TemperedShieldLayer;
import com.woupeolih.toges.client.model.ChuckleVanguardModel;
import com.woupeolih.toges.client.model.TemperedChuckleVanguardModel;
import com.woupeolih.toges.entity.ChuckleVanguardEntity;
import com.woupeolih.toges.entity.summoned.TemperedChuckleVanguardEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TemperedChuckleVanguardRenderer extends MobRenderer<TemperedChuckleVanguardEntity, TemperedChuckleVanguardModel<TemperedChuckleVanguardEntity>> {
	private static final ResourceLocation SKELETON_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_chuckle_vanguard.png");
	private static final ResourceLocation SHIELD_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/tempered/tempered_chuckle_vanguard_shield.png");

	public TemperedChuckleVanguardRenderer(EntityRendererProvider.Context p_174380_) {
		this(p_174380_, TemperedChuckleVanguardModel.LAYER_LOCATION, ModelLayers.PLAYER_INNER_ARMOR, ModelLayers.PLAYER_OUTER_ARMOR);
	}

	public TemperedChuckleVanguardRenderer(EntityRendererProvider.Context context, ModelLayerLocation p_174383_, ModelLayerLocation p_174384_, ModelLayerLocation p_174385_) {
		super(context, new TemperedChuckleVanguardModel<>(context.bakeLayer(p_174383_)), 0.5F);
		this.addLayer(new TemperedShieldLayer(this,context.getModelSet(), SHIELD_LOCATION));
		this.addLayer(new CustomHeadLayer(this, context.getModelSet(), 1.0F, 1.0F, 1.0F, context.getItemInHandRenderer()));
		this.addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel(context.bakeLayer(p_174384_)), new HumanoidArmorModel(context.bakeLayer(p_174385_)), context.getModelManager()));
		this.addLayer(new HumanItemInHandLayer<>(this, context.getItemInHandRenderer()));
	}

	public ResourceLocation getTextureLocation(TemperedChuckleVanguardEntity abstractSkeleton) {
		return SKELETON_LOCATION;
	}

	protected boolean isShaking(TemperedChuckleVanguardEntity abstractSkeleton) {
		return abstractSkeleton.isShaking();
	}
}