package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.HumanItemInHandLayer;
import com.woupeolih.toges.client.layer.MuscleLightningstoneCubeWingEyeLayer;
import com.woupeolih.toges.client.model.MuscleLightningstoneCubeWingModel;
import com.woupeolih.toges.entity.summoned.MuscleLightningstoneCubeWingEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class MuscleLightningstoneCubeWingRenderer extends MobRenderer<MuscleLightningstoneCubeWingEntity, MuscleLightningstoneCubeWingModel<MuscleLightningstoneCubeWingEntity>> {
    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/muscle_lightningstone_cube_wing/muscle_lightningstone_cube_wing.png");
    private static final ResourceLocation REDSTONE_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/muscle_lightningstone_cube_wing/muscle_redstone_cube_wing.png");
    public MuscleLightningstoneCubeWingRenderer(EntityRendererProvider.Context context) {
        super(context, new MuscleLightningstoneCubeWingModel(context.bakeLayer(MuscleLightningstoneCubeWingModel.LAYER_LOCATION)), 1.0f);
        this.addLayer(new CustomHeadLayer(this, context.getModelSet(), 2.0F, 2.0F, 2.0F, context.getItemInHandRenderer()));
        this.addLayer(new HumanoidArmorLayer(this, new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidArmorModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addLayer(new HumanItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new MuscleLightningstoneCubeWingEyeLayer<>(this));
    }


    @Override
    protected float getFlipDegrees(MuscleLightningstoneCubeWingEntity entity) {
        return 0.0f;
    }

    @Override
    public ResourceLocation getTextureLocation(MuscleLightningstoneCubeWingEntity t) {
        String string = ChatFormatting.stripFormatting(t.getName().getString());
        if ("筋肉红石怪联队".equals(string) || "Muscle Redstone Cube Wing".equals(string)) {
            return REDSTONE_LOCATION;
        }
        return LOCATION;
    }
}