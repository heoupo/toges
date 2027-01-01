package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.woupeolih.toges.client.model.TogesArmorModel;
import com.woupeolih.toges.client.model.TogesHumanoidRenderState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;

/**
 * 26.4.1 non-Mixin replacement for HumanoidArmorLayerCaptureMixin + HumanoidArmorLayerMixin.
 * <p>
 * Before submitting the vanilla armor models, snapshot the already posed parent humanoid parts
 * (head/body/arms/legs) into the render state; TogesArmorModel applies that snapshot after its
 * own setupAnim. This makes armor follow custom animations and offset/rotated rigs (SigmaPig).
 */
public class TogesHumanoidArmorLayer<S extends TogesHumanoidRenderState, M extends HumanoidModel<S>, A extends TogesArmorModel<S>>
        extends HumanoidArmorLayer<S, M, A> {

    private final ArmorModelSet<A> babyModelSet;

    public TogesHumanoidArmorLayer(RenderLayerParent<S, M> renderer,
                                   ArmorModelSet<A> modelSet,
                                   ArmorModelSet<A> babyModelSet,
                                   EquipmentLayerRenderer equipmentRenderer) {
        super(renderer, modelSet, babyModelSet, equipmentRenderer);
        this.babyModelSet = babyModelSet;
    }

    public TogesHumanoidArmorLayer(RenderLayerParent<S, M> renderer,
                                   ArmorModelSet<A> modelSet,
                                   EquipmentLayerRenderer equipmentRenderer) {
        this(renderer, modelSet, modelSet, equipmentRenderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                       S state, float yRot, float xRot) {
        HumanoidModel<S> parent = this.getParentModel();
        float[] pose = state.armorPose;
        toges$store(parent.head, pose, 0);
        toges$store(parent.body, pose, 9);
        toges$store(parent.leftArm, pose, 18);
        toges$store(parent.rightArm, pose, 27);
        toges$store(parent.leftLeg, pose, 36);
        toges$store(parent.rightLeg, pose, 45);
        state.hasArmorPose = true;
        super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
    }

    private static void toges$store(ModelPart part, float[] pose, int offset) {
        pose[offset] = part.x;
        pose[offset + 1] = part.y;
        pose[offset + 2] = part.z;
        pose[offset + 3] = part.xRot;
        pose[offset + 4] = part.yRot;
        pose[offset + 5] = part.zRot;
        pose[offset + 6] = part.xScale;
        pose[offset + 7] = part.yScale;
        pose[offset + 8] = part.zScale;
    }
}
