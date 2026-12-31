package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.woupeolih.toges.client.model.ChadWolfModel;
import com.woupeolih.toges.client.model.TogesWolfRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;

/**
 * ChadWolf 嘴叼物品层。
 * <p>
 * 26.4.1: 图层拿不到实体、也不能实时调用 {@code ItemInHandRenderer.renderItem}。
 * 渲染器在 extractRenderState 里把 {@code state.mainArm/mainHandItemStack/offHandItemStack} 填好
 * （见 {@link TogesWolfRenderState}），这里在 submit 时用 {@code Minecraft#getItemModelResolver()}
 * 现场解析 {@code ItemStackRenderState} 再提交，支点仍是 {@code translateToHead}（旧的
 * {@code mulPose(Axis.ZP.rotationDegrees(90))} → {@code rotateDegrees(Axis.ZP, 90)}）。
 */
public class ChadWolfHeldItemLayer<S extends TogesWolfRenderState, M extends ChadWolfModel<S>> extends RenderLayer<S, M> {
    public ChadWolfHeldItemLayer(RenderLayerParent<S, M> p_234838_) {
        super(p_234838_);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        boolean bl = state.mainArm == HumanoidArm.RIGHT;
        ItemStack offHand = bl ? state.offHandItemStack : state.mainHandItemStack;
        ItemStack mainHand = bl ? state.mainHandItemStack : state.offHandItemStack;
        if (offHand.isEmpty() && mainHand.isEmpty()) {
            return;
        }
        if (state.isBaby) {
            return;
        }
        poseStack.pushPose();
        this.renderArmWithItem(state, mainHand, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT, poseStack, submitNodeCollector, lightCoords);
        this.renderArmWithItem(state, offHand, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, HumanoidArm.LEFT, poseStack, submitNodeCollector, lightCoords);
        poseStack.popPose();
    }

    protected void renderArmWithItem(S state, ItemStack itemStack, ItemDisplayContext itemDisplayContext, HumanoidArm humanoidArm, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
        if (itemStack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().translateToHead(poseStack);
        poseStack.rotateDegrees(Axis.ZP, 90.0f);
        poseStack.translate(0.12, 0.05, -0.225f);
        ItemStackRenderState itemState = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(itemState, itemStack, itemDisplayContext, null, null, 0);
        itemState.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
