package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.LightningstoneEastWestSouthNorthDispenserEyeLayer;
import com.woupeolih.toges.client.model.LightningstoneEastWestSouthNorthDispenserModel;
import com.woupeolih.toges.entity.summoned.LightningstoneEastWestSouthNorthDispenserEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LightningstoneEastWestSouthNorthDispenserRenderer extends MobRenderer<LightningstoneEastWestSouthNorthDispenserEntity, LightningstoneEastWestSouthNorthDispenserModel<LightningstoneEastWestSouthNorthDispenserEntity>> {
    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser/lightningstone_east_west_south_north_dispenser.png");
    private static final ResourceLocation REDSTONE_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser/redstone_east_west_south_north_dispenser.png");
    public LightningstoneEastWestSouthNorthDispenserRenderer(EntityRendererProvider.Context context) {
        super(context, new LightningstoneEastWestSouthNorthDispenserModel(context.bakeLayer(LightningstoneEastWestSouthNorthDispenserModel.LAYER_LOCATION)), 1.0f);
        this.addLayer(new LightningstoneEastWestSouthNorthDispenserEyeLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(LightningstoneEastWestSouthNorthDispenserEntity t) {
        String string = ChatFormatting.stripFormatting(t.getName().getString());
        if ("红石东西南北发射器".equals(string) || "Redstone East West South North Dispenser".equals(string)) {
            return REDSTONE_LOCATION;
        }
        return LOCATION;
    }
}