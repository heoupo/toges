package com.woupeolih.toges.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * 26.4.1: vanilla armor models no longer receive the parent model's part poses, so armor on
 * custom humanoid rigs (TogeNecromancer's animated head/arms, SigmaPig's offset + 90° rotated
 * head, etc.) was static/floating. TogesHumanoidArmorLayer snapshots the parent pose into
 * TogesHumanoidRenderState before submitting; this armor model applies it after the vanilla
 * setupAnim. It also carries the old SigmaPig / MuscleLightningstoneCubeWing armor scaling.
 * <p>
 * Non-Mixin replacement for HumanoidArmorLayerMixin.
 */
public class TogesArmorModel<S extends TogesHumanoidRenderState> extends HumanoidModel<S> {
    public TogesArmorModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(S state) {
        super.setupAnim(state);
        if (state.hasArmorPose) {
            float[] pose = state.armorPose;
            toges$applyPose(this.head, pose, 0);
            toges$applyPose(this.body, pose, 9);
            toges$applyPose(this.leftArm, pose, 18);
            toges$applyPose(this.rightArm, pose, 27);
            toges$applyPose(this.leftLeg, pose, 36);
            toges$applyPose(this.rightLeg, pose, 45);
        }
        if (state.armorScaleKind == 1) {
            // SigmaPig: stretch the player armor to the pig body/limb proportions.
            this.leftArm.yScale *= 1.15f;
            this.rightArm.yScale *= 1.15f;
            this.leftLeg.yScale *= 1.15f;
            this.rightLeg.yScale *= 1.15f;
            this.body.xScale *= 1.25f;
            this.body.yScale *= 1.3f;
            this.body.zScale *= 2f;
        } else if (state.armorScaleKind == 2) {
            // MuscleLightningstoneCubeWing.
            this.head.xScale *= 2.0f;
            this.head.yScale *= 2.0f;
            this.head.zScale *= 2.0f;
            this.leftArm.xScale *= 4.0f;
            this.leftArm.yScale *= 4.0f;
            this.leftArm.zScale *= 4.0f;
            this.rightArm.xScale *= 4.0f;
            this.rightArm.yScale *= 4.0f;
            this.rightArm.zScale *= 4.0f;
            this.leftLeg.xScale *= 4.0f;
            this.leftLeg.yScale *= 2.67f;
            this.leftLeg.zScale *= 4.0f;
            this.rightLeg.xScale *= 4.0f;
            this.rightLeg.yScale *= 2.67f;
            this.rightLeg.zScale *= 4.0f;
            this.body.xScale *= 4.0f;
            this.body.yScale *= 4.0f;
            this.body.zScale *= 8.0f;
        }
    }

    private static void toges$applyPose(ModelPart part, float[] pose, int offset) {
        part.x = pose[offset];
        part.y = pose[offset + 1];
        part.z = pose[offset + 2];
        part.xRot = pose[offset + 3];
        part.yRot = pose[offset + 4];
        part.zRot = pose[offset + 5];
        part.xScale = pose[offset + 6];
        part.yScale = pose[offset + 7];
        part.zScale = pose[offset + 8];
    }
}
