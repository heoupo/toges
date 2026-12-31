package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.client.TogesRenderData;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * 能量漩涡外壳（原版 {@code EnergySwirlLayer} 的模组版 / 旧“至耀”发光叠层）。
 * <p>
 * 26.4.1: 图层只能拿到 RenderState。发光标记由 NeoForge 的
 * {@code RegisterRenderStateModifiersEvent} 写入 {@code EntityRenderState} 的 render data
 * （{@link TogesRenderData#TOGE_GLOW}），不再依赖 ExtendEntityRenderState 的 Mixin。
 */
public class GlowOtherBodyLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private final Identifier textureLocation;

    public GlowOtherBodyLayer(RenderLayerParent<S, M> renderLayerParent, Identifier resourceLocation) {
        super(renderLayerParent);
        this.textureLocation = resourceLocation;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        if (!Boolean.TRUE.equals(state.getRenderData(TogesRenderData.TOGE_GLOW))) {
            return;
        }
        if (state.isInvisible && !state.appearsGlowing()) {
            return;
        }
        float f7 = state.ageInTicks;
        // The glow layer is appended by EntityRenderersEvent.AddLayers (after armor/held-item
        // layers), whereas the old Mixin prepended it. Order 0 keeps the shell behind the
        // order-1 armor layers, matching the old layering (body -> glow -> armor -> held item).
        submitNodeCollector.order(0).submitModel(
                // 26.4: use the renderer's current model, not the one captured at construction time;
                // AgeableMobRenderer swaps this.model to the baby model in submit().
                this.getParentModel(),
                state,
                poseStack,
                RenderTypes.energySwirl(this.textureLocation, this.xOffset(f7), this.yOffset(f7)),
                lightCoords,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                -1,
                null,
                state.outlineColor
        );
    }

    private float xOffset(float f) {
        return f * 0.01f;
    }

    private float yOffset(float f) {
        return f * 0.02f;
    }
}
