package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.client.model.ChuckleVanguardModel;
import com.woupeolih.toges.client.model.ChuckleVanguardShieldModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * ChuckleVanguard 的盾牌层。
 * <p>
 * 26.4.1: 图层不再“拷贝父模型姿态再 setupAnim 后立刻绘制”——盾牌模型与主模型共用同一份 RenderState，
 * 由提交管线里的 {@code model.setupAnim(state)} 统一驱动；图层只决定显隐并提交模型。
 * 旧 {@code t.isShield()/t.isLeftHanded()} 改读 {@code state.isShield/state.isLeftHanded}
 * （渲染器 extractRenderState 里填）。
 */
public class ShieldLayer<S extends TogesHumanoidRenderState, M extends ChuckleVanguardModel<S>> extends RenderLayer<S, M> {
    private final ChuckleVanguardShieldModel<S> model;
    private final Identifier textureLocation;
    public ShieldLayer(RenderLayerParent<S, M> renderLayerParent, EntityModelSet entityModelSet, Identifier resourceLocation) {
        super(renderLayerParent);
        this.model = new ChuckleVanguardShieldModel<>(entityModelSet.bakeLayer(ChuckleVanguardShieldModel.LAYER_LOCATION));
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
