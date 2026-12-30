package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.LightningstoneEastBeastEyeLayer;
import com.woupeolih.toges.client.model.LightningstoneEastBeastModel;
import com.woupeolih.toges.entity.boss.LightningstoneEastBeastEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LightningstoneEastBeastRenderer extends MobRenderer<LightningstoneEastBeastEntity, LightningstoneEastBeastModel<LightningstoneEastBeastEntity>> {
    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_beast/lightningstone_east_beast.png");
    private static final ResourceLocation REDSTONE_LOCATION = ResourceLocation.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_beast/redstone_east_beast.png");
    public LightningstoneEastBeastRenderer(EntityRendererProvider.Context context) {
        super(context, new LightningstoneEastBeastModel<>(context.bakeLayer(LightningstoneEastBeastModel.LAYER_LOCATION)), 3.0f);
        this.addLayer(new LightningstoneEastBeastEyeLayer<>(this));
     }
    @Override
    protected float getFlipDegrees(LightningstoneEastBeastEntity entity) {
        return 0.0f;
    }
    @Override
    public ResourceLocation getTextureLocation(LightningstoneEastBeastEntity entity) {
        String string = ChatFormatting.stripFormatting(entity.getName().getString());
        if ("红石东野兽".equals(string) || "Redstone East Beast".equals(string)) {
            return REDSTONE_LOCATION;
        }
        return LOCATION;
    }
}
