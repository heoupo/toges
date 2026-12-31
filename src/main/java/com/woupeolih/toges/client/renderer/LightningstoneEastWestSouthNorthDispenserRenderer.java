package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.LightningstoneEastWestSouthNorthDispenserEyeLayer;
import com.woupeolih.toges.client.model.LightningstoneEastWestSouthNorthDispenserModel;
import com.woupeolih.toges.client.model.TogesRenderState;
import com.woupeolih.toges.entity.summoned.LightningstoneEastWestSouthNorthDispenserEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

public class LightningstoneEastWestSouthNorthDispenserRenderer extends MobRenderer<LightningstoneEastWestSouthNorthDispenserEntity, TogesRenderState, LightningstoneEastWestSouthNorthDispenserModel<TogesRenderState>> {
    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser/lightningstone_east_west_south_north_dispenser.png");
    private static final Identifier REDSTONE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser/redstone_east_west_south_north_dispenser.png");

    public LightningstoneEastWestSouthNorthDispenserRenderer(EntityRendererProvider.Context context) {
        super(context, new LightningstoneEastWestSouthNorthDispenserModel<>(context.bakeLayer(LightningstoneEastWestSouthNorthDispenserModel.LAYER_LOCATION)), 1.0f);
        this.addLayer(new LightningstoneEastWestSouthNorthDispenserEyeLayer<>(this));
    }

    @Override
    public TogesRenderState createRenderState() {
        return new TogesRenderState();
    }

    @Override
    public void extractRenderState(LightningstoneEastWestSouthNorthDispenserEntity entity, TogesRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isAggressive = entity.isAggressive();
        state.attackTick = entity.getAttackTick();
        state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
        state.start.copyFrom(entity.startAnimationState);
    }

    @Override
    public Identifier getTextureLocation(TogesRenderState state) {
        String string = state.togeName;
        if ("红石东西南北发射器".equals(string) || "Redstone East West South North Dispenser".equals(string)) {
            return REDSTONE_LOCATION;
        }
        return LOCATION;
    }
}
