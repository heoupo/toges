package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.LightingstoneEastBeastEyeLayer;
import com.woupeolih.toges.client.model.LightingstoneEastBeastModel;
import com.woupeolih.toges.entity.boss.LightingstoneEastBeastEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LightingstoneEastBeastRenderer extends MobRenderer<LightingstoneEastBeastEntity, LightingstoneEastBeastModel<LightingstoneEastBeastEntity>> {
    private static final ResourceLocation LOCATION = new ResourceLocation(Toges.MODID, "textures/entity/lightingstone_east_beast/lightingstone_east_beast.png");
    public LightingstoneEastBeastRenderer(EntityRendererProvider.Context context) {
        super(context, new LightingstoneEastBeastModel<>(context.bakeLayer(LightingstoneEastBeastModel.LAYER_LOCATION)), 3.0f);
        this.addLayer(new LightingstoneEastBeastEyeLayer<>(this));
     }
    @Override
    protected float getFlipDegrees(LightingstoneEastBeastEntity entity) {
        return 0.0f;
    }
    @Override
    public ResourceLocation getTextureLocation(LightingstoneEastBeastEntity entity) {
        return LOCATION;
    }
}
