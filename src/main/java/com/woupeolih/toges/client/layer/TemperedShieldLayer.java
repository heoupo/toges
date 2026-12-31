package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.client.model.TemperedChuckleVanguardModel;
import com.woupeolih.toges.client.model.TemperedChuckleVanguardShieldModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * TemperedChuckleVanguard 的盾牌层（与 {@link ShieldLayer} 同构）。
 */
public class TemperedShieldLayer<S extends TogesHumanoidRenderState, M extends TemperedChuckleVanguardModel<S>> extends RenderLayer<S, M> {
    private final TemperedChuckleVanguardShieldModel<S> model;
    private final Identifier textureLocation;
    public TemperedShieldLayer(RenderLayerParent<S, M> renderLayerParent, EntityModelSet entityModelSet, Identifier resourceLocation) {
        super(renderLayerParent);
        this.model = new TemperedChuckleVanguardShieldModel<>(entityModelSet.bakeLayer(TemperedChuckleVanguardShieldModel.LAYER_LOCATION));
        this.textureLocation = resourceLocation;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        if (state.isInvisible && !state.appearsGlowing()) {
            return;
        }
        if (!state.isShield) {
            return;
        }
        if (state.isLeftHanded){
            this.model.left_shield.visible =false;
            this.model.right_shield.visible =true;
        }
        else {
            this.model.right_shield.visible =false;
            this.model.left_shield.visible =true;
        }
        submitNodeCollector.order(1).submitModel(
                this.model,
                state,
                poseStack,
                RenderTypes.entityCutout(this.textureLocation),
                lightCoords,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                -1,
                null,
                state.outlineColor
        );
    }
}
