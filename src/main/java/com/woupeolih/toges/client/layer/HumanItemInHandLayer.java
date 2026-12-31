package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/**
 * Toges 人形怪物的手持物品层。
 * <p>
 * 26.4.1: 物品不再由 {@code ItemInHandRenderer.renderItem} 即时绘制，而是由 renderer 在
 * extractRenderState 时解析成 {@code ItemStackRenderState}，图层只负责提交；原版
 * {@link ItemInHandLayer} 已实现流程。但它的手部偏移是原版 humanoid 的
 * {@code (±1/16, 2/16, -10/16)}，而 1.21.1 的 Toges 自定义层使用的是
 * {@code (0, 2/16, -2/16)}（见旧 HumanItemInHandLayer），所以 TogeNecromancer /
 * ChuckleVanguard / TemperedChuckleVanguard / MuscleLightningstoneCubeWing 必须继续用本层，
 * 否则手持物会偏离手部（26.4 的 vanilla 偏移会让它向前多出半格）。
 * <p>
 * 注意：{@code getParentModel().translateToHand(state, arm, poseStack)} 仍须调用；自定义模型
 * （如 TogeNecromancerModel）会在这里叠加 right_weapon / left_weapon 子部件。
 */
public class HumanItemInHandLayer<S extends ArmedEntityRenderState, M extends EntityModel<S> & ArmedModel<S>>
        extends ItemInHandLayer<S, M> {
    public HumanItemInHandLayer(RenderLayerParent<S, M> renderLayerParent) {
        super(renderLayerParent);
    }

    @Override
    protected void submitArmWithItem(S state, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm,
                                     PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
        if (item.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().translateToHand(state, arm, poseStack);
        poseStack.rotateDegrees(Axis.XP, -90.0F);
        poseStack.rotateDegrees(Axis.YP, 180.0F);
        // 1.21.1 Toges HumanItemInHandLayer 的偏移（不是 26.4 vanilla 的 ±1/16, 2/16, -10/16）。
        poseStack.translate(0.0F, 0.125F, -0.125F);
        item.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
