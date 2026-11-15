package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.LightningstoneEastWestSouthNorthDispenserEyeLayer;
import com.woupeolih.toges.client.model.LightningstoneEastWestSouthNorthDispenserModel;
import com.woupeolih.toges.entity.summoned.LightningstoneEastWestSouthNorthDispenserEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LightningstoneEastWestSouthNorthDispenserRenderer extends MobRenderer<LightningstoneEastWestSouthNorthDispenserEntity, LightningstoneEastWestSouthNorthDispenserModel<LightningstoneEastWestSouthNorthDispenserEntity>> {
    private static final ResourceLocation LOCATION = new ResourceLocation(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser/lightningstone_east_west_south_north_dispenser.png");
    public LightningstoneEastWestSouthNorthDispenserRenderer(EntityRendererProvider.Context context) {
        super(context, new LightningstoneEastWestSouthNorthDispenserModel(context.bakeLayer(LightningstoneEastWestSouthNorthDispenserModel.LAYER_LOCATION)), 1.0f);
        this.addLayer(new LightningstoneEastWestSouthNorthDispenserEyeLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(LightningstoneEastWestSouthNorthDispenserEntity t) {
        return LOCATION;
    }
}