package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.client.model.LightningstoneEastBeastModel;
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
 * 26.4.1: 眼睛发光层改为提交式；按自定义名切换红石贴图的数据来自 {@code state.togeName}
 * （渲染器 extractRenderState 里填 ChatFormatting.stripFormatting(entity.getName().getString())）。
 */
public class LightningstoneEastBeastEyeLayer<S extends TogesRenderState, M extends LightningstoneEastBeastModel<S>> extends RenderLayer<S, M> {
    private static final RenderType LIGHT_EYE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Toges.MODID,"textures/entity/lightningstone_east_beast/lightningstone_east_beast_glow.png"));
    private static final RenderType REDSTONE_LIGHT_EYE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Toges.MODID,"textures/entity/lightningstone_east_beast/redstone_east_beast_glow.png"));
    public LightningstoneEastBeastEyeLayer(RenderLayerParent<S, M> p_117507_) {
        super(p_117507_);
    }
    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack, this.renderType(state), 15728640, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
    }

    public RenderType renderType(S state) {
        String string = state.togeName;
        if ("红石东野兽".equals(string) || "Redstone East Beast".equals(string)) {
            return REDSTONE_LIGHT_EYE;
        }
        return LIGHT_EYE;
    }
}
