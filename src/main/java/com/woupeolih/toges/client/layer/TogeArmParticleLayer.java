package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.client.model.TogeModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/**
 * 旧实现为空图层（占位，保持渲染层顺序）。26.4.1 改为提交式图层，仍为空实现。
 */
public class TogeArmParticleLayer<S extends TogesHumanoidRenderState, M extends TogeModel<S>> extends RenderLayer<S, M> {
    public TogeArmParticleLayer(RenderLayerParent<S, M> p_117346_) {
        super(p_117346_);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
    }
}
