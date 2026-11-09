package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.HumanItemInHandLayer;
import com.woupeolih.toges.client.layer.MuscleLightingstoneCubeWingEyeLayer;
import com.woupeolih.toges.client.model.MuscleLightingstoneCubeWingModel;
import com.woupeolih.toges.entity.MuscleLightingstoneCubeWingEntity;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class MuscleLightingstoneCubeWingRenderer extends MobRenderer<MuscleLightingstoneCubeWingEntity, MuscleLightingstoneCubeWingModel<MuscleLightingstoneCubeWingEntity>> {
    private static final ResourceLocation LOCATION = new ResourceLocation(Toges.MODID, "textures/entity/muscle_lightingstone_cube_wing/muscle_lightingstone_cube_wing.png");
    public MuscleLightingstoneCubeWingRenderer(EntityRendererProvider.Context context) {
        super(context, new MuscleLightingstoneCubeWingModel(context.bakeLayer(MuscleLightingstoneCubeWingModel.LAYER_LOCATION)), 1.0f);
        this.addLayer(new CustomHeadLayer(this, context.getModelSet(), 1.0F, 1.0F, 1.0F, context.getItemInHandRenderer()));
        this.addLayer(new HumanoidArmorLayer(this, new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addLayer(new HumanItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new MuscleLightingstoneCubeWingEyeLayer<>(this));
    }


    @Override
    protected float getFlipDegrees(MuscleLightingstoneCubeWingEntity entity) {
        return 0.0f;
    }

    @Override
    public ResourceLocation getTextureLocation(MuscleLightingstoneCubeWingEntity t) {
        return LOCATION;
    }
}