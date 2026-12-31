package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.MuscleLightningstoneCubeWingModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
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
public class MuscleLightningstoneCubeWingEyeLayer<S extends TogesHumanoidRenderState, M extends MuscleLightningstoneCubeWingModel<S>> extends RenderLayer<S, M> {
    private static final RenderType LIGHT_EYE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Toges.MODID,"textures/entity/muscle_lightningstone_cube_wing/muscle_lightningstone_cube_wing_glow.png"));
    private static final RenderType REDSTONE_LIGHT_EYE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Toges.MODID,"textures/entity/muscle_lightningstone_cube_wing/muscle_redstone_cube_wing_glow.png"));
    public MuscleLightningstoneCubeWingEyeLayer(RenderLayerParent<S, M> p_117507_) {
        super(p_117507_);
    }
    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack, this.renderType(state), 15728640, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
    }

    public RenderType renderType(S state) {
        String string = state.togeName;
        if ("筋肉红石怪联队".equals(string) || "Muscle Redstone Cube Wing".equals(string)) {
            return REDSTONE_LIGHT_EYE;
        }
        return LIGHT_EYE;
    }
}
