package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.LightningstoneEastWestSouthNorthDispenserGolemEyeLayer;
import com.woupeolih.toges.client.model.LightningstoneEastWestSouthNorthDispenserGolemModel;
import com.woupeolih.toges.entity.summoned.LightningstoneEastWestSouthNorthDispenserGolemEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LightningstoneEastWestSouthNorthDispenserGolemRenderer extends MobRenderer<LightningstoneEastWestSouthNorthDispenserGolemEntity, LightningstoneEastWestSouthNorthDispenserGolemModel<LightningstoneEastWestSouthNorthDispenserGolemEntity>> {
    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser_golem/lightningstone_east_west_south_north_dispenser_golem.png");
    private static final ResourceLocation REDSTONE_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser_golem/redstone_east_west_south_north_dispenser_golem.png");
    public LightningstoneEastWestSouthNorthDispenserGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new LightningstoneEastWestSouthNorthDispenserGolemModel(context.bakeLayer(LightningstoneEastWestSouthNorthDispenserGolemModel.LAYER_LOCATION)), 1.0f);
        this.addLayer(new LightningstoneEastWestSouthNorthDispenserGolemEyeLayer<>(this));
    }


    @Override
    protected float getFlipDegrees(LightningstoneEastWestSouthNorthDispenserGolemEntity entity) {
        return 0.0f;
    }

    @Override
    public ResourceLocation getTextureLocation(LightningstoneEastWestSouthNorthDispenserGolemEntity t) {
        String string = ChatFormatting.stripFormatting(t.getName().getString());
        if ("红石东西南北发射器傀儡".equals(string) || "Redstone East West South North Dispenser Golem".equals(string)) {
            return REDSTONE_LOCATION;
        }
        return LOCATION;
    }
}