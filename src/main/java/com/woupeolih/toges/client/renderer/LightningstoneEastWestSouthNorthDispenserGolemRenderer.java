package com.woupeolih.toges.client.renderer;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.layer.LightningstoneEastWestSouthNorthDispenserGolemEyeLayer;
import com.woupeolih.toges.client.model.LightningstoneEastWestSouthNorthDispenserGolemModel;
import com.woupeolih.toges.client.model.TogesRenderState;
import com.woupeolih.toges.entity.summoned.LightningstoneEastWestSouthNorthDispenserGolemEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

public class LightningstoneEastWestSouthNorthDispenserGolemRenderer extends MobRenderer<LightningstoneEastWestSouthNorthDispenserGolemEntity, TogesRenderState, LightningstoneEastWestSouthNorthDispenserGolemModel<TogesRenderState>> {
    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser_golem/lightningstone_east_west_south_north_dispenser_golem.png");
    private static final Identifier REDSTONE_LOCATION = Identifier.fromNamespaceAndPath(Toges.MODID, "textures/entity/lightningstone_east_west_south_north_dispenser_golem/redstone_east_west_south_north_dispenser_golem.png");

    public LightningstoneEastWestSouthNorthDispenserGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new LightningstoneEastWestSouthNorthDispenserGolemModel<>(context.bakeLayer(LightningstoneEastWestSouthNorthDispenserGolemModel.LAYER_LOCATION)), 1.0f);
        this.addLayer(new LightningstoneEastWestSouthNorthDispenserGolemEyeLayer<>(this));
    }

    @Override
    public TogesRenderState createRenderState() {
        return new TogesRenderState();
    }

    @Override
    public void extractRenderState(LightningstoneEastWestSouthNorthDispenserGolemEntity entity, TogesRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isAggressive = entity.isAggressive();
        state.attackTick = entity.getAttackTick();
        state.togeName = ChatFormatting.stripFormatting(entity.getName().getString());
        state.idle.copyFrom(entity.idleAnimationState);
        state.start.copyFrom(entity.startAnimationState);
        state.combat.copyFrom(entity.combatAnimationState);
        state.mines.copyFrom(entity.minesAnimationState);
        state.ray.copyFrom(entity.rayAnimationState);
        state.die.copyFrom(entity.dieAnimationState);
    }

    @Override
    protected float getFlipDegrees() {
        return 0.0f;
    }

    @Override
    public Identifier getTextureLocation(TogesRenderState state) {
        String string = state.togeName;
        if ("红石东西南北发射器傀儡".equals(string) || "Redstone East West South North Dispenser Golem".equals(string)) {
            return REDSTONE_LOCATION;
        }
        return LOCATION;
    }
}
