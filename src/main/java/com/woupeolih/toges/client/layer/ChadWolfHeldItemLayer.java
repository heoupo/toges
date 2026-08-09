package com.woupeolih.toges.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.woupeolih.toges.client.model.ChadWolfModel;
import com.woupeolih.toges.entity.ChadWolfEntity;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChadWolfHeldItemLayer extends RenderLayer<ChadWolfEntity, ChadWolfModel<ChadWolfEntity>> {
    private final ItemInHandRenderer itemInHandRenderer;

    public ChadWolfHeldItemLayer(RenderLayerParent<ChadWolfEntity, ChadWolfModel<ChadWolfEntity>> p_234838_, ItemInHandRenderer itemInHandRenderer) {
        super(p_234838_);
        this.itemInHandRenderer = itemInHandRenderer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int n, ChadWolfEntity t, float f, float f2, float f3, float f4, float f5, float f6) {
        ItemStack itemStack;
        boolean bl = t.getMainArm() == HumanoidArm.RIGHT;
        ItemStack itemStack2 = bl ? t.getOffhandItem() : t.getMainHandItem();
        ItemStack itemStack3 = itemStack = bl ? t.getMainHandItem() : t.getOffhandItem();
        if (itemStack2.isEmpty() && itemStack.isEmpty()) {
            return;
        }
        if (t.isBaby()) {
            return;
        }
        poseStack.pushPose();
        this.renderArmWithItem((LivingEntity)t, itemStack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT, poseStack, multiBufferSource, n);
        this.renderArmWithItem((LivingEntity)t, itemStack2, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, HumanoidArm.LEFT, poseStack, multiBufferSource, n);
        poseStack.popPose();
    }

    protected void renderArmWithItem(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext itemDisplayContext, HumanoidArm humanoidArm, PoseStack poseStack, MultiBufferSource multiBufferSource, int n) {
        if (itemStack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().translateToHead(poseStack);
        boolean bl = humanoidArm == HumanoidArm.LEFT;
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0f));
        poseStack.translate(0.12, 0.05, -0.225f);
        this.itemInHandRenderer.renderItem(livingEntity, itemStack, itemDisplayContext, bl, poseStack, multiBufferSource, n);
        poseStack.popPose();
    }
}
