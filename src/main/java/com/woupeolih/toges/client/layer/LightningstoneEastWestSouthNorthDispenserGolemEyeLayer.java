package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.LightningstoneEastWestSouthNorthDispenserGolemModel;
import com.woupeolih.toges.client.model.TogesRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;

/**
 * 26.4.1: 眼睛发光层改为提交式；红石贴图切换读取 {@code state.togeName}。
 */
public class LightningstoneEastWestSouthNorthDispenserGolemEyeLayer<S extends TogesRenderState, M extends LightningstoneEastWestSouthNorthDispenserGolemModel<S>> extends RenderLayer<S, M> {
    private static final RenderType LIGHT_EYE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Toges.MODID,"textures/entity/lightningstone_east_west_south_north_dispenser_golem/lightningstone_east_west_south_north_dispenser_golem_glow.png"));
    private static final RenderType REDSTONE_LIGHT_EYE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Toges.MODID,"textures/entity/lightningstone_east_west_south_north_dispenser_golem/redstone_east_west_south_north_dispenser_golem_glow.png"));
    public LightningstoneEastWestSouthNorthDispenserGolemEyeLayer(RenderLayerParent<S, M> p_117507_) {
        super(p_117507_);
    }
    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack, this.renderType(state), 15728640, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
    }

    public RenderType renderType(S state) {
        String string = state.togeName;
        if ("红石东西南北发射器傀儡".equals(string) || "Redstone East West South North Dispenser Golem".equals(string)) {
            return REDSTONE_LIGHT_EYE;
        }
        return LIGHT_EYE;
    }
}
